package com.fluxbank

import com.fluxbank.db.DatabaseFactory
import com.fluxbank.routes.bankRoutes
import com.fluxbank.controllers.authController
import com.fluxbank.controllers.accountController
import com.fluxbank.controllers.agencyController
import com.fluxbank.controllers.customerController
import com.fluxbank.services.AuthTokenService
import io.ktor.server.request.path

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main() {
    val port = Env.get("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, module = Application::module).start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init(environment.config)

    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = false
                ignoreUnknownKeys = true
                encodeDefaults = true
            }
        )
    }
    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
    }
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled error", cause)
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "internal_error", "message" to "Unexpected error"))
        }
    }

    val authTokenService = AuthTokenService()
    intercept(ApplicationCallPipeline.Plugins) {
        val path = call.request.path()
        val isPublic = path == "/health" ||
            path.startsWith("/swagger") ||
            path.startsWith("/openapi") ||
            path.startsWith("/auth/")

        if (!isPublic) {
            val authHeader = call.request.headers[HttpHeaders.Authorization].orEmpty()
            val token = authHeader.removePrefix("Bearer ").trim()
            val valid = token.isNotBlank() && runCatching { authTokenService.validateToken(token) }.getOrDefault(false)
            if (!valid) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "unauthorized", "message" to "Valid Bearer token is required"))
                finish()
            }
        }
    }

    routing {
        get("/health") { call.respond(mapOf("status" to "ok")) }
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")
        bankRoutes()
        authController(authTokenService)
        agencyController()
        accountController()
        customerController()
    }
}
