package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class ApiException(message: String) : Exception(message)

data class ApiUser(
    val id: String,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val createdAt: String,
)

data class ApiAuth(val token: String, val user: ApiUser)

data class ApiService(
    val id: String,
    val providerId: String,
    val providerName: String,
    val title: String,
    val description: String,
    val category: String,
    val priceEstimate: String,
    val durationEstimate: String,
    val isActive: Boolean,
    val createdAt: String,
)

data class ApiRequest(
    val id: String,
    val serviceId: String,
    val serviceTitle: String,
    val serviceCategory: String,
    val priceEstimate: String,
    val requesterId: String,
    val requesterName: String,
    val providerId: String,
    val providerName: String,
    val description: String,
    val status: RequestStatus,
    val createdAt: String,
    val updatedAt: String,
)

/**
 * Cliente HTTP del backend FixFlow (carpeta /backend).
 *
 * BASE_URL usa 10.0.2.2, que es como el emulador de Android ve el "localhost" de tu computadora.
 * Si pruebas en un teléfono físico, cambia esta IP por la IP de tu computadora en la red WiFi
 * (por ejemplo http://192.168.1.25:3000/api).
 */
object FixFlowApi {
    const val BASE_URL = "http://10.0.2.2:3000/api"
    private const val TAG = "FixFlowApi"

    @Volatile
    var token: String? = null

    private val jsonType = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private suspend fun call(method: String, path: String, body: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            val builder = Request.Builder().url(BASE_URL + path)
            token?.let { builder.header("Authorization", "Bearer $it") }
            val requestBody = when {
                body != null -> body.toString().toRequestBody(jsonType)
                method == "GET" || method == "DELETE" -> null
                else -> "{}".toRequestBody(jsonType)
            }
            builder.method(method, requestBody)
            Log.d(TAG, "→ $method $BASE_URL$path")
            try {
                client.newCall(builder.build()).execute().use { response ->
                    val text = response.body?.string().orEmpty()
                    Log.d(TAG, "← ${response.code} $method $path")
                    if (!response.isSuccessful) {
                        throw ApiException(errorMessage(text, response.code))
                    }
                    text
                }
            } catch (e: IOException) {
                Log.e(TAG, "Sin conexión con $BASE_URL", e)
                throw ApiException("No se pudo conectar con el servidor. Verifica que el backend esté encendido.")
            }
        }

    private fun errorMessage(text: String, code: Int): String =
        runCatching { JSONObject(text).getString("error") }.getOrNull() ?: "Error del servidor ($code)."

    // ---- Auth ----
    suspend fun login(email: String, password: String): ApiAuth {
        val body = JSONObject().put("email", email).put("password", password)
        return parseAuth(call("POST", "/auth/login", body))
    }

    suspend fun register(fullName: String, email: String, password: String, role: UserRole): ApiAuth {
        val body = JSONObject()
            .put("fullName", fullName)
            .put("email", email)
            .put("password", password)
            .put("role", role.name)
        return parseAuth(call("POST", "/auth/register", body))
    }

    // ---- Servicios ----
    suspend fun listServices(): List<ApiService> = parseServices(call("GET", "/services"))

    suspend fun listMyServices(): List<ApiService> = parseServices(call("GET", "/services/mine"))

    suspend fun publishService(
        title: String,
        description: String,
        category: String,
        priceEstimate: String,
        durationEstimate: String,
    ): ApiService {
        val body = JSONObject()
            .put("title", title)
            .put("description", description)
            .put("category", category)
            .put("priceEstimate", priceEstimate)
            .put("durationEstimate", durationEstimate)
        return parseService(JSONObject(call("POST", "/services", body)))
    }

    suspend fun editService(
        id: String,
        title: String? = null,
        description: String? = null,
        category: String? = null,
        priceEstimate: String? = null,
        durationEstimate: String? = null,
        isActive: Boolean? = null,
    ): ApiService {
        val body = JSONObject()
        title?.let { body.put("title", it) }
        description?.let { body.put("description", it) }
        category?.let { body.put("category", it) }
        priceEstimate?.let { body.put("priceEstimate", it) }
        durationEstimate?.let { body.put("durationEstimate", it) }
        isActive?.let { body.put("isActive", it) }
        return parseService(JSONObject(call("PATCH", "/services/$id", body)))
    }

    // ---- Solicitudes ----
    suspend fun listRequests(): List<ApiRequest> {
        val array = JSONArray(call("GET", "/requests"))
        return List(array.length()) { parseRequest(array.getJSONObject(it)) }
    }

    suspend fun createRequest(serviceId: String, description: String): ApiRequest {
        val body = JSONObject().put("serviceId", serviceId).put("description", description)
        return parseRequest(JSONObject(call("POST", "/requests", body)))
    }

    /** action: accept | reject | cancel | start | complete */
    suspend fun changeRequestStatus(id: String, action: String): ApiRequest {
        val body = JSONObject().put("action", action)
        return parseRequest(JSONObject(call("PATCH", "/requests/$id/status", body)))
    }

    // ---- Parsers ----
    private fun parseAuth(text: String): ApiAuth {
        val json = JSONObject(text)
        val user = json.getJSONObject("user")
        return ApiAuth(
            token = json.getString("token"),
            user = ApiUser(
                id = user.getString("id"),
                fullName = user.getString("fullName"),
                email = user.getString("email"),
                role = UserRole.entries.firstOrNull { it.name == user.getString("role") } ?: UserRole.REQUESTER,
                createdAt = user.getString("createdAt"),
            ),
        )
    }

    private fun parseServices(text: String): List<ApiService> {
        val array = JSONArray(text)
        return List(array.length()) { parseService(array.getJSONObject(it)) }
    }

    private fun parseService(json: JSONObject) = ApiService(
        id = json.getString("id"),
        providerId = json.getString("providerId"),
        providerName = json.getString("providerName"),
        title = json.getString("title"),
        description = json.getString("description"),
        category = json.getString("category"),
        priceEstimate = json.getString("priceEstimate"),
        durationEstimate = json.getString("durationEstimate"),
        isActive = json.getBoolean("isActive"),
        createdAt = json.getString("createdAt"),
    )

    private fun parseRequest(json: JSONObject) = ApiRequest(
        id = json.getString("id"),
        serviceId = json.getString("serviceId"),
        serviceTitle = json.getString("serviceTitle"),
        serviceCategory = json.getString("serviceCategory"),
        priceEstimate = json.getString("priceEstimate"),
        requesterId = json.getString("requesterId"),
        requesterName = json.getString("requesterName"),
        providerId = json.getString("providerId"),
        providerName = json.getString("providerName"),
        description = json.getString("description"),
        status = RequestStatus.entries.firstOrNull { it.name == json.getString("status") } ?: RequestStatus.PENDING,
        createdAt = json.getString("createdAt"),
        updatedAt = json.getString("updatedAt"),
    )
}
