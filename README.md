# Customer Account & Transactions API

A REST API for managing customer accounts and financial transactions, built with **Java 21** and **Spring Boot 3**.
This is an Assessment.
Future improvements: Calculate account statements based on transactions.

---

## Tech Stack

| Layer | Technology                 |
|-------|----------------------------|
| Language | Java 21                    |
| Framework | Spring Boot 3.3.5          |
| Persistence | Spring Data JPA + PostgreSQL |
| Validation | Jakarta Bean Validation    |
| API Docs | Swagger UI|
| Tests | JUnit 5 + Mockito + MockMvc |
| Container | Docker + Docker Compose    |

---

## Prerequisites

- **Docker & Docker Compose** — for the easiest setup
- **Java 21+** and **Gradle 9.4.1+** — for local development

---

## Running with Docker (recommended)

```bash
docker-compose up --build
```

The API will be available at **http://localhost:8080**

To stop and remove containers:

```bash
docker-compose down -v
```

---

## Running locally

### 1. Start PostgreSQL

```bash
docker-compose up db -d
```

### 2. Run the application

```bash
./gradlew bootRun
```

---

## Running Tests

```bash
./gradlew test
```

---

## API Documentation

After starting the application:

| Resource | URL |
|----------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/api-docs |

---

## Endpoints

### Accounts

#### Create Account
```
POST /accounts
Content-Type: application/json

{
  "document_number": "12345678900"
}
```

**Response `201 Created`:**
```json
{
  "account_id": 1,
  "document_number": "12345678900"
}
```

#### Get Account
```
GET /accounts/{accountId}
```

**Response `200 OK`:**
```json
{
  "account_id": 1,
  "document_number": "12345678900"
}
```

---

### Transactions

#### Create Transaction
```
POST /transactions
Content-Type: application/json

{
  "account_id": 1,
  "operation_type_id": 4,
  "amount": 123.45
}
```

**Response `201 Created`:**
```json
{
  "transaction_id": 1,
  "account_id": 1,
  "operation_type_id": 4,
  "amount": 123.45
}
```

---

## Business Rules

| Operation Type ID | Description | Amount Stored |
|:-----------------:|-------------|:-------------:|
| 1 | PURCHASE | Negative (debt) |
| 2 | INSTALLMENT PURCHASE | Negative (debt) |
| 3 | WITHDRAWAL | Negative (debt) |
| 4 | PAYMENT | Positive (credit) |

- The `amount` in the request must always be a **positive number**
- The API automatically applies the correct sign based on the operation type
- A `document_number` must be **unique** across all accounts

---

## Error Responses

All errors follow a consistent format:

```json
{
  "status": 404,
  "message": "Account not found for id: 99",
  "timestamp": "2024-01-01T10:00:00"
}
```

Validation errors include field-level details:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2024-01-01T10:00:00",
  "errors": [
    { "field": "documentNumber", "message": "document_number is required" }
  ]
}
```

| Status | Meaning |
|--------|---------|
| 400 | Invalid request / validation failure |
| 404 | Resource not found |
| 409 | Conflict (duplicate document number at DB level) |
| 422 | Business rule violation |
| 500 | Unexpected server error |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/gabrielmello/customer_account_api/
│   │   ├── config/          # OpenAPI configuration
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Request/response records
│   │   ├── exception/       # Custom exceptions + global handler
│   │   ├── entity/          # JPA entities
│   │   ├── enums/           # Enums
│   │   ├── repository/      # Spring Data repositories
│   │   └── service/         # Business logic
│   └── resources/
│       └── application.yml  # App configuration
└── test/
    └──── java/com/gabrielmello/customer_account_api/
       ├── controller/      # MockMvc slice tests
       └── service/         # Unit tests with Mockito
```
