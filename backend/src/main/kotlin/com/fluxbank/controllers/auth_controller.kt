package com.fluxbank.controllers

import com.fluxbank.services.AuthTokenService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.temporal.ChronoUnit

@Serializable
data class GenerateTokenRequest(
    val client_id: String = "",
    val secret: String = ""
)

@Serializable
data class ValidateTokenRequest(
    val token: String = ""
)

fun Route.authController(authService: AuthTokenService = AuthTokenService()) {

    // GenerateTokenHandler godoc
    // @Summary Generate Token
    // @Description Generates a new JWT token for API access
    // @Tags Auth
    // @Accept json
    // @Produce json
    // @Param credentials body GenerateTokenRequest true "Client credentials"
    // @Success 201 {object} TokenResponse "Token generated successfully"
    // @Failure 400 {object} ErrorResponse "Invalid request"
    // @Failure 401 {object} ErrorResponse "Invalid credentials"
    // @Failure 500 {object} ErrorResponse "Internal server error"
    // @Router /auth/token [post]
    post("/auth/token") {
        val req = try {
            call.receive<GenerateTokenRequest>()
        } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
            return@post
        }

        if (req.client_id.isBlank() || req.secret.isBlank()) {
            call.respond(
                HttpStatusCode.BadRequest,
                mapOf("error" to "client_id and secret are required")
            )
            return@post
        }

        try {
            val result = authService.generateToken(req.client_id, req.secret)
            val expiresAt = Instant.now().plus(2, ChronoUnit.HOURS).toString()
            call.respond(
                HttpStatusCode.Created,
                mapOf(
                    "token" to result.token,
                    "client_id" to result.clientId,
                    "expires_at" to expiresAt
                )
            )
        } catch (e: Exception) {
            if (e.message == "invalid client_id or secret") {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf(
                        "error" to "Invalid credentials",
                        "details" to (e.message ?: "invalid client_id or secret")
                    )
                )
            } else {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf(
                        "error" to "Failed to generate token",
                        "details" to (e.message ?: "internal error")
                    )
                )
            }
        }
    }

    // ValidateTokenHandler handles token validation requests
    // @Summary Validate Token
    // @Description Validates a JWT token
    // @Tags Auth
    // @Accept json
    // @Produce json
    // @Param token body string true "JWT Token"
    // @Success 200 {object} controllers.APIResponse
    // @Failure 400 {object} controllers.APIResponse
    // @Failure 401 {object} controllers.APIResponse
    // @Router /auth/validate [post]
    post("/auth/validate") {
        val req = try {
            call.receive<ValidateTokenRequest>()
        } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
            return@post
        }

        val isValid = try {
            authService.validateToken(req.token)
        } catch (e: Exception) {
            call.respond(
                HttpStatusCode.Unauthorized,
                mapOf(
                    "error" to "NOT AUTHORIZED",
                    "reason" to (e.message ?: "invalid token or expired")
                )
            )
            return@post
        }

        if (!isValid) {
            call.respond(
                HttpStatusCode.Unauthorized,
                mapOf(
                    "error" to "NOT AUTHORIZED",
                    "reason" to "invalid token or expired"
                )
            )
            return@post
        }

        call.respond(
            HttpStatusCode.OK,
            mapOf(
                "message" to "SUCCESS",
                "status" to "AUTHORIZED"
            )
        )
    }
}
