package com.fluxbank.services

import com.fluxbank.db.DatabaseConfig

data class CustomerAuthRecord(
    val userEmail: String,
    val fullName: String,
    val accountNumber: String,
    val agencyCode: String
)

object CustomerAuthService {

    fun authenticate(agencyCode: String, accountNumber: String, password: String): CustomerAuthRecord? {
        if (agencyCode.isBlank() || accountNumber.isBlank() || password.isBlank()) return null

        val sql = """
            SELECT u.email AS user_email, u.full_name, u.password_hash,
                   a.account_number, ag.code AS agency_code
            FROM public.accounts a
            INNER JOIN public.users u ON u.id = a.user_id
            INNER JOIN public.agencies ag ON ag.id = a.agency_id
            WHERE ag.code = ?
              AND a.account_number = ?
              AND a.deleted_at IS NULL
              AND u.deleted_at IS NULL
              AND ag.deleted_at IS NULL
            LIMIT 1
        """.trimIndent()

        val row = DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, agencyCode)
                stmt.setString(2, accountNumber)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        AuthRow(
                            userEmail = rs.getString("user_email"),
                            fullName = rs.getString("full_name"),
                            passwordHash = rs.getString("password_hash") ?: "",
                            accountNumber = rs.getString("account_number"),
                            agencyCode = rs.getString("agency_code")
                        )
                    } else {
                        null
                    }
                }
            }
        } ?: return null

        if (!PasswordHasher.verify(password, row.passwordHash)) return null

        return CustomerAuthRecord(
            userEmail = row.userEmail,
            fullName = row.fullName,
            accountNumber = row.accountNumber,
            agencyCode = row.agencyCode
        )
    }

    private data class AuthRow(
        val userEmail: String,
        val fullName: String,
        val passwordHash: String,
        val accountNumber: String,
        val agencyCode: String
    )
}
