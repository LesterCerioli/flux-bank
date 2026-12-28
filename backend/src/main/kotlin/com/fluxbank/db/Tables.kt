package com.fluxbank.db

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object Users : Table("users") {
    val id = uuid("id").autoGenerate()
    val fullName = varchar("full_name", 120)
    val email = varchar("email", 160).uniqueIndex()
    val locale = varchar("locale", 8).default("en")
    val passwordHash = varchar("password_hash", 255).default("")
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
    val deletedAt = timestamp("deleted_at").nullable()
    override val primaryKey = PrimaryKey(id)
}

object Accounts : Table("accounts") {
    val id = uuid("id").autoGenerate()
    val userId = reference("user_id", Users.id)
    val label = varchar("label", 80)
    val currency = varchar("currency", 3).default("USD")
    val availableBalanceCents = long("available_balance_cents")
    val totalBalanceCents = long("total_balance_cents")
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
    val deletedAt = timestamp("deleted_at").nullable()
    override val primaryKey = PrimaryKey(id)
}

object Transactions : Table("transactions") {
    val id = uuid("id").autoGenerate()
    val userId = reference("user_id", Users.id)
    val accountId = reference("account_id", Accounts.id)
    val title = varchar("title", 160)
    val amountCents = long("amount_cents")
    val type = varchar("type", 40)
    val occurredAt = timestamp("occurred_at")
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
    val deletedAt = timestamp("deleted_at").nullable()
    override val primaryKey = PrimaryKey(id)
}
