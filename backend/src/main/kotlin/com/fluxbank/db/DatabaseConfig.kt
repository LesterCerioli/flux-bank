package com.fluxbank.db

import com.fluxbank.Env
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import java.sql.Connection

object DatabaseConfig {
    private val dataSource: HikariDataSource by lazy {
        val host = Env.require("DB_HOST")
        val port = Env.require("DB_PORT")
        val name = Env.require("DB_NAME")
        val config = HikariConfig().apply {
            jdbcUrl = "jdbc:postgresql://$host:$port/$name"
            username = Env.require("DB_USER")
            password = Env.require("DB_PASSWORD")
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 5
            isAutoCommit = true
            validate()
        }
        HikariDataSource(config)
    }

    fun connection(): Connection = dataSource.connection
}
