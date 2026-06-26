import { useEffect, useRef } from "react";
import { realtimeHub } from "./stompClient";

export function useRealtimeTopic<T>(
  destination: string | null,
  onMessage: (payload: T) => void,
  enabled = true
) {
  const handlerRef = useRef(onMessage);
  handlerRef.current = onMessage;

  useEffect(() => {
    if (!enabled || !destination) {
      return undefined;
    }

    return realtimeHub.subscribe<T>(destination, (payload) => handlerRef.current(payload));
  }, [destination, enabled]);
}
