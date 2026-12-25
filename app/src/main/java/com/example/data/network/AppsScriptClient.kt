package com.example.data.network

import com.example.data.model.CheckInRequest
import com.example.data.model.CheckInResponse
import com.example.data.model.ConfigResponse
import com.example.data.model.DashboardResponse
import com.example.data.model.EmployeesResponse
import com.example.data.model.HistoryResponse
import com.example.data.model.PingResponse
import com.example.data.model.SaveOfficeConfigRequest
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class AppsScriptClient {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(35, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun ping(webAppUrl: String, apiSecret: String): Result<PingResponse> =
        withContext(Dispatchers.IO) {
            executeGet(
                webAppUrl = webAppUrl,
                params = buildMap {
                    put("action", "ping")
                    if (apiSecret.isNotBlank()) put("apiKey", apiSecret.trim())
                },
                clazz = PingResponse::class.java
            )
        }

    suspend fun fetchDashboard(
        webAppUrl: String,
        apiSecret: String,
        date: String
    ): Result<DashboardResponse> = withContext(Dispatchers.IO) {
        executeGet(
            webAppUrl = webAppUrl,
            params = buildMap {
                put("action", "dashboard")
                put("date", date)
                if (apiSecret.isNotBlank()) put("apiKey", apiSecret.trim())
            },
            clazz = DashboardResponse::class.java
        )
    }

    suspend fun fetchHistory(
        webAppUrl: String,
        apiSecret: String,
        nip: String,
        deviceId: String = "",
        deviceInfo: String = ""
    ): Result<HistoryResponse> = withContext(Dispatchers.IO) {
        executeGet(
            webAppUrl = webAppUrl,
            params = buildMap {
                put("action", "history")
                put("nip", nip)
                if (deviceId.isNotBlank()) put("deviceId", deviceId.trim())
                if (deviceInfo.isNotBlank()) put("deviceInfo", deviceInfo.trim())
                if (apiSecret.isNotBlank()) put("apiKey", apiSecret.trim())
            },
            clazz = HistoryResponse::class.java
        )
    }

    suspend fun fetchOfficeConfig(
        webAppUrl: String,
        apiSecret: String,
        nip: String = "",
        deviceId: String = "",
        deviceInfo: String = ""
    ): Result<ConfigResponse> = withContext(Dispatchers.IO) {
        executeGet(
            webAppUrl = webAppUrl,
            params = buildMap {
                put("action", "config")
                if (nip.isNotBlank()) put("nip", nip.trim())
                if (deviceId.isNotBlank()) put("deviceId", deviceId.trim())
                if (deviceInfo.isNotBlank()) put("deviceInfo", deviceInfo.trim())
                if (apiSecret.isNotBlank()) put("apiKey", apiSecret.trim())
            },
            clazz = ConfigResponse::class.java
        )
    }

    suspend fun loginEmployee(
        webAppUrl: String,
        apiSecret: String,
        nip: String,
        deviceId: String,
        deviceInfo: String
    ): Result<ConfigResponse> = withContext(Dispatchers.IO) {
        executeGet(
            webAppUrl = webAppUrl,
            params = buildMap {
                put("action", "login")
                put("nip", nip.trim())
                if (deviceId.isNotBlank()) put("deviceId", deviceId.trim())
                if (deviceInfo.isNotBlank()) put("deviceInfo", deviceInfo.trim())
                if (apiSecret.isNotBlank()) put("apiKey", apiSecret.trim())
            },
            clazz = ConfigResponse::class.java
        )
    }

    suspend fun fetchEmployees(
        webAppUrl: String,
        apiSecret: String
    ): Result<EmployeesResponse> = withContext(Dispatchers.IO) {
        executeGet(
            webAppUrl = webAppUrl,
            params = buildMap {
                put("action", "employees")
                if (apiSecret.isNotBlank()) put("apiKey", apiSecret.trim())
            },
            clazz = EmployeesResponse::class.java
        )
    }

    suspend fun submitAttendance(
        webAppUrl: String,
        requestBody: CheckInRequest
    ): Result<CheckInResponse> = withContext(Dispatchers.IO) {
        executePost(
            webAppUrl = webAppUrl,
            payload = requestBody,
            requestClazz = CheckInRequest::class.java,
            responseClazz = CheckInResponse::class.java
        )
    }

    suspend fun saveOfficeConfig(
        webAppUrl: String,
        requestBody: SaveOfficeConfigRequest
    ): Result<PingResponse> = withContext(Dispatchers.IO) {
        executePost(
            webAppUrl = webAppUrl,
            payload = requestBody,
            requestClazz = SaveOfficeConfigRequest::class.java,
            responseClazz = PingResponse::class.java
        )
    }

    private fun <T> executeGet(
        webAppUrl: String,
        params: Map<String, String>,
        clazz: Class<T>
    ): Result<T> {
        val cleanUrl = webAppUrl.trim()
        val parsed = cleanUrl.toHttpUrlOrNull()
            ?: return Result.failure(IllegalArgumentException("URL Apps Script tidak valid."))

        val urlBuilder = parsed.newBuilder()
        params.forEach { (k, v) -> urlBuilder.addQueryParameter(k, v) }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .get()
            .build()

        return executeAndParse(request, clazz)
    }

    private fun <Req, Resp> executePost(
        webAppUrl: String,
        payload: Req,
        requestClazz: Class<Req>,
        responseClazz: Class<Resp>
    ): Result<Resp> {
        val cleanUrl = webAppUrl.trim()
        val parsed = cleanUrl.toHttpUrlOrNull()
            ?: return Result.failure(IllegalArgumentException("URL Apps Script tidak valid."))

        val jsonPayload = moshi.adapter(requestClazz).toJson(payload)
        val request = Request.Builder()
            .url(parsed)
            .post(jsonPayload.toRequestBody(jsonMediaType))
            .build()

        return executeAndParse(request, responseClazz)
    }

    private fun <T> executeAndParse(request: Request, clazz: Class<T>): Result<T> {
        return try {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return Result.failure(
                        IOException("HTTP ${response.code}: Gagal menghubungi Apps Script.")
                    )
                }
                val trimmed = rawBody.trimStart()
                if (trimmed.startsWith("<") || trimmed.startsWith("<!DOCTYPE", ignoreCase = true)) {
                    return Result.failure(
                        IllegalStateException(
                            "Apps Script mengembalikan halaman HTML. Pastikan deployment Web App diatur ke 'Siapa saja (Anyone)'."
                        )
                    )
                }
                val parsed = moshi.adapter(clazz).fromJson(rawBody)
                    ?: return Result.failure(IOException("Respons JSON dari Apps Script kosong."))
                Result.success(parsed)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
