package com.fluxbank.controllers

import com.fluxbank.services.AgencyService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.agencyController(agencyService: AgencyService = AgencyService) {

    // @Summary List Agencies
    // @Description Lists active banking branches for onboarding selection
    // @Tags Agency
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param limit query int false "Max number of results (1-500)"
    // @Success 200 {array} AgencyResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Router /api/v1/agencies [get]
    get("/api/v1/agencies") {
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 100
        if (limit <= 0 || limit > 500) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "limit must be between 1 and 500"))
            return@get
        }
        val items = agencyService.listActive(limit).map {
            AgencyResponse(code = it.code, name = it.name, country = it.country, city = it.city, status = it.status)
        }
        call.respond(HttpStatusCode.OK, items)
    }

    // @Summary Get Agency
    // @Description Resolves a banking branch by code
    // @Tags Agency
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param code path string true "Agency code"
    // @Success 200 {object} AgencyResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "Agency not found"
    // @Router /api/v1/agencies/{code} [get]
    get("/api/v1/agencies/{code}") {
        val code = RequestValidation.normalizeCode(call.parameters["code"] ?: "")
        if (!RequestValidation.isValidAgencyCode(code)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid agency code"))
            return@get
        }
        val agency = agencyService.resolveByCode(code)
        if (agency == null) {
            call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "Agency not found"))
            return@get
        }
        call.respond(HttpStatusCode.OK, AgencyResponse(agency.code, agency.name, agency.country, agency.city, agency.status))
    }

    // @Summary Create Agency
    // @Description Creates a banking branch
    // @Tags Agency
    // @Accept json
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param request body AgencyRequest true "Agency payload"
    // @Success 201 {object} AgencyResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 409 {object} ApiErrorResponse "Agency already exists"
    // @Router /api/v1/agencies [post]
    post("/api/v1/agencies") {
        val req = try {
            call.receive<AgencyRequest>()
        } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid request body"))
            return@post
        }
        val code = RequestValidation.normalizeCode(req.code)
        val name = req.name.trim()
        val country = req.country.trim().uppercase().ifBlank { "US" }
        if (!RequestValidation.isValidAgencyCode(code) || name.length < 2 || country.length != 2) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "code, name and country are required"))
            return@post
        }
        val created = agencyService.createAgency(code = code, name = name, country = country, city = req.city?.trim())
        if (created == null) {
            call.respond(HttpStatusCode.Conflict, ApiErrorResponse("conflict", "Agency already exists"))
            return@post
        }
        val agency = agencyService.resolveByCode(code)!!
        call.respond(HttpStatusCode.Created, AgencyResponse(agency.code, agency.name, agency.country, agency.city, agency.status))
    }
}
