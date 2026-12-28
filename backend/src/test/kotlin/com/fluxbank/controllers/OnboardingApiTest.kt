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
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OnboardingApiTest {

    @Test
    fun `protected endpoint rejects missing bearer token`() = testApplication {
        application { testModule() }
        val response = client.get("/api/v1/agencies")
        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun `protected endpoint rejects invalid bearer token`() = testApplication {
        application { testModule() }
        val response = client.get("/api/v1/agencies") {
            header(HttpHeaders.Authorization, "Bearer invalid")
        }
        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun `public health endpoint stays accessible`() = testApplication {
        application { testModule() }
        val response = client.get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("\"status\":\"ok\""))
    }

    private fun Application.testModule() {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        intercept(ApplicationCallPipeline.Plugins) {
            val path = call.request.path()
            val isPublic = path == "/health" || path.startsWith("/swagger") || path.startsWith("/auth/") || path.startsWith("/alpha/")
            if (!isPublic) {
                val token = call.request.headers[HttpHeaders.Authorization].orEmpty().removePrefix("Bearer ").trim()
                if (token != "valid-test-token") {
                    call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "unauthorized", "message" to "Valid Bearer token is required"))
                    finish()
                }
            }
        }
        routing {
            get("/health") { call.respond(mapOf("status" to "ok")) }
            get("/api/v1/agencies") { call.respond(listOf(mapOf("code" to "0001", "name" to "Main"))) }
        }
    }
}
