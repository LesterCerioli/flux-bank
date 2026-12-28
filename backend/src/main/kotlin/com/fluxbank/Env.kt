package com.fluxbank

import java.io.File

object Env {
    private val fileValues: Map<String, String> by lazy { loadDotEnv() }

    fun get(name: String): String? =
        System.getenv(name)?.takeIf { it.isNotBlank() } ?: fileValues[name]

    fun require(name: String): String =
        get(name) ?: error("Missing required environment variable: $name")

    private fun loadDotEnv(): Map<String, String> {
        val candidates = listOf(File(".env"), File("../.env"))
        val file = candidates.firstOrNull { it.exists() } ?: return emptyMap()
        return file.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
            .associate {
                val idx = it.indexOf('=')
                val key = it.substring(0, idx).trim()
                val value = it.substring(idx + 1).trim().removeSurrounding("\"")
                key to value
            }
    }
}
