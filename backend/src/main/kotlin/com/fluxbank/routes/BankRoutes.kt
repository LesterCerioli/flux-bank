package com.fluxbank.routes

import com.fluxbank.db.Accounts
import com.fluxbank.db.Transactions
import com.fluxbank.db.Users
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

@Serializable
data class WelcomeResponse(
    val brand: String = "Flux Bank",
    val headline: String = "Banking that moves with you.",
    val subheadline: String = "Manage your money, send, spend and grow — all in one powerful app.",
    val rating: Double = 4.9,
    val ratingLabel: String = "Trusted by thousands of customers",
    val currency: String = "USD",
    val localeOptions: List<String> = listOf("English")
)

@Serializable
data class AccountSnapshot(
    val accountId: String,
    val currency: String,
    val totalBalanceCents: Long,
    val availableBalanceCents: Long,
    val displayTotal: String,
    val displayAvailable: String
)

@Serializable
data class TransactionItem(
    val id: String,
    val title: String,
    val amountCents: Long,
    val type: String,
    val occurredAt: String
)

@Serializable
data class HomeSnapshotResponse(
    val userId: String,
    val userName: String,
    val account: AccountSnapshot,
    val recentTransactions: List<TransactionItem>
)

fun Route.bankRoutes() {
    route("/api") {
        get("/welcome") {
            call.respond(WelcomeResponse())
        }

        get("/home") {
            val snapshot = transaction {
                val userRow = Users.selectAll().limit(1).first()
                val userId = userRow[Users.id]
                val accountRow = Accounts.selectAll().where { Accounts.userId eq userId }.limit(1).first()
                val accountId = accountRow[Accounts.id]
                val txs = Transactions.selectAll()
                    .where { (Transactions.accountId eq accountId) and (Transactions.userId eq userId) }
                    .orderBy(Transactions.occurredAt to SortOrder.DESC)
                    .limit(5)
                    .map {
                        TransactionItem(
                            id = it[Transactions.id].toString(),
                            title = it[Transactions.title],
                            amountCents = it[Transactions.amountCents],
                            type = it[Transactions.type],
                            occurredAt = it[Transactions.occurredAt].toString()
                        )
                    }

                HomeSnapshotResponse(
                    userId = userId.toString(),
                    userName = userRow[Users.fullName],
                    account = AccountSnapshot(
                        accountId = accountId.toString(),
                        currency = accountRow[Accounts.currency],
                        totalBalanceCents = accountRow[Accounts.totalBalanceCents],
                        availableBalanceCents = accountRow[Accounts.availableBalanceCents],
                        displayTotal = formatUsd(accountRow[Accounts.totalBalanceCents]),
                        displayAvailable = formatUsd(accountRow[Accounts.availableBalanceCents])
                    ),
                    recentTransactions = txs
                )
            }
            call.respond(snapshot)
        }
    }
}

private fun formatUsd(cents: Long): String {
    val abs = kotlin.math.abs(cents)
    val dollars = abs / 100
    val rem = abs % 100
    val whole = "%,d".format(dollars)
    val sign = if (cents < 0) "-" else ""
    return "${sign}$${whole}.${rem.toString().padStart(2, '0')}"
}
