package com.fluxbank.controllers

import com.fluxbank.services.AccountAgencyService
import com.fluxbank.services.UserService
import com.fluxbank.services.AgencyService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.accountController(
    accountService: AccountAgencyService = AccountAgencyService,
    userService: UserService = UserService,
    agencyService: AgencyService = AgencyService
) {

    // @Summary Create Account
    // @Description Creates a bank account for an existing user in a selected agency
    // @Tags Account
    // @Accept json
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param request body CreateAccountRequest true "Account payload"
    // @Success 201 {object} AccountResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "User or agency not found"
    // @Failure 500 {object} ApiErrorResponse "Internal error"
    // @Router /api/v1/accounts [post]
    post("/api/v1/accounts") {
        val req = try {
            call.receive<CreateAccountRequest>()
        } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid request body"))
            return@post
        }
        val email = RequestValidation.normalizeEmail(req.userEmail)
        val agencyCode = RequestValidation.normalizeCode(req.agencyCode)
        val label = req.label.trim().ifBlank { "Main Account" }
        val currency = req.currency.trim().uppercase().ifBlank { "USD" }

        if (!RequestValidation.isValidEmail(email) || !RequestValidation.isValidAgencyCode(agencyCode) ||
            !RequestValidation.isValidLabel(label) || !RequestValidation.isValidCurrency(currency)
        ) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid account request"))
            return@post
        }
        if (userService.resolveByEmail(email) == null) {
            call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "User not found"))
            return@post
        }
        if (agencyService.resolveByCode(agencyCode) == null) {
            call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "Agency not found"))
            return@post
        }

        val accountNumber = accountService.createAccount(
            userEmail = email,
            agencyCode = agencyCode,
            label = label,
            currency = currency
        )
        if (accountNumber == null) {
            call.respond(HttpStatusCode.InternalServerError, ApiErrorResponse("internal_error", "Could not create account"))
            return@post
        }
        val created = accountService.resolveByAccountNumber(accountNumber)!!
        call.respond(
            HttpStatusCode.Created,
            AccountResponse(
                accountNumber = created.accountNumber,
                userEmail = created.userEmail,
                agencyCode = created.agencyCode,
                label = created.label,
                currency = created.currency
            )
        )
    }

    // @Summary Get Account
    // @Description Resolves an account by account number
    // @Tags Account
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param accountNumber path string true "Account number (XXXXXX-X)"
    // @Success 200 {object} AccountResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid account number"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "Account not found"
    // @Router /api/v1/accounts/{accountNumber} [get]
    get("/api/v1/accounts/{accountNumber}") {
        val accountNumber = call.parameters["accountNumber"]?.trim().orEmpty()
        if (!RequestValidation.isValidAccountNumber(accountNumber)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid account number"))
            return@get
        }
        val account = accountService.resolveByAccountNumber(accountNumber)
        if (account == null) {
            call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "Account not found"))
            return@get
        }
        call.respond(HttpStatusCode.OK, AccountResponse(account.accountNumber, account.userEmail, account.agencyCode, account.label, account.currency))
    }

    // @Summary List Accounts by Agency
    // @Description Lists accounts for a banking branch
    // @Tags Account
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param agencyCode query string true "Agency code"
    // @Param limit query int false "Limit (1-500)"
    // @Success 200 {array} AccountResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Router /api/v1/accounts [get]
    get("/api/v1/accounts") {
        val agencyCode = RequestValidation.normalizeCode(call.request.queryParameters["agencyCode"] ?: "")
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 100
        if (!RequestValidation.isValidAgencyCode(agencyCode) || limit <= 0 || limit > 500) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "agencyCode and valid limit are required"))
            return@get
        }
        val items = accountService.listByAgencyCode(agencyCode, limit).map {
            AccountResponse(it.accountNumber, it.userEmail, it.agencyCode, it.label, it.currency)
        }
        call.respond(HttpStatusCode.OK, items)
    }

    // @Summary List Accounts by Agency (path)
    // @Description Lists accounts for a banking branch (path param)
    // @Tags Account
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param code path string true "Agency code"
    // @Param limit query int false "Limit (1-500)"
    // @Success 200 {array} AccountResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Router /api/v1/agencies/{code}/accounts [get]
    get("/api/v1/agencies/{code}/accounts") {
        val agencyCode = RequestValidation.normalizeCode(call.parameters["code"] ?: "")
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 100
        if (!RequestValidation.isValidAgencyCode(agencyCode) || limit <= 0 || limit > 500) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "agencyCode and valid limit are required"))
            return@get
        }
        val items = accountService.listByAgencyCode(agencyCode, limit).map {
            AccountResponse(it.accountNumber, it.userEmail, it.agencyCode, it.label, it.currency)
        }
        call.respond(HttpStatusCode.OK, items)
    }
}
