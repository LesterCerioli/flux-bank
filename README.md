# Flux Bank

## Business Purpose

Flux Bank is a digital banking product designed to deliver a simple, secure, and modern mobile-first financial experience. Its purpose is to help customers manage everyday money tasks in one place: understand their balance, follow account activity, and perform core actions such as sending, receiving, and paying bills with confidence.

The product experience is organized into two clear journeys:

- **Public experience (unauthenticated):** a welcome/onboarding flow that presents the Flux Bank brand and guides the user to create an account or sign in. Authenticated banking areas are not exposed at this stage.
- **Authenticated experience:** a banking workspace centered on customer needs, with main destinations for Home, Activity, Wallet, Insights, and Profile. Operational actions (for example, transfer, receive, and pay bills) are handled inside the relevant journey rather than as permanent top-level navigation items.

## Solution Architecture

### Design Overview

Flux Bank uses a mobile + API + data architecture with clear separation of responsibilities.

```mermaid
flowchart LR
    A[Android App\nKotlin + Jetpack Compose] -->|HTTPS / REST JSON| B[Flux Bank Backend\nKotlin + Ktor / Netty]
    B -->|JDBC / HikariCP| C[(PostgreSQL\nDocker container)]
    B -->|AWS SDK (DynamoDB)| D[(DynamoDB\nLocalStack)]
    B --> E[Swagger UI / OpenAPI]

    subgraph Backend
        B1[Controllers\nHTTP endpoints]
        B2[Services\nBusiness logic and data access]
        B3[Config / DB\nEnvironment-based configuration]
        B1 --> B2 --> B3
    end
```

### Components

- **Android app (Kotlin, Jetpack Compose):** mobile-first client for the public and authenticated banking experiences.
- **Backend API (Kotlin, Ktor/Netty):** exposes REST endpoints, applies business rules, and orchestrates data access.
- **PostgreSQL (Docker container):** system of record for core banking data (users, agencies, accounts, customers, transactions).
- **DynamoDB on LocalStack:** stores and validates API auth token data used by the authentication flow.
- **Swagger UI / OpenAPI:** interactive API documentation and manual endpoint testing.

### Backend Design

- **Controllers** (`backend/src/main/kotlin/com/fluxbank/controllers/`): handle HTTP requests/responses and call services.
- **Services** (`backend/src/main/kotlin/com/fluxbank/services/`): contain business logic and data access (parameterized native SQL for PostgreSQL; AWS SDK for DynamoDB).
- **Configuration** (`backend/src/main/kotlin/com/fluxbank/Env.kt`, `db/`): reads runtime configuration from environment variables. Credentials and secrets are not hardcoded in source code.

### Data

- PostgreSQL schema migrations: `backend/src/main/resources/db/` (`001`–`004` for relational tables).
- DynamoDB auth token table definition/reference (LocalStack): `backend/src/main/resources/db/005_auth_tokens.sql` (table: `FLUXBANK_auth_tokens`).

## Getting Started

### Prerequisites

- JDK 21
- Docker + Docker Compose
- LocalStack (DynamoDB) available locally
- (Optional) Android Studio / Android SDK to run the Android app

### 1. Configure Environment Variables

Create/update the root `.env` file with your local values (do not commit secrets). Example (placeholders only):

```env
# App
PORT=<app_port>

# PostgreSQL (Docker container)
DB_HOST=<db_host>
DB_PORT=<db_port>
DB_NAME=<db_name>
DB_USER=<db_user>
DB_PASSWORD=<db_password>

# DynamoDB (LocalStack)
DYNAMODB_ENDPOINT=<localstack_endpoint>
DYNAMODB_REGION=<aws_region>
DYNAMODB_TABLE_AUTH_TOKENS=<auth_tokens_table_name>
AWS_ACCESS_KEY_ID=<aws_access_key_id>
AWS_SECRET_ACCESS_KEY=<aws_secret_access_key>

# Auth
JWT_SECRET=<jwt_secret>
CLIENT_SECRET_ENCRYPTION_KEY=<encryption_key>
CLIENT_ID_1=<client_id>
SECRET_1=<client_secret>
```

### 2. Start PostgreSQL (Docker)

From the project root:

```bash
docker compose up -d
```

This starts the PostgreSQL container defined in `docker-compose.yml` using values from `.env`.

### 3. Apply PostgreSQL Migrations

```bash
set -a && source .env && set +a

for f in backend/src/main/resources/db/001_init.sql \
         backend/src/main/resources/db/002_add_password_hash.sql \
         backend/src/main/resources/db/003_agencies_accounts_customers.sql \
         backend/src/main/resources/db/004_accounts.sql; do
  PGPASSWORD="$DB_PASSWORD" psql "host=$DB_HOST port=$DB_PORT dbname=$DB_NAME user=$DB_USER" -v ON_ERROR_STOP=1 -f "$f"
done
```

### 4. Create the DynamoDB Table (LocalStack)

Create the auth token table in LocalStack (see `backend/src/main/resources/db/005_auth_tokens.sql` for the reference definition):

```bash
aws --endpoint-url="$DYNAMODB_ENDPOINT" dynamodb create-table \
  --table-name "$DYNAMODB_TABLE_AUTH_TOKENS" \
  --attribute-definitions \
    AttributeName=jwt_token,AttributeType=S \
    AttributeName=client_id,AttributeType=S \
    AttributeName=expires_at,AttributeType=S \
  --key-schema \
    AttributeName=jwt_token,KeyType=HASH \
  --global-secondary-indexes '[{"IndexName":"client_id-expires_at-index","KeySchema":[{"AttributeName":"client_id","KeyType":"HASH"},{"AttributeName":"expires_at","KeyType":"RANGE"}],"Projection":{"ProjectionType":"ALL"}}]' \
  --billing-mode PAY_PER_REQUEST
```

### 5. Run the Backend

```bash
cd backend
./gradlew run
```

### 6. Open Swagger UI

With the backend running, open:

- `http://localhost:<app_port>/swagger`

(Use the `PORT` value configured in your `.env`.)
