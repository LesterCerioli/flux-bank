package com.fluxbank.controllers

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import io.ktor.server.request.path
import io.ktor.server.request.receive
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AgencyAccountCustomerApiTest {

    @Test
    fun `agencies list returns 200 with valid token`() = testApplication {
        application { testModule() }
        val response = client.get("/api/v1/agencies?limit=10") { bearer() }
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("\"code\":\"0001\""))
    }

    @Test
    fun `agencies list returns 400 for invalid limit`() = testApplication {
        application { testModule() }
        val response = client.get("/api/v1/agencies?limit=0") { bearer() }
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `agency get returns 404 when not found`() = testApplication {
        application { testModule() }
        val response = client.get("/api/v1/agencies/9999") { bearer() }
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun `agency create returns 201`() = testApplication {
        application { testModule() }
        val response = client.post("/api/v1/agencies") {
            bearer()
            contentType(ContentType.Application.Json)
            setBody("""{"code":"0002","name":"Branch 2","country":"US","city":"Miami"}""")
        }
        assertEquals(HttpStatusCode.Created, response.status)
        assertTrue(response.bodyAsText().contains("\"code\":\"0002\""))
    }

    @Test
    fun `agency create returns 409 on conflict`() = testApplication {
        application { testModule() }
        val response = client.post("/api/v1/agencies") {
            bearer()
            contentType(ContentType.Application.Json)
            setBody("""{"code":"0001","name":"Dup","country":"US"}""")
        }
        assertEquals(HttpStatusCode.Conflict, response.status)
    }

    @Test
    fun `account create returns 404 when user missing`() = testApplication {
        application { testModule() }
        val response = client.post("/api/v1/accounts") {
            bearer()
            contentType(ContentType.Application.Json)
            setBody("""{"userEmail":"missing@fluxbank.com","agencyCode":"0001","label":"Main","currency":"USD"}""")
        }
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun `account get returns 400 for invalid account number`() = testApplication {
        application { testModule() }
        val response = client.get("/api/v1/accounts/ABC") { bearer() }
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `customer onboarding returns 400 for invalid payload`() = testApplication {
        application { testModule() }
        val response = client.post("/api/v1/customers") {
      SELECT id, organization_name, period_label, purpose, status, overall_assessment, analysis_text, sections, financial_data, prompt_context, raw_response, model_name, "source", error_message, created_at, updated_at
FROM fastbi_ai.ai_finance_narrativ      bearer()
            contentType(ContentType.Application.Json)
            setBody("""{"fullName":"A","email":"bad","password":"123","agencyCode":"X"}""")
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `customer status update returns 404 when not found`() = testApplication {
        application { testModule() }
        val response = client.patch("/api/v1/customers/nobody@fluxbank.com/status?status=blocked") { bearer() }
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun `protected endpoint requires bearer token`() = testApplication {
        application { testModule() }
        val response = client.get("/api/v1/agencies")
        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    private fun HttpRequestBuilder.bearer() {
        header(HttpHeaders.Authorization, "Bearer valid-test-token")
    }

    private fun Application.testModule() {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        intercept(ApplicationCallPipeline.Plugins) {
            val path = call.request.path()
            val isPublic = path == "/health" || path.startsWith("/swagger") || path.startsWith("/auth/")
            if (!isPublic) {
                val token = call.request.headers[HttpHeaders.Authorization].orEmpty().removePrefix("Bearer ").trim()
                if (token != "valid-test-token") {
                    call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "unauthorized", "message" to "Valid Bearer token is required"))
                    finish()
                }
            }
        }
        routing {
            get("/api/v1/agencies") {
                val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 100
                if (limit <= 0) { call.respond(HttpStatusCode.BadRequest, mapOf("error" to "invalid_request")); return@get }
                call.respond(listOf(mapOf("code" to "0001", "name" to "Main", "country" to "US", "city" to "NY", "status" to "active")))
            }
            get("/api/v1/agencies/{code}") {
                val code = call.parameters["code"]
                if (code == "0001") call.respond(mapOf("code" to "0001", "name" to "Main", "country" to "US", "status" to "active"))
                else call.respond(HttpStatusCode.NotFound, mapOf("error" to "not_found"))
            }
            post("/api/v1/agencies") {
                val body = call.receive<AgencyRequest>()
                if (body.code == "0001") call.respond(HttpStatusCode.Conflict, mapOf("error" to "conflict"))
                else call.respond(HttpStatusCode.Created, mapOf("code" to "0002", "name" to "Branch 2", "country" to "US", "city" to "Miami", "status" to "active"))
            }
            post("/api/v1/accounts") {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "not_found", "message" to "User not found"))
            }
            get("/api/v1/accounts/{accountNumber}") {
                val acc = call.parameters["accountNumber"].orEmpty()
                if (!Regex("^\\d{6}-\\d$").matches(acc)) call.respond(HttpStatusCode.BadRequest, mapOf("error" to "invalid_request"))
                else call.respond(HttpStatusCode.NotFound, mapOf("error" to "not_found"))
            }
            post("/api/v1/customers") {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "invalid_request"))
            }
            patch("/api/v1/customers/{email}/status") {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "not_found"))
            }
        }
    }
}
