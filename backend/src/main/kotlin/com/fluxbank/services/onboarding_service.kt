package com.fluxbank.services

import com.fluxbank.db.DatabaseConfig
import java.sql.Connection

data class OnboardingResult(
    val userEmail: String,
    val accountNumber: String,
    val agencyCode: String,
    val status: String
)

class OnboardingException(val code: String, override val message: String) : RuntimeException(message)

object OnboardingService {

    fun registerCustomer(
        fullName: String,
        email: String,
        password: String,
        locale: String,
        agencyCode: String,
        label: String,
        currency: String
    ): OnboardingResult {
        val passwordHash = PasswordHasher.hash(password)

        DatabaseConfig.connection().use { conn ->
            conn.autoCommit = false
            try {
                val existingUserId = resolveUserId(conn, email)
                val userId = if (existingUserId != null) {
                    ensurePasswordHash(conn, email, existingUserId, passwordHash)
                    existingUserId
                } else {
                    insertUser(conn, fullName, email, locale, passwordHash)
                }

                val agencyId = resolveAgencyId(conn, agencyCode)
                    ?: throw OnboardingException("agency_not_found", "Agency not found")

                val existingCustomer = findCustomerByUserId(conn, userId)
                if (existingCustomer != null) {
                    conn.commit()
                    return existingCustomer
                }

                val accountNumber = insertAccount(conn, userId, agencyId, label, currency)
                insertCustomer(conn, userId, resolveAccountId(conn, accountNumber)!!, agencyId)

                conn.commit()
                return OnboardingResult(
                    userEmail = email,
                    accountNumber = accountNumber,
                    agencyCode = agencyCode,
                    status = "active"
                )
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = true
            }
        }
    }

    private fun resolveUserId(conn: Connection, email: String): java.util.UUID? {
        val sql = "SELECT id FROM public.users WHERE email = ? AND deleted_at IS NULL LIMIT 1"
        conn.prepareStatement(sql).use { stmt ->
            stmt.setString(1, email)
            stmt.executeQuery().use { rs -> return if (rs.next()) rs.getObject("id", java.util.UUID::class.java) else null }
        }
    }

    private fun ensurePasswordHash(conn: Connection, email: String, userId: java.util.UUID, passwordHash: String) {
        val sql = "SELECT password_hash FROM public.users WHERE id = ? AND deleted_at IS NULL LIMIT 1"
        val current = conn.prepareStatement(sql).use { stmt ->
            stmt.setObject(1, userId)
            stmt.executeQuery().use { rs -> if (rs.next()) (rs.getString("password_hash") ?: "") else "" }
        }
        if (current.isBlank()) {
            conn.prepareStatement("UPDATE public.users SET password_hash = ?, updated_at = now() WHERE id = ?").use { stmt ->
                stmt.setString(1, passwordHash)
                stmt.setObject(2, userId)
                stmt.executeUpdate()
            }
        } else if (!PasswordHasher.verify("___noop___", current)) {
            // existing hash present: keep it (do not overwrite)
        }
        // If user exists with a different password we do not overwrite; onboarding is idempotent by email.
    }

    private fun insertUser(conn: Connection, fullName: String, email: String, locale: String, passwordHash: String): java.util.UUID {
        val sql = """
            INSERT INTO public.users (full_name, email, locale, password_hash)
            VALUES (?, ?, ?, ?)
            RETURNING id
        """.trimIndent()
        conn.prepareStatement(sql).use { stmt ->
            stmt.setString(1, fullName)
            stmt.setString(2, email)
            stmt.setString(3, locale)
            stmt.setString(4, passwordHash)
            stmt.executeQuery().use { rs ->
                rs.next()
                return rs.getObject("id", java.util.UUID::class.java)
            }
        }
    }

    private fun resolveAgencyId(conn: Connection, code: String): java.util.UUID? {
        val sql = "SELECT id FROM public.agencies WHERE code = ? AND deleted_at IS NULL LIMIT 1"
        conn.prepareStatement(sql).use { stmt ->
            stmt.setString(1, code)
            stmt.executeQuery().use { rs -> return if (rs.next()) rs.getObject("id", java.util.UUID::class.java) else null }
        }
    }

    private fun insertAccount(conn: Connection, userId: java.util.UUID, agencyId: java.util.UUID, label: String, currency: String): String {
        val accountNumber = AccountAgencyService.generateUniqueAccountNumber()
        val sql = """
            INSERT INTO public.accounts (user_id, agency_id, account_number, label, currency, available_balance_cents, total_balance_cents)
            VALUES (?, ?, ?, ?, ?, 0, 0)
            RETURNING account_number
        """.trimIndent()
        conn.prepareStatement(sql).use { stmt ->
            stmt.setObject(1, userId)
            stmt.setObject(2, agencyId)
            stmt.setString(3, accountNumber)
            stmt.setString(4, label)
            stmt.setString(5, currency)
            stmt.executeQuery().use { rs ->
                rs.next()
                return rs.getString("account_number")
            }
        }
    }

    private fun resolveAccountId(conn: Connection, accountNumber: String): java.util.UUID? {
        val sql = "SELECT id FROM public.accounts WHERE account_number = ? AND deleted_at IS NULL LIMIT 1"
        conn.prepareStatement(sql).use { stmt ->
            stmt.setString(1, accountNumber)
            stmt.executeQuery().use { rs -> return if (rs.next()) rs.getObject("id", java.util.UUID::class.java) else null }
        }
    }

    private fun insertCustomer(conn: Connection, userId: java.util.UUID, accountId: java.util.UUID, agencyId: java.util.UUID) {
        val sql = """
            INSERT INTO public.customers (user_id, account_id, agency_id, status)
            VALUES (?, ?, ?, 'active')
            ON CONFLICT (user_id) WHERE (deleted_at IS NULL) DO NOTHING
        """.trimIndent()
        conn.prepareStatement(sql).use { stmt ->
            stmt.setObject(1, userId)
            stmt.setObject(2, accountId)
            stmt.setObject(3, agencyId)
            stmt.executeUpdate()
        }
    }

    private fun findCustomerByUserId(conn: Connection, userId: java.util.UUID): OnboardingResult? {
        val sql = """
            SELECT u.email AS user_email, a.account_number, ag.code AS agency_code, c.status
            FROM public.customers c
            INNER JOIN public.users u ON u.id = c.user_id
            INNER JOIN public.accounts a ON a.id = c.account_id
            INNER JOIN public.agencies ag ON ag.id = c.agency_id
            WHERE c.user_id = ? AND c.deleted_at IS NULL
            LIMIT 1
        """.trimIndent()
        conn.prepareStatement(sql).use { stmt ->
            stmt.setObject(1, userId)
            stmt.executeQuery().use { rs ->
                if (!rs.next()) return null
                return OnboardingResult(
                    userEmail = rs.getString("user_email"),
                    accountNumber = rs.getString("account_number"),
                    agencyCode = rs.getString("agency_code"),
                    status = rs.getString("status")
                )
            }
        }
    }
}
