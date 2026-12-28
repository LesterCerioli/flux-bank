package com.fluxbank.services

import com.fluxbank.db.DatabaseConfig
import java.util.UUID

data class CustomerRecord(
    val userEmail: String,
    val accountNumber: String,
    val agencyCode: String,
    val status: String
)

object CustomerService {

    fun createCustomer(
        userEmail: String,
        accountNumber: String,
        agencyCode: String,
        status: String = "active"
    ): Boolean {
        val userId = resolveUserIdByEmail(userEmail) ?: return false
        val accountId = resolveAccountIdByAccountNumber(accountNumber) ?: return false
        val agencyId = resolveAgencyIdByCode(agencyCode) ?: return false

        val sql = """
            INSERT INTO public.customers (user_id, account_id, agency_id, status)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (user_id) WHERE (deleted_at IS NULL) DO NOTHING
            RETURNING id
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setObject(1, userId)
                stmt.setObject(2, accountId)
                stmt.setObject(3, agencyId)
                stmt.setString(4, status)
                stmt.executeQuery().use { rs -> rs.next() }
            }
        }
    }

    fun resolveByUserEmail(userEmail: String): CustomerRecord? {
        val sql = """
            SELECT u.email AS user_email, a.account_number, ag.code AS agency_code, c.status
            FROM public.customers c
            INNER JOIN public.users u ON u.id = c.user_id
            INNER JOIN public.accounts a ON a.id = c.account_id
            INNER JOIN public.agencies ag ON ag.id = c.agency_id
            WHERE u.email = ? AND c.deleted_at IS NULL
            LIMIT 1
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, userEmail)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) mapRow(rs) else null
                }
            }
        }
    }

    fun resolveByAccountNumber(accountNumber: String): CustomerRecord? {
        val sql = """
            SELECT u.email AS user_email, a.account_number, ag.code AS agency_code, c.status
            FROM public.customers c
            INNER JOIN public.users u ON u.id = c.user_id
            INNER JOIN public.accounts a ON a.id = c.account_id
            INNER JOIN public.agencies ag ON ag.id = c.agency_id
            WHERE a.account_number = ? AND c.deleted_at IS NULL
            LIMIT 1
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, accountNumber)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) mapRow(rs) else null
                }
            }
        }
    }

    fun updateStatusByUserEmail(userEmail: String, status: String): Boolean {
        val userId = resolveUserIdByEmail(userEmail) ?: return false
        val sql = """
            UPDATE public.customers
            SET status = ?, updated_at = now()
            WHERE user_id = ? AND deleted_at IS NULL
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, status)
                stmt.setObject(2, userId)
                stmt.executeUpdate() == 1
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

    private fun resolveAccountIdByAccountNumber(accountNumber: String): UUID? {
        val sql = """
            SELECT id FROM public.accounts
            WHERE account_number = ? AND deleted_at IS NULL
            LIMIT 1
        """.trimIndent()
        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, accountNumber)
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

    private fun mapRow(rs: java.sql.ResultSet): CustomerRecord = CustomerRecord(
        userEmail = rs.getString("user_email"),
        accountNumber = rs.getString("account_number"),
        agencyCode = rs.getString("agency_code"),
        status = rs.getString("status")
    )
}
