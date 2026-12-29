package com.fluxbank.app.data.api

import com.fluxbank.app.data.model.AccountResponse
import com.fluxbank.app.data.model.AgencyResponse
import com.fluxbank.app.data.model.ApiErrorResponse
import com.fluxbank.app.data.model.GenerateTokenRequest
import com.fluxbank.app.data.model.GenerateTokenResponse
import com.fluxbank.app.data.model.OnboardingRequest
import com.fluxbank.app.data.model.OnboardingResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class FluxApiException(
    val statusCode: Int,
    override val message: String,
    val code: String? = null
) : Exception(message)

class FluxApiClient(
    private val baseUrl: String,
    private val clientId: String,
    private val clientSecret: String
) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
        defaultRequest {
            url(baseUrl.trimEnd('/') + "/")
        }
    }

    suspend fun generateToken(): String {
        if (clientId.isBlank() || clientSecret.isBlank()) {
            throw FluxApiException(0, "Missing API client credentials. Configure CLIENT_ID_1 and SECRET_1 in .env.")
        }
        val response: HttpResponse = client.post("auth/token") {
            contentType(ContentType.Application.Json)
            setBody(GenerateTokenRequest(clientId = clientId, secret = clientSecret))
        }
        val token = response.bodyOrThrow<GenerateTokenResponse>().token
        if (token.isBlank()) throw FluxApiException(response.status.value, "Token generation returned an empty token.")
        return token
    }

    suspend fun listAgencies(): List<AgencyResponse> {
        val token = generateToken()
        val response: HttpResponse = client.get("api/v1/agencies") {
            bearer(token)
            parameter("limit", 100)
        }
        return response.bodyOrThrow()
    }

    suspend fun onboardCustomer(request: OnboardingRequest): OnboardingResponse {
        val token = generateToken()
        val response: HttpResponse = client.post("api/v1/customers") {
            bearer(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return response.bodyOrThrow()
    }

    suspend fun getAccount(accountNumber: String): AccountResponse {
        val token = generateToken()
        val response: HttpResponse = client.get("api/v1/accounts/$accountNumber") {
            bearer(token)
        }
        return response.bodyOrThrow()
    }

    private fun io.ktor.client.request.HttpRequestBuilder.bearer(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
        parameter("token", token)
    }

    private suspend inline fun <reified T> HttpResponse.bodyOrThrow(): T {
        if (status.isSuccess()) return body()
        val raw = runCatching { bodyAsText() }.getOrDefault("")
        val parsed = runCatching { json.decodeFromString(ApiErrorResponse.serializer(), raw) }.getOrNull()
        val message = parsed?.message?.takeIf { it.isNotBlank() }
            ?: "Request failed (${status.value})"
        throw FluxApiException(status.value, message, parsed?.error)
    }

    fun close() {
        client.close()
    }
}
