# Finance Dashboard Backend

A backend REST API for a role-based finance dashboard system, built with **Spring Boot 3**, **Spring Security (JWT)**, and an **H2 in-memory database**.

---

## Table of Contents

1. [Tech Stack](#tech-stack)
2. [Project Structure](#project-structure)
3. [How to Run](#how-to-run)
4. [Demo Credentials](#demo-credentials)
5. [API Reference](#api-reference)
6. [Role & Access Matrix](#role--access-matrix)
7. [Design Decisions & Assumptions](#design-decisions--assumptions)
8. [What I Would Add in Production](#what-i-would-add-in-production)

---

## Tech Stack

| Layer         | Technology                          |
|---------------|-------------------------------------|
| Language      | Java 17                             |
| Framework     | Spring Boot 3.2                     |
| Security      | Spring Security + JWT (jjwt)        |
| Database      | H2 (in-memory, no setup required)   |
| ORM           | Spring Data JPA / Hibernate         |
| Validation    | Jakarta Bean Validation             |
| Build Tool    | Maven                               |
| Testing       | JUnit 5 + Mockito                   |

**Why H2?** It requires zero setup — just run the app and it works. For production, swapping to PostgreSQL only requires changing one line in `application.properties`.

---

## Project Structure

```
src/main/java/com/finance/dashboard/
├── config/
│   ├── DataSeeder.java          # Seeds demo users + transactions on startup
│   └── SecurityConfig.java      # Spring Security + JWT filter chain
│
├── controller/
│   ├── AuthController.java      # /api/auth/register, /api/auth/login
│   ├── TransactionController.java
│   ├── UserController.java
│   ├── DashboardController.java
│   └── HealthController.java
│
├── dto/
│   ├── request/                 # Validated input objects
│   └── response/                # Clean output objects (no passwords exposed)
│
├── entity/
│   ├── User.java                # Implements UserDetails for Spring Security
│   └── Transaction.java        # Has soft-delete flag
│
├── enums/
│   ├── Role.java                # VIEWER, ANALYST, ADMIN
│   └── TransactionType.java     # INCOME, EXPENSE
│
├── exception/
│   ├── AppException.java        # Base exception with HTTP status
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java  # Centralized error handling
│
├── repository/
│   ├── UserRepository.java
│   └── TransactionRepository.java   # Custom aggregation queries
│
├── security/
│   ├── JwtUtil.java             # Token generation and validation
│   ├── JwtAuthFilter.java       # Intercepts every request
│   └── CustomUserDetailsService.java
│
├── service/
│   ├── AuthService.java (+ impl)
│   ├── UserService.java (+ impl)
│   ├── TransactionService.java (+ impl)
│   └── DashboardService.java (+ impl)
│
└── util/
    └── Mapper.java              # Entity → DTO conversion
```

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Steps

```bash
# 1. Clone the repository
git clone <your-repo-url>
cd finance-dashboard

# 2. Build the project
mvn clean install -DskipTests

# 3. Run the application
mvn spring-boot:run
```

The server starts at **http://localhost:8090**

The H2 console (database browser) is available at **http://localhost:8090/h2-console**
- JDBC URL: `jdbc:h2:mem:financedb`
- Username: `sa` | Password: *(leave blank)*

### Run Tests

```bash
mvn test
```

---

## Demo Credentials

The app seeds 3 demo users on every startup:

| Username  | Password    | Role    |
|-----------|-------------|---------|
| `admin`   | `admin123`  | ADMIN   |
| `analyst` | `analyst123`| ANALYST |
| `viewer`  | `viewer123` | VIEWER  |

Sample transactions covering multiple months are also pre-loaded so the dashboard summary has real data to show.

---

## API Reference

All protected routes require the header:
```
Authorization: Bearer <your_jwt_token>
```

### Auth Endpoints (Public)

| Method | Endpoint              | Description                    |
|--------|-----------------------|--------------------------------|
| POST   | `/api/auth/register`  | Register a new user (VIEWER)   |
| POST   | `/api/auth/login`     | Login and get JWT token        |
| GET    | `/api/health`         | Health check                   |

**Register body:**
```json
{
  "username": "john",
  "password": "secure123",
  "email": "john@example.com"
}
```

**Login body:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Login response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Login successful!"
}
```

---

### Transaction Endpoints

| Method | Endpoint                | Description                          | Allowed Roles         |
|--------|-------------------------|--------------------------------------|-----------------------|
| POST   | `/api/transactions`     | Create a transaction                 | ADMIN, ANALYST        |
| GET    | `/api/transactions`     | List all (with filters + pagination) | ADMIN, ANALYST, VIEWER|
| GET    | `/api/transactions/{id}`| Get one transaction                  | ADMIN, ANALYST, VIEWER|
| PUT    | `/api/transactions/{id}`| Update a transaction                 | ADMIN                 |
| DELETE | `/api/transactions/{id}`| Soft-delete a transaction            | ADMIN                 |

**Create/Update body:**
```json
{
  "amount": 50000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-03-01",
  "notes": "March salary"
}
```

**Filtering with query params:**
```
GET /api/transactions?type=EXPENSE&category=Food&page=0&size=10
GET /api/transactions?from=2024-01-01&to=2024-03-31
GET /api/transactions?type=INCOME&page=1&size=5
```

**Paginated response:**
```json
{
  "content": [...],
  "page": 0,
  "size": 10,
  "totalElements": 42,
  "totalPages": 5,
  "last": false
}
```

---

### Dashboard Endpoints

| Method | Endpoint                | Description                    | Allowed Roles  |
|--------|-------------------------|--------------------------------|----------------|
| GET    | `/api/dashboard/summary`| Full aggregated summary        | ADMIN, ANALYST |

**Response:**
```json
{
  "totalIncome": 193000.00,
  "totalExpenses": 52900.00,
  "netBalance": 140100.00,
  "incomeByCategory": {
    "Salary": 165000.00,
    "Freelance": 23000.00,
    "Investments": 5000.00
  },
  "expenseByCategory": {
    "Rent": 36000.00,
    "Food": 9700.00,
    "Transport": 2200.00
  },
  "monthlyTrends": {
    "2024-03": { "INCOME": 105000.00, "EXPENSE": 30199.00 },
    "2024-02": { "INCOME": 88000.00,  "EXPENSE": 23200.00 }
  },
  "recentTransactions": [...]
}
```

---

### User Management Endpoints (ADMIN only)

| Method | Endpoint                       | Description               |
|--------|--------------------------------|---------------------------|
| GET    | `/api/users`                   | List all users            |
| GET    | `/api/users/{id}`              | Get user by ID            |
| PATCH  | `/api/users/{id}/role`         | Change user's role        |
| PATCH  | `/api/users/{id}/toggle-status`| Activate / deactivate     |
| DELETE | `/api/users/{id}`              | Delete user               |

**Update role body:**
```json
{
  "role": "ANALYST"
}
```

---

## Role & Access Matrix

| Action                        | VIEWER | ANALYST | ADMIN |
|-------------------------------|--------|---------|-------|
| View transactions             | ✅     | ✅      | ✅    |
| Create transaction            | ❌     | ✅      | ✅    |
| Update transaction            | ❌     | ❌      | ✅    |
| Delete transaction (soft)     | ❌     | ❌      | ✅    |
| View dashboard summary        | ❌     | ✅      | ✅    |
| Manage users (CRUD)           | ❌     | ❌      | ✅    |
| Assign roles                  | ❌     | ❌      | ✅    |

---

## Design Decisions & Assumptions

### 1. Soft Delete for Transactions
Deleted transactions set `deleted = true` instead of being removed from the database. This preserves financial audit history and prevents data loss from accidental deletions.

### 2. New Users Default to VIEWER
Any self-registered user starts as VIEWER (read-only). An admin must explicitly promote them to ANALYST or ADMIN. This is the safest default.

### 3. BigDecimal for Money
All monetary values use `BigDecimal` instead of `double` or `float`. Floating-point types can introduce precision errors with financial arithmetic — e.g., `0.1 + 0.2 != 0.3`. BigDecimal avoids this entirely.

### 4. Service Layer Interface + Implementation Split
Each service has an interface (`AuthService`) and a separate implementation (`AuthServiceImpl`). This makes unit testing easy (you mock the interface) and keeps the codebase flexible.

### 5. DTO Pattern
Entities are never returned directly from controllers. Request DTOs carry validated input; Response DTOs expose only what the client needs (for example, passwords never appear in responses).

### 6. Centralized Error Handling
All exceptions bubble up to `GlobalExceptionHandler` instead of using try/catch in every controller. This keeps controllers clean and ensures consistent error response format across the entire API.

### 7. Aggregation in the Database
Dashboard totals and category breakdowns are computed with JPQL/SQL `SUM + GROUP BY`, not in Java. Computing aggregates in Java would require loading all records into memory — not scalable.

### 8. H2 In-Memory Database
Used for easy local development with zero configuration. The tradeoff is data resets on every restart, which is fine for a demo. Switching to PostgreSQL requires only updating `application.properties`.

---

## What I Would Add in Production

- **PostgreSQL** instead of H2 for persistent, production-grade storage
- **Refresh tokens** alongside access tokens (JWT currently expires in 24h)
- **Rate limiting** on auth endpoints to prevent brute-force attacks
- **Pagination** is already implemented; would add **search by notes/description** too
- **Audit logging** — track who changed what and when
- **Docker + docker-compose** for containerized deployment
- **Environment-based config** — dev/staging/prod profiles with secrets in env vars, not properties files
- **More granular tests** — integration tests hitting a real (test) database

---

*Built as part of a backend engineering assessment. Focus: clean architecture, role-based access control, and maintainable code.*
