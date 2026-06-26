type JsonHandler<T = unknown> = (payload: T) => void;

interface Subscription {
  destination: string;
  handler: JsonHandler;
}

const defaultWebSocketUrl = () => {
  const configured = import.meta.env.VITE_ORDER_WS_URL;
  if (configured) {
    return configured;
  }

  const protocol = window.location.protocol === "https:" ? "wss" : "ws";
  return `${protocol}://${window.location.host}/ws`;
};

class RealtimeHub {
  private socket: WebSocket | null = null;
  private connected = false;
  private reconnectTimer: number | null = null;
  private nextSubscriptionId = 1;
  private subscriptions = new Map<string, Subscription>();

  subscribe<T>(destination: string, handler: JsonHandler<T>) {
    const id = `web-sub-${this.nextSubscriptionId++}`;
    this.subscriptions.set(id, { destination, handler: handler as JsonHandler });
    this.ensureConnected();

    if (this.connected) {
      this.sendSubscribe(id, destination);
    }

    return () => {
      this.subscriptions.delete(id);
      if (this.connected) {
        this.sendFrame("UNSUBSCRIBE", { id });
      }
      if (this.subscriptions.size === 0) {
        this.disconnect();
      }
    };
  }

  private ensureConnected() {
    if (this.socket || this.reconnectTimer !== null) {
      return;
    }

    this.socket = new WebSocket(defaultWebSocketUrl());
    this.socket.onopen = () => {
      this.sendFrame("CONNECT", {
        "accept-version": "1.2",
        "heart-beat": "10000,10000"
      });
    };
    this.socket.onmessage = (event) => this.handleMessage(event.data);
    this.socket.onclose = () => this.scheduleReconnect();
    this.socket.onerror = () => this.scheduleReconnect();
  }

  private handleMessage(raw: string) {
    for (const frame of raw.split("\0")) {
      if (!frame.trim()) {
        continue;
      }

      const parsed = parseFrame(frame);
      if (parsed.command === "CONNECTED") {
        this.connected = true;
        for (const [id, subscription] of this.subscriptions) {
          this.sendSubscribe(id, subscription.destination);
        }
        continue;
      }

      if (parsed.command !== "MESSAGE") {
        continue;
      }

      const destination = parsed.headers.destination;
      if (!destination) {
        continue;
      }

      let payload: unknown = parsed.body;
      try {
        payload = JSON.parse(parsed.body);
      } catch {
        // Text messages are rare here, but keeping them supported makes the client safe for broker errors.
      }

      for (const subscription of this.subscriptions.values()) {
        if (subscription.destination === destination) {
          subscription.handler(payload);
        }
      }
    }
  }

  private sendSubscribe(id: string, destination: string) {
    this.sendFrame("SUBSCRIBE", { id, destination, ack: "auto" });
  }

  private sendFrame(command: string, headers: Record<string, string>, body = "") {
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
      return;
    }

    const headerLines = Object.entries(headers).map(([key, value]) => `${key}:${value}`);
    this.socket.send(`${command}\n${headerLines.join("\n")}\n\n${body}\0`);
  }

  private scheduleReconnect() {
    this.connected = false;
    this.socket = null;
    if (this.subscriptions.size === 0 || this.reconnectTimer !== null) {
      return;
    }

    this.reconnectTimer = window.setTimeout(() => {
      this.reconnectTimer = null;
      this.ensureConnected();
    }, 2500);
  }

  private disconnect() {
    if (this.reconnectTimer !== null) {
      window.clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }

    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.sendFrame("DISCONNECT", {});
      this.socket.close();
    }

    this.socket = null;
    this.connected = false;
  }
}

function parseFrame(frame: string) {
  const [head, ...bodyParts] = frame.split("\n\n");
  const [command, ...headerLines] = head.split("\n");
  const headers = Object.fromEntries(
    headerLines
      .filter((line) => line.includes(":"))
      .map((line) => {
        const separator = line.indexOf(":");
        return [line.slice(0, separator), line.slice(separator + 1)];
      })
  );

  return {
    command,
    headers,
    body: bodyParts.join("\n\n")
  };
}

export const realtimeHub = new RealtimeHub();
