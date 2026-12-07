# Wallet API

A money-transfer backend built to be tested hard. The application is deliberately small; the focus is the test strategy and the automation around it.

## Top risks

| Risk | Example failure | Covered by |
|---|---|---|
| **Money lost or created** | A negative withdrawal increases a balance | Unit tests on amount and balance rules |
| | A balance drifts from its history | SQL check: balance = sum of ledger entries |
| | Parallel requests spend the same money twice | Concurrency tests against the API |
| **Unauthorized access** | A user reads another user's account | API tests: 401, and 404 with no information leak |
| **Duplicate transfers** | A client retry moves money twice | API tests with `Idempotency-Key` |

## Test layers

| Layer | Tools | Scope |
|---|---|---|
| Unit | JUnit 5, Mockito, AssertJ | Business rules, limits, rounding, state transitions |
| API | REST-assured, Postman/Newman, JDBC | Contract, JSON schema, auth, idempotency, ledger consistency |
| Concurrency | JUnit 5, `ExecutorService` | 20 parallel transfers draining one account |
| UI | Selenium 4, Cucumber 7, Page Object Model | Successful transfer, insufficient funds, daily limit, login failure |
| CI | GitHub Actions, PostgreSQL | Unit and API tests on every push and pull request |

Each rule is tested at the cheapest layer that can catch its failure.

## Test design techniques

- **Boundary value analysis:** daily limit at 9,999.99 / 10,000.00 / 10,000.01; amounts at -0.01, 0, 0.01 and 0.001
- **Equivalence partitioning:** valid, non-positive, too-precise and missing amounts
- **Decision tables:** whether a transfer is allowed
- **State transition testing:** the full account status matrix
- **Risk-based prioritization:** money integrity and authorization first

```
ACTIVE <--> FROZEN
   |           |
   +--> CLOSED <+      CLOSED is final; closing requires a zero balance
```

## Features

- Registration and login with JWT; BCrypt password hashing
- Accounts in MAD, EUR, USD, GBP, CHF or CAD
- Deposit, withdraw, freeze, unfreeze and close
- Transfers with currency conversion and a 10,000 MAD daily limit per user
- Idempotent transfer requests
- Append-only double-entry ledger
- Minimal web UI for login, balance and transfers
- Errors as RFC 7807 `ProblemDetail`

## API

All routes except `/auth/**` require `Authorization: Bearer <token>`.

| Method | Path | Body |
|---|---|---|
| POST | `/auth/register` | `{"email","password"}` |
| POST | `/auth/login` | `{"email","password"}` |
| POST | `/accounts` | `{"currency":"MAD"}` |
| GET | `/accounts/{id}` | |
| POST | `/accounts/{id}/deposit` | `{"amount":100.00}` |
| POST | `/accounts/{id}/withdraw` | `{"amount":40.50}` |
| PATCH | `/accounts/{id}/status` | `{"status":"FROZEN"}` |
| POST | `/transfers` | `{"fromAccountId","toAccountId","amount"}` + `Idempotency-Key` |

| Status | Meaning |
|---|---|
| 400 | Invalid input |
| 401 | Missing or invalid token, or wrong credentials |
| 404 | Account not found, or owned by another user |
| 409 | Conflicts with current state |
| 422 | Business rule refused (e.g. insufficient funds) |

## Running it

Requires JDK 21+ and Maven 3.9.

```bash
mvn test              # run the test suite
mvn spring-boot:run   # start on http://localhost:8080 (in-memory H2)
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

PostgreSQL reads `DB_HOST`, `DB_NAME`, `DB_USER` and `DB_PASSWORD`. Set `JWT_SECRET` (32+ bytes) outside local development.

## Stack

Java 21, Spring Boot 3, Spring Security, Spring Data JPA, PostgreSQL / H2, Maven.
