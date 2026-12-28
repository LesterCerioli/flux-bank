package com.fluxbank.services

import com.fluxbank.db.DatabaseConfig
import java.util.UUID

data class AgencyRecord(
    val id: UUID,
    val code: String,
    val name: String,
    val country: String,
    val city: String?,
    val status: String
)

object AgencyService {

    fun createAgency(
        code: String,
        name: String,
        country: String = "US",
        city: String? = null,
        status: String = "active"
    ): UUID? {
        val sql = """
            INSERT INTO public.agencies (code, name, country, city, status)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (code) WHERE (deleted_at IS NULL) DO NOTHING
            RETURNING id
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, code)
                stmt.setString(2, name)
                stmt.setString(3, country)
                stmt.setString(4, city)
                stmt.setString(5, status)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) rs.getObject("id", UUID::class.java) else null
                }
            }
        }
    }

    fun resolveByCode(code: String): AgencyRecord? {
        val sql = """
            SELECT id, code, name, country, city, status
            FROM public.agencies
            WHERE code = ? AND deleted_at IS NULL
            LIMIT 1
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, code)
                stmt.executeQuery().use { rs ->
                    if (rs.next()) mapRow(rs) else null
                }
            }
        }
    }

    fun resolveIdByCode(code: String): UUID? {
        val sql = """
            SELECT id
            FROM public.agencies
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

    fun listActive(limit: Int = 100): List<AgencyRecord> {
        val sql = """
            SELECT id, code, name, country, city, status
            FROM public.agencies
            WHERE deleted_at IS NULL AND status = 'active'
            ORDER BY code ASC
            LIMIT ?
        """.trimIndent()

        return DatabaseConfig.connection().use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                stmt.setInt(1, limit)
                stmt.executeQuery().use { rs ->
                    val out = mutableListOf<AgencyRecord>()
                    while (rs.next()) out.add(mapRow(rs))
                    out
                }
            }
        }
    }

    private fun mapRow(rs: java.sql.ResultSet): AgencyRecord = AgencyRecord(
        id = rs.getObject("id", UUID::class.java),
        code = rs.getString("code"),
        name = rs.getString("name"),
        country = rs.getString("country"),
        city = rs.getString("city"),
        status = rs.getString("status")
    )
}
