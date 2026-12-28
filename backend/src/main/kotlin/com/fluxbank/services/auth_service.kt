package com.fluxbank.services

import com.fluxbank.Env
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.dynamodb.DynamoDbClient
import software.amazon.awssdk.services.dynamodb.model.AttributeValue
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest
import software.amazon.awssdk.services.dynamodb.model.QueryRequest
import java.net.URI
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.temporal.ChronoUnit

class AuthTokenService(
    private val dynamoDb: DynamoDbClient = defaultDynamoDbClient(),
    private val tableName: String = Env.get("DYNAMODB_TABLE_AUTH_TOKENS") ?: "FLUXBANK_auth_tokens",
    private val jwtSecret: ByteArray = loadJwtSecret()
) {

    fun generateToken(clientId: String, clientSecret: String): TokenResult {
        validateClientCredentials(clientId, clientSecret)

        val now = Instant.now()
        val expiration = now.plus(2, ChronoUnit.HOURS)
        val token = Jwts.builder()
            .claim("client_id", clientId)
            .expiration(java.util.Date.from(expiration))
            .issuedAt(java.util.Date.from(now))
            .signWith(Keys.hmacShaKeyFor(jwtSecret), Jwts.SIG.HS256)
            .compact()

        val item = mapOf(
            "id" to attrS("$clientId-$now"),
            "client_id" to attrS(clientId),
            "jwt_token" to attrS(token),
            "expires_at" to attrS(expiration.toString()),
            "created_at" to attrS(now.toString()),
            "updated_at" to attrS(now.toString())
        )

        dynamoDb.putItem(
            PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build()
        )

        return TokenResult(token = token, clientId = clientId, clientSecret = clientSecret)
    }

    fun validateToken(tokenString: String): Boolean {
        val result = dynamoDb.getItem(
            GetItemRequest.builder()
                .tableName(tableName)
                .key(mapOf("jwt_token" to attrS(tokenString)))
                .build()
        )

        val expiresAtAttr = result.item()["expires_at"]?.s() ?: return false
        val expiresAt = runCatching { Instant.parse(expiresAtAttr) }.getOrNull() ?: return false
        if (expiresAt.isBefore(Instant.now())) return false

        return runCatching {
            Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(jwtSecret))
                .build()
                .parseSignedClaims(tokenString)
            true
        }.getOrDefault(false)
    }

    fun getValidToken(clientId: String): String? {
        val now = Instant.now().toString()
        val result = dynamoDb.query(
            QueryRequest.builder()
                .tableName(tableName)
                .indexName("client_id-expires_at-index")
                .keyConditionExpression("client_id = :cid AND expires_at > :now")
                .expressionAttributeValues(
                    mapOf(
                        ":cid" to attrS(clientId),
                        ":now" to attrS(now)
                    )
                )
                .scanIndexForward(false)
                .limit(1)
                .build()
        )

        val item = result.items().firstOrNull() ?: return null
        return item["jwt_token"]?.s()
    }

    private fun validateClientCredentials(clientId: String, clientSecret: String) {
        val expectedId = Env.get("CLIENT_ID_1")
        val expectedSecret = Env.get("SECRET_1")
        if (expectedId.isNullOrBlank() || expectedSecret.isNullOrBlank()) {
            error("invalid client_id or secret")
        }
        if (clientId != expectedId || clientSecret != expectedSecret) {
            error("invalid client_id or secret")
        }
    }

    companion object {
        fun defaultDynamoDbClient(): DynamoDbClient {
            val endpoint = Env.get("DYNAMODB_ENDPOINT")
            val region = Env.get("DYNAMODB_REGION") ?: Env.get("AWS_DEFAULT_REGION") ?: "us-east-1"
            val accessKey = Env.require("AWS_ACCESS_KEY_ID")
            val secretKey = Env.require("AWS_SECRET_ACCESS_KEY")
            val builder = DynamoDbClient.builder()
                .region(Region.of(region))
                .credentialsProvider(
                    StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
                )
            if (!endpoint.isNullOrBlank()) {
                builder.endpointOverride(URI.create(endpoint))
            }
            return builder.build()
        }

        private fun loadJwtSecret(): ByteArray {
            val value = Env.require("JWT_SECRET")
            require(value.length >= 32) { "JWT_SECRET should have 32+ characters" }
            return value.toByteArray(StandardCharsets.UTF_8)
        }

        private fun attrS(value: String): AttributeValue = AttributeValue.builder().s(value).build()
    }
}

data class TokenResult(
    val token: String,
    val clientId: String,
    val clientSecret: String
)
