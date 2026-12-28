package com.fluxbank.controllers

import com.fluxbank.services.CustomerAuthService
import com.fluxbank.services.CustomerService
import com.fluxbank.services.OnboardingException
import com.fluxbank.services.OnboardingService
import com.fluxbank.services.PasswordChangeResult
import com.fluxbank.services.UserService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.customerController(
    onboardingService: OnboardingService = OnboardingService,
    customerService: CustomerService = CustomerService,
    customerAuthService: CustomerAuthService = CustomerAuthService,
    userService: UserService = UserService
) {

    // @Summary Onboard Customer
    // @Description Registers a customer, creates the account and links it to the selected agency
    // @Tags Customer
    // @Accept json
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param request body OnboardingRequest true "Onboarding payload"
    // @Success 201 {object} OnboardingResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "Agency not found"
    // @Failure 500 {object} ApiErrorResponse "Internal error"
    // @Router /api/v1/customers [post]
    post("/api/v1/customers") {
        val req = try {
            call.receive<OnboardingRequest>()
        } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid request body"))
            return@post
        }

        val fullName = req.fullName.trim()
        val email = RequestValidation.normalizeEmail(req.email)
        val locale = req.locale.trim().ifBlank { "en" }
        val agencyCode = RequestValidation.normalizeCode(req.agencyCode)
        val label = req.accountLabel.trim().ifBlank { "Main Account" }
        val currency = req.currency.trim().uppercase().ifBlank { "USD" }

        if (!RequestValidation.isValidName(fullName) || !RequestValidation.isValidEmail(email) ||
            !RequestValidation.isValidPassword(req.password) || !RequestValidation.isValidAgencyCode(agencyCode) ||
            !RequestValidation.isValidLabel(label) || !RequestValidation.isValidCurrency(currency)
        ) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid onboarding request"))
            return@post
        }

        try {
            val result = onboardingService.registerCustomer(
                fullName = fullName,
                email = email,
                password = req.password,
                locale = locale,
                agencyCode = agencyCode,
                label = label,
                currency = currency
            )
            call.respond(
                HttpStatusCode.Created,
                OnboardingResponse(
                    userEmail = result.userEmail,
                    accountNumber = result.accountNumber,
                    agencyCode = result.agencyCode,
                    status = result.status
                )
            )
        } catch (e: OnboardingException) {
            val status = when (e.code) {
                "agency_not_found" -> HttpStatusCode.NotFound
                else -> HttpStatusCode.BadRequest
            }
            call.respond(status, ApiErrorResponse(e.code, e.message))
        } catch (_: Exception) {
            call.respond(HttpStatusCode.InternalServerError, ApiErrorResponse("internal_error", "Could not complete onboarding"))
        }
    }

    // @Summary Get Customer by Email
    // @Description Resolves a customer by user email
    // @Tags Customer
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param email path string true "User email"
    // @Success 200 {object} CustomerResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid email"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "Customer not found"
    // @Router /api/v1/customers/by-email/{email} [get]
    get("/api/v1/customers/by-email/{email}") {
        val email = RequestValidation.normalizeEmail(call.parameters["email"] ?: "")
        if (!RequestValidation.isValidEmail(email)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid email"))
            return@get
        }
        val customer = customerService.resolveByUserEmail(email)
        if (customer == null) {
            call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "Customer not found"))
            return@get
        }
        call.respond(HttpStatusCode.OK, CustomerResponse(customer.userEmail, customer.accountNumber, customer.agencyCode, customer.status))
    }

    // @Summary Get Customer by Account
    // @Description Resolves a customer by account number
    // @Tags Customer
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param accountNumber path string true "Account number (XXXXXX-X)"
    // @Success 200 {object} CustomerResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid account number"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "Customer not found"
    // @Router /api/v1/customers/by-account/{accountNumber} [get]
    get("/api/v1/customers/by-account/{accountNumber}") {
        val accountNumber = call.parameters["accountNumber"]?.trim().orEmpty()
        if (!RequestValidation.isValidAccountNumber(accountNumber)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid account number"))
            return@get
        }
        val customer = customerService.resolveByAccountNumber(accountNumber)
        if (customer == null) {
            call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "Customer not found"))
            return@get
        }
        call.respond(HttpStatusCode.OK, CustomerResponse(customer.userEmail, customer.accountNumber, customer.agencyCode, customer.status))
    }

    // @Summary Update Customer Status
    // @Description Updates customer status by user email
    // @Tags Customer
    // @Accept json
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param email path string true "User email"
    // @Param status query string false "Status (active|blocked|pending|closed)"
    // @Param request body CustomerStatusRequest false "Status payload (alternative to query)"
    // @Success 200 {object} CustomerResponse
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "Customer not found"
    // @Router /api/v1/customers/{email}/status [patch]
    patch("/api/v1/customers/{email}/status") {
        val email = RequestValidation.normalizeEmail(call.parameters["email"] ?: "")
        val status = (call.request.queryParameters["status"] ?: runCatching { call.receive<CustomerStatusRequest>().status }.getOrDefault("")).trim().lowercase()
        if (!RequestValidation.isValidEmail(email)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid email"))
            return@patch
        }
        if (!RequestValidation.isValidStatus(status)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid status"))
            return@patch
        }
        val updated = customerService.updateStatusByUserEmail(email, status)
        if (!updated) {
            call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "Customer not found"))
            return@patch
        }
        val customer = customerService.resolveByUserEmail(email)!!
        call.respond(HttpStatusCode.OK, CustomerResponse(customer.userEmail, customer.accountNumber, customer.agencyCode, customer.status))
    }

    // @Summary Customer Login
    // @Description Authenticates a customer by agency code, account number and password. Requires Bearer token from POST /auth/token.
    // @Tags Customer
    // @Accept json
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param request body CustomerLoginRequest true "Login payload"
    // @Success 200 {object} ApiErrorResponse "Login successful"
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Invalid credentials"
    // @Router /api/v1/auth/login [post]
    post("/api/v1/auth/login") {
        val req = try {
            call.receive<CustomerLoginRequest>()
        } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid request body"))
            return@post
        }
        val agencyCode = RequestValidation.normalizeCode(req.agencyCode)
        val accountNumber = req.accountNumber.trim()
        if (!RequestValidation.isValidAgencyCode(agencyCode) || !RequestValidation.isValidAccountNumber(accountNumber) || req.password.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "agencyCode, accountNumber and password are required"))
            return@post
        }

        val authenticated = customerAuthService.authenticate(agencyCode, accountNumber, req.password)
        if (authenticated == null) {
            call.respond(HttpStatusCode.Unauthorized, ApiErrorResponse("invalid_credentials", "Invalid agency, account number or password"))
            return@post
        }

        call.respond(
            HttpStatusCode.OK,
            mapOf(
                "message" to "Login successful",
                "customer" to mapOf(
                    "email" to authenticated.userEmail,
                    "full_name" to authenticated.fullName,
                    "account_number" to authenticated.accountNumber,
                    "agency_code" to authenticated.agencyCode
                )
            )
        )
    }

    // @Summary Change Password
    // @Description Changes customer password by email (requires old password)
    // @Tags Customer
    // @Accept json
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param email path string true "User email"
    // @Param request body ChangePasswordRequest true "Change password payload"
    // @Success 200 {object} ApiErrorResponse "Password changed successfully"
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "User not found"
    // @Router /api/v1/customers/{email}/change-password [post]
    post("/api/v1/customers/{email}/change-password") {
        val email = RequestValidation.normalizeEmail(call.parameters["email"] ?: "")
        if (!RequestValidation.isValidEmail(email)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid email"))
            return@post
        }
        val req = try { call.receive<ChangePasswordRequest>() } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid request body"))
            return@post
        }
        if (req.old_password.isBlank() || req.new_password.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "old_password and new_password are required"))
            return@post
        }
        if (!RequestValidation.isValidPassword(req.new_password)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Password must have at least 8 characters"))
            return@post
        }
        when (userService.changePasswordByEmail(email, req.old_password, req.new_password)) {
            PasswordChangeResult.SUCCESS -> call.respond(HttpStatusCode.OK, mapOf("message" to "Password changed successfully"))
            PasswordChangeResult.INVALID_CURRENT_PASSWORD -> call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid current password"))
            PasswordChangeResult.USER_NOT_FOUND -> call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "User not found"))
        }
    }

    // @Summary Reset Password
    // @Description Resets customer password by email (no old password verification)
    // @Tags Customer
    // @Accept json
    // @Produce json
    // @Security BearerAuth
    // @Param Authorization header string true "Bearer token"
    // @Param email path string true "User email"
    // @Param request body ResetPasswordRequest true "Reset password payload"
    // @Success 200 {object} ApiErrorResponse "Password reset successfully"
    // @Failure 400 {object} ApiErrorResponse "Invalid request"
    // @Failure 401 {object} ApiErrorResponse "Unauthorized"
    // @Failure 404 {object} ApiErrorResponse "User not found"
    // @Router /api/v1/customers/{email}/reset-password [post]
    post("/api/v1/customers/{email}/reset-password") {
        val email = RequestValidation.normalizeEmail(call.parameters["email"] ?: "")
        if (!RequestValidation.isValidEmail(email)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid email"))
            return@post
        }
        val req = try { call.receive<ResetPasswordRequest>() } catch (_: Exception) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid request body"))
            return@post
        }
        if (req.new_password.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "new_password is required"))
            return@post
        }
        if (!RequestValidation.isValidPassword(req.new_password)) {
            call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Password must have at least 8 characters"))
            return@post
        }
        when (userService.resetPasswordByEmail(email, req.new_password)) {
            PasswordChangeResult.SUCCESS -> call.respond(HttpStatusCode.OK, mapOf("message" to "Password reset successfully"))
            PasswordChangeResult.USER_NOT_FOUND -> call.respond(HttpStatusCode.NotFound, ApiErrorResponse("not_found", "User not found"))
            PasswordChangeResult.INVALID_CURRENT_PASSWORD -> call.respond(HttpStatusCode.BadRequest, ApiErrorResponse("invalid_request", "Invalid request"))
        }
    }
}
