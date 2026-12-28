package com.fluxbank.services

import com.fluxbank.db.DatabaseConfig
import java.util.UUID

data class UserRecord(
    val fullName: String,
    val email: String,
    val locale: String,
    val passwordHash: String
)

object UserService {

    fun createUser(
        fullName: String,
        email: String,
        passwordHash: String,
        locale: String = "en"
    ): Boolean {
        val sql = """
            INSERT INTO public.users (full_name, email, locale, password_hash)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (email) WHERE (deleted_at IS NULL) DO NOTHING
            RETURNING id
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, fullName)
                stmt.setString(2, email)
                stmt.setString(3, locale)
                stmt.setString(4, passwordHash)
                stmt.executeQuery().use { rs -> rs.next() }
            }
        }
    }

    fun resolveByEmail(email: String): UserRecord? {
        val sql = """
            SELECT full_name, email, locale, password_hash
            FROM public.users
            WHERE email = ? AND deleted_at IS NULL
            LIMIT 1
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, email)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        UserRecord(
                            fullName = rs.getString("full_name"),
                            email = rs.getString("email"),
                            locale = rs.getString("locale"),
                            passwordHash = rs.getString("password_hash")
                        )
                    } else {
                        null
                    }
                }
            }
        }
    }

    fun updatePasswordHashByEmail(email: String, passwordHash: String): Boolean {
        val sql = """
            UPDATE public.users
            SET password_hash = ?, updated_at = now()
            WHERE email = ? AND deleted_at IS NULL
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, passwordHash)
                stmt.setString(2, email)
                stmt.executeUpdate() == 1
            }
        }
    }
}
