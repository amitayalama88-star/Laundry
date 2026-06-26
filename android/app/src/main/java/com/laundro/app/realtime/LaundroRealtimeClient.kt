package com.laundro.app.realtime

import com.laundro.app.model.LifecycleStatus
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.UUID

/**
 * Minimal STOMP-over-WebSocket client boundary for the native app.
 *
 * The UI screens consume state from a repository/ViewModel. That repository can
 * translate these incoming frames into immutable UI state without coupling
 * Compose code to raw socket handling.
 */
class LaundroRealtimeClient(
    private val baseSocketUrl: String,
    private val okHttpClient: OkHttpClient = OkHttpClient()
) {
    private var socket: WebSocket? = null

    fun connect(
        orderId: UUID?,
        customerId: UUID?,
        driverId: UUID?,
        onConnected: () -> Unit,
        onOrderStatus: (UUID, LifecycleStatus, String) -> Unit,
        onDisconnected: () -> Unit
    ) {
        val request = Request.Builder()
            .url("$baseSocketUrl/ws")
            .build()

        socket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                webSocket.send("CONNECT\naccept-version:1.2\nheart-beat:10000,10000\n\n\u0000")
                orderId?.let { subscribe(webSocket, "order-$it", "/topic/orders/$it") }
                customerId?.let { subscribe(webSocket, "customer-$it", "/topic/customers/$it/orders") }
                driverId?.let { subscribe(webSocket, "driver-$it", "/topic/drivers/$it/jobs") }
                subscribe(webSocket, "dispatch-pool", "/topic/drivers/dispatch-pool")
                onConnected()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val parsed = StompOrderFrame.tryParse(text) ?: return
                onOrderStatus(parsed.orderId, parsed.status, parsed.message)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                onDisconnected()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                onDisconnected()
            }
        })
    }

    fun disconnect() {
        socket?.close(1000, "Client closed")
        socket = null
    }

    private fun subscribe(webSocket: WebSocket, id: String, destination: String) {
        webSocket.send("SUBSCRIBE\nid:$id\ndestination:$destination\n\n\u0000")
    }

    private data class StompOrderFrame(
        val orderId: UUID,
        val status: LifecycleStatus,
        val message: String
    ) {
        companion object {
            fun tryParse(frame: String): StompOrderFrame? {
                if (!frame.startsWith("MESSAGE")) return null
                val body = frame.substringAfter("\n\n", missingDelimiterValue = "").trimEnd('\u0000')
                val orderId = Regex(""""orderId"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.get(1) ?: return null
                val status = Regex(""""status"\s*:\s*"([^"]+)"""").find(body)?.groupValues?.get(1) ?: return null
                val message = Regex(""""message"\s*:\s*"([^"]*)"""").find(body)?.groupValues?.get(1).orEmpty()
                return StompOrderFrame(UUID.fromString(orderId), LifecycleStatus.valueOf(status), message)
            }
        }
    }
}
