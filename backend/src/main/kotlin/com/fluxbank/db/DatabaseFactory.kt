package com.fluxbank.db

import com.fluxbank.Env
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.config.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.UUID

object DatabaseFactory {
    fun init(config: ApplicationConfig) {
        val host = Env.require("DB_HOST")
        val port = Env.require("DB_PORT")
        val name = Env.require("DB_NAME")
        val user = Env.require("DB_USER")
        val password = Env.require("DB_PASSWORD")

        val hikari = HikariConfig().apply {
            this.jdbcUrl = "jdbc:postgresql://$host:$port/$name"
            this.username = user
            this.password = password
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 5
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        Database.connect(HikariDataSource(hikari))

        transaction {
            SchemaUtils.createMissingTablesAndColumns(Users, Accounts, Transactions)
            seedIfEmpty()
        }
    }

    private fun seedIfEmpty() {
        val existing = Users.selectAll().limit(1).count()
        if (existing > 0) return

        val now = Instant.now()
        val userId = UUID.randomUUID()
        val accountId = UUID.randomUUID()

        Users.insert {
            it[id] = userId
            it[fullName] = "Alex Morgan"
            it[email] = "alex@fluxbank.com"
            it[locale] = "en"
            it[createdAt] = now
            it[updatedAt] = now
        }

        Accounts.insert {
            it[id] = accountId
            it[Accounts.userId] = userId
            it[label] = "Main Account"
            it[currency] = "USD"
            it[availableBalanceCents] = 2_485_090
            it[totalBalanceCents] = 2_485_090
            it[createdAt] = now
            it[updatedAt] = now
        }

        val seed = listOf(
            Triple("Spotify", -1299L, "subscription"),
            Triple("Salary - Acme Inc", 520000L, "income"),
            Triple("Grocery Market", -8450L, "purchase"),
            Triple("From Sarah", 15000L, "transfer_in")
        )
        seed.forEachIndexed { idx, (title, amount, type) ->
            val occurred = now.minusSeconds((idx * 3600L) + 600)
            Transactions.insert {
                it[id] = UUID.randomUUID()
                it[Transactions.userId] = userId
                it[Transactions.accountId] = accountId
                it[Transactions.title] = title
                it[amountCents] = amount
                it[Transactions.type] = type
                it[occurredAt] = occurred
                it[createdAt] = occurred
                it[updatedAt] = occurred
            }
        }
    }
}
