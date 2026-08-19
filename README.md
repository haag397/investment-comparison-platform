# Investment Hindsight

Backend foundation for comparing historical investment outcomes from the
perspective of a Toman-based investor.

This stage contains only the Spring Boot foundation, PostgreSQL/Flyway
infrastructure, OpenAPI documentation, and a health endpoint. Market-data
providers, investment calculations, and the comparison endpoint are not
implemented yet.

## Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL 16, installed locally or started through Docker Compose
- Docker with Docker Compose v2 only if the containerized database is used

## Environment configuration

The application automatically loads `.env` from the project root. No IntelliJ
plugin is required.

Create it from the committed template when setting up a new clone:

```bash
cp .env.example .env
```

Configure the connection for your PostgreSQL instance:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/investment_hindsight
DB_USERNAME=investment_hindsight
DB_PASSWORD=investment_hindsight
```

`.env` is ignored by Git and must not be committed. `.env.example` contains
development defaults only and is safe to commit.

## Option 1: Use local PostgreSQL without Docker

Create a local role and database matching `.env`. Run the following as a
PostgreSQL administrator and choose a local development password:

```sql
CREATE USER investment_hindsight WITH PASSWORD 'investment_hindsight';
CREATE DATABASE investment_hindsight OWNER investment_hindsight;
```

If the role or database already exists, use its actual username and password in
`.env` instead. PostgreSQL must be running before the application starts.

### Run from IntelliJ IDEA

1. Open the project as a Maven project.
2. Set the Project SDK to Java 21.
3. Ensure the run configuration working directory is the project root.
4. Run `com.investmenthindsight.InvestmentHindsightApplication`.

Spring Boot reads `.env` automatically from the working directory, so the
EnvFile IntelliJ plugin is not needed.

## Option 2: Start PostgreSQL with Docker

```bash
docker compose up -d postgres
docker compose ps
```

The local defaults are:

```text
Database: investment_hindsight
Username: investment_hindsight
Password: investment_hindsight
Port:     5432
```

They are development-only defaults and can be overridden with
`POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, and `POSTGRES_PORT`.

## Run the application

```bash
mvn spring-boot:run
```

Application database settings can be overridden independently:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
```

The default JDBC URL is
`jdbc:postgresql://localhost:5432/investment_hindsight`.

## Verify the application

Health endpoint:

```bash
curl http://localhost:8080/api/v1/health
```

Expected response:

```json
{"status":"UP"}
```

OpenAPI and Swagger UI:

```text
http://localhost:8080/v3/api-docs
http://localhost:8080/swagger-ui.html
```

## Build

```bash
mvn clean package
```

Automated tests are intentionally not included in the current MVP phase.

## Package structure

```text
com.investmenthindsight
├── api             REST controllers and API DTOs
├── application     use-case orchestration
├── domain          provider-independent business rules and models
└── infrastructure  configuration, persistence, and external adapters
```

Only the API health slice and OpenAPI configuration have concrete classes at
this stage. Empty logical boundaries are represented by `package-info.java`
until MVP behavior is implemented.

## Stop Docker infrastructure

```bash
docker compose down
```

To remove the local PostgreSQL volume as well:

```bash
docker compose down -v
```

The latter command permanently deletes the local development database.
