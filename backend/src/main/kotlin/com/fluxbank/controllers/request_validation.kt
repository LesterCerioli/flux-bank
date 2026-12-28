package com.fluxbank.controllers

object RequestValidation {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val accountNumberRegex = Regex("^\\d{6}-\\d$")
    private val codeRegex = Regex("^[A-Za-z0-9_-]{2,20}$")
    private val currencyRegex = Regex("^[A-Z]{3}$")
    private val allowedStatuses = setOf("active", "blocked", "pending", "closed")

    fun normalizeEmail(value: String): String = value.trim().lowercase()
    fun normalizeCode(value: String): String = value.trim()

    fun isValidEmail(value: String): Boolean = emailRegex.matches(value.trim())
    fun isValidAccountNumber(value: String): Boolean = accountNumberRegex.matches(value.trim())
    fun isValidAgencyCode(value: String): Boolean = codeRegex.matches(value.trim())
    fun isValidCurrency(value: String): Boolean = currencyRegex.matches(value.trim().uppercase())
    fun isValidStatus(value: String): Boolean = allowedStatuses.contains(value.trim().lowercase())
    fun isValidPassword(value: String): Boolean = value.length >= 8
    fun isValidName(value: String): Boolean = value.trim().length in 2..120
    fun isValidLabel(value: String): Boolean = value.trim().length in 2..80
}
