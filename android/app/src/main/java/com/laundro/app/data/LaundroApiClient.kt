package com.laundro.app.data

import com.laundro.app.model.LifecycleStatus
import com.laundro.app.model.OperationalWindow
import com.laundro.app.model.ServiceTier
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/**
 * Thin REST boundary for the native app. ViewModels translate responses into UI state.
 */
class LaundroApiClient(
    private val baseUrl: String = "http://10.0.2.2:8081",
    private val httpClient: OkHttpClient = OkHttpClient()
) {
    fun createOrder(
        customerId: UUID,
        serviceRegion: String,
        serviceTier: ServiceTier,
        operationalWindow: OperationalWindow,
        serviceDate: LocalDate
    ): OrderPayload {
        val body = JSONObject()
            .put("customerId", customerId.toString())
            .put("serviceRegion", serviceRegion)
            .put("serviceTier", serviceTier.name)
            .put("operationalWindow", operationalWindow.name)
            .put("serviceDate", serviceDate.toString())
            .toString()

        val response = post("/api/orders", body)
        return parseOrder(response)
    }

    fun dispatchPool(region: String = "Queens"): List<OrderPayload> {
        val response = get("/api/orders/dispatch-pool?region=$region")
        val array = JSONArray(response)
        return (0 until array.length()).map { index -> parseOrder(array.getJSONObject(index)) }
    }

    fun acceptOrder(orderId: UUID, driverId: UUID): OrderPayload {
        val body = JSONObject().put("driverId", driverId.toString()).toString()
        val response = post("/api/orders/$orderId/accept", body)
        return parseOrder(response)
    }

    fun verifyWeight(orderId: UUID, actualWeightPounds: Double): OrderPayload {
        val body = JSONObject().put("actualWeightPounds", actualWeightPounds).toString()
        val response = post("/api/orders/$orderId/weight-verification", body)
        return parseOrder(response)
    }

    fun startDoorWait(orderId: UUID): OrderPayload {
        val response = post("/api/orders/$orderId/door-wait-started", "{}")
        return parseOrder(response)
    }

    fun expireDoorWait(orderId: UUID): OrderPayload {
        val response = post("/api/orders/$orderId/door-wait-expired", "{}")
        return parseOrder(response)
    }

    fun lifecycle(orderId: UUID): List<TimelinePayload> {
        val response = get("/api/orders/$orderId/lifecycle")
        val array = JSONArray(response)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            TimelinePayload(
                status = LifecycleStatus.valueOf(item.getString("status")),
                message = item.getString("message"),
                occurredAt = item.getString("occurredAt")
            )
        }
    }

    private fun get(path: String): String = execute(Request.Builder().url("$baseUrl$path").get().build())

    private fun post(path: String, body: String): JSONObject {
        val requestBody = body.toRequestBody("application/json".toMediaType())
        val response = execute(Request.Builder().url("$baseUrl$path").post(requestBody).build())
        return JSONObject(response)
    }

    private fun execute(request: Request): String {
        httpClient.newCall(request).execute().use { response ->
            val payload = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(payload.ifBlank { "Request failed with ${response.code}" })
            }
            return payload
        }
    }

    private fun parseOrder(json: JSONObject) = OrderPayload(
        id = UUID.fromString(json.getString("id")),
        customerId = UUID.fromString(json.getString("customerId")),
        serviceRegion = json.getString("serviceRegion"),
        status = LifecycleStatus.valueOf(json.getString("status")),
        serviceTier = ServiceTier.valueOf(json.getString("serviceTier")),
        operationalWindow = OperationalWindow.valueOf(json.getString("operationalWindow")),
        serviceDate = json.getString("serviceDate"),
        quotedFeeCents = json.getInt("quotedFeeCents"),
        waitPenaltyApplied = json.getBoolean("waitPenaltyApplied")
    )

    private fun parseOrder(raw: String) = parseOrder(JSONObject(raw))

    data class OrderPayload(
        val id: UUID,
        val customerId: UUID,
        val serviceRegion: String,
        val status: LifecycleStatus,
        val serviceTier: ServiceTier,
        val operationalWindow: OperationalWindow,
        val serviceDate: String,
        val quotedFeeCents: Int,
        val waitPenaltyApplied: Boolean
    )

    data class TimelinePayload(
        val status: LifecycleStatus,
        val message: String,
        val occurredAt: String
    )
}
