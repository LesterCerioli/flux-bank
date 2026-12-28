package com.fluxbank.services

import com.fluxbank.db.DatabaseConfig
import java.security.SecureRandom
import java.util.UUID

data class AccountRecord(
    val accountNumber: String,
    val userEmail: String,
    val agencyCode: String?,
    val label: String,
    val currency: String
)

object AccountAgencyService {
    private val random = SecureRandom()

    fun createAccount(
        userEmail: String,
        agencyCode: String,
        label: String,
        currency: String = "USD",
        availableBalanceCents: Long = 0,
        totalBalanceCents: Long = 0
    ): String? {
        val userId = resolveUserIdByEmail(userEmail) ?: return null
        val agencyId = resolveAgencyIdByCode(agencyCode) ?: return null
        val accountNumber = generateUniqueAccountNumber()

        val sql = """
            INSERT INTO public.accounts (
                user_id, agency_id, account_number, label, currency,
                available_balance_cents, total_balance_cents
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            RETURNING account_number
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setObject(1, userId)
                stmt.setObject(2, agencyId)
                stmt.setString(3, accountNumber)
                stmt.setString(4, label)
                stmt.setString(5, currency)
                stmt.setLong(6, availableBalanceCents)
                stmt.setLong(7, totalBalanceCents)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) rs.getString("account_number") else null
                }
            }
        }
    }

    fun assignAgencyAndNumberByAccountNumber(
        accountNumber: String,
        agencyCode: String,
        newAccountNumber: String = accountNumber
    ): Boolean {
        val agencyId = resolveAgencyIdByCode(agencyCode) ?: return false
        val sql = """
            UPDATE public.accounts
            SET agency_id = ?, account_number = ?, updated_at = now()
            WHERE account_number = ? AND deleted_at IS NULL
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setObject(1, agencyId)
                stmt.setString(2, newAccountNumber)
                stmt.setString(3, accountNumber)
                stmt.executeUpdate() == 1
            }
        }
    }

    fun resolveByAccountNumber(accountNumber: String): AccountRecord? {
        val sql = """
            SELECT a.account_number, u.email AS user_email, ag.code AS agency_code,
                   a.label, a.currency
            FROM public.accounts a
            INNER JOIN public.users u ON u.id = a.user_id
            LEFT JOIN public.agencies ag ON ag.id = a.agency_id
            WHERE a.account_number = ? AND a.deleted_at IS NULL
            LIMIT 1
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, accountNumber)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        AccountRecord(
                            accountNumber = rs.getString("account_number"),
                            userEmail = rs.getString("user_email"),
                            agencyCode = rs.getString("agency_code"),
                            label = rs.getString("label"),
                            currency = rs.getString("currency")
                        )
                    } else {
                        null
                    }
                }
            }
        }
    }

    fun listByAgencyCode(agencyCode: String, limit: Int = 100): List<AccountRecord> {
        val sql = """
            SELECT a.account_number, u.email AS user_email, ag.code AS agency_code,
                   a.label, a.currency
            FROM public.accounts a
            INNER JOIN public.users u ON u.id = a.user_id
            INNER JOIN public.agencies ag ON ag.id = a.agency_id
            WHERE ag.code = ? AND a.deleted_at IS NULL AND ag.deleted_at IS NULL
            ORDER BY a.created_at DESC
            LIMIT ?
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, agencyCode)
                stmt.setInt(2, limit)
                stmt.executeQuery().use { rs ->
                    val out = mutableListOf<AccountRecord>()
                    while (rs.next()) {
                        out.add(
                            AccountRecord(
                                accountNumber = rs.getString("account_number"),
                                userEmail = rs.getString("user_email"),
                                agencyCode = rs.getString("agency_code"),
                                label = rs.getString("label"),
                                currency = rs.getString("currency")
                            )
                        )
                    }
                    out
                }
            }
        }
    }

    fun generateUniqueAccountNumber(): String {
        repeat(20) {
            val candidate = generateAccountNumber()
            if (!accountNumberExists(candidate)) return candidate
        }
        throw IllegalStateException("unable to generate unique account_number")
    }

    fun generateAccountNumber(): String {
        val base = (0 until 6).joinToString("") { random.nextInt(10).toString() }
        val dv = calculateDvMod11(base)
        return "$base-$dv"
    }

    fun calculateDvMod11(base: String): Int {
        require(base.length == 6 && base.all { it.isDigit() }) { "base must have 6 digits" }
        val weights = intArrayOf(2, 3, 4, 5, 6, 7)
        var sum = 0
        for (i in base.indices) {
            val digit = base[base.length - 1 - i].digitToInt()
            sum += digit * weights[i]
        }
        val rem = sum % 11
        val dv = 11 - rem
        return if (dv == 10 || dv == 11) 0 else dv
    }

    private fun accountNumberExists(accountNumber: String): Boolean {
        val sql = """
            SELECT 1 FROM public.accounts
            WHERE account_number = ? AND deleted_at IS NULL
            LIMIT 1
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, accountNumber)
                stmt.executeQuery().use { rs -> rs.next() }
            }
        }
    }

    private fun resolveUserIdByEmail(email: String): UUID? {
        val sql = """
            SELECT id FROM public.users
            WHERE email = ? AND deleted_at IS NULL
            LIMIT 1
        """.trimIndent()
        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, email)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) rs.getObject("id", UUID::class.java) else null
                }
            }
        }
    }

    private fun resolveAgencyIdByCode(code: String): UUID? {
        val sql = """
            SELECT id FROM public.agencies
            WHERE code = ? AND deleted_at IS NULL
            LIMIT 1
        """.trimIndent()
        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, code)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) rs.getObject("id", UUID::class.java) else null
                }
            }
        }
    }
}
