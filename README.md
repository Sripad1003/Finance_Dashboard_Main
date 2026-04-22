# Finance Dashboard Backend

A Spring Boot backend for a finance dashboard system with role-based access control, financial record management, and dashboard analytics.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Language |
| Spring Boot 3.2 | Framework |
| Spring Security | Authentication & Authorization |
| Spring Data JPA | ORM / Data Access |
| H2 Database | In-memory database (zero setup) |
| JWT (jjwt) | Stateless token authentication |
| Lombok | Boilerplate reduction |
| JUnit 5 + MockMvc | Testing |
| Springdoc OpenAPI | API documentation (Swagger) |

## Quick Start

```bash
# Clone and run
cd finance-dashboard
mvn spring-boot:run
```

The app starts on **http://localhost:8080**

### Useful URLs
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:financedb`, user: `sa`, no password)

### Seeded Users (all passwords: `admin123`)

| Username | Role | Access |
|---|---|---|
| `admin` | ADMIN | Full access — CRUD records, manage users |
| `analyst` | ANALYST | Read records, view dashboard |
| `viewer` | VIEWER | View dashboard summary only |

## Architecture

```
Controller → Service → Repository → Database
     ↑
JwtAuthFilter (extracts token, sets SecurityContext)
     ↑
SecurityConfig (defines role-based URL access rules)
```

### Package Structure

```
com.smart.finance
├── config/          SecurityConfig, OpenApiConfig, DataSeeder
├── security/        JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
├── model/           JPA entities (User, FinancialRecord) + enums (Role, TransactionType)
├── dto/
│   ├── request/     AuthRequest, RegisterRequest, UserRequest, RecordRequest
│   └── response/    AuthResponse, UserResponse, RecordResponse, DashboardSummary, ApiError
├── repository/      Spring Data JPA repositories with custom JPQL queries
├── service/         Business logic (UserService, FinancialRecordService, DashboardService)
├── controller/      REST endpoints (AuthController, UserController, etc.)
└── exception/       GlobalExceptionHandler, custom exceptions
```

## API Endpoints

### Authentication (Public)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/login` | Login, returns JWT token |
| POST | `/api/auth/register` | Register new user (default role: VIEWER) |

### User Management (ADMIN only)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | List all users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user (role, status, etc.) |
| DELETE | `/api/users/{id}` | Delete user |

### Financial Records (ANALYST + ADMIN: read, ADMIN only: write)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/records` | List records with filters + pagination |
| GET | `/api/records/{id}` | Get record by ID |
| POST | `/api/records` | Create record |
| PUT | `/api/records/{id}` | Update record |
| DELETE | `/api/records/{id}` | Delete record |

**Filter parameters** for `GET /api/records`:
- `type` — INCOME or EXPENSE
- `category` — e.g., Salary, Rent, Food
- `startDate` — ISO date (2024-01-01)
- `endDate` — ISO date (2024-03-31)
- `page`, `size`, `sort` — pagination (default: page=0, size=20, sort=date)

### Dashboard (All authenticated roles)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard/summary` | Full dashboard: totals, category breakdown, trends, recent activity |

## Access Control Matrix

| Action | VIEWER | ANALYST | ADMIN |
|---|---|---|---|
| View dashboard | Yes | Yes | Yes |
| Read records | No | Yes | Yes |
| Create/Update/Delete records | No | No | Yes |
| Manage users | No | No | Yes |

## How Authentication Works

1. `POST /api/auth/login` with username + password
2. Server returns a JWT token containing username + role
3. Client sends `Authorization: Bearer <token>` on every request
4. `JwtAuthenticationFilter` validates the token and sets the security context
5. `SecurityConfig` enforces which roles can access which endpoints

## Sample API Usage

```bash
# Login as admin
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Use the returned token for authenticated requests
TOKEN="<paste token here>"

# Get dashboard summary
curl http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Bearer $TOKEN"

# Create a financial record
curl -X POST http://localhost:8080/api/records \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount":1500,"type":"EXPENSE","category":"Rent","date":"2024-04-01","description":"April rent"}'

# Get records filtered by type and date range
curl "http://localhost:8080/api/records?type=EXPENSE&startDate=2024-01-01&endDate=2024-03-31&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

## Running Tests

```bash
mvn test
```

**40 tests** covering:
- **Unit tests** (21): UserService, FinancialRecordService, DashboardService — business logic tested in isolation with Mockito
- **Integration tests** (19): Auth flow, RBAC enforcement, validation errors — full Spring context with MockMvc

## Design Decisions & Assumptions

1. **H2 in-memory database** — chosen for zero-setup demo. Data resets on restart. In production, swap to PostgreSQL by changing `application.properties`.
2. **BCrypt password hashing** — industry standard, salted, intentionally slow to resist brute-force.
3. **JWT stateless auth** — no server-side sessions. Role is embedded in the token. Trade-off: can't revoke tokens before expiry (acceptable for this scope).
4. **Java-based data seeder** (`DataSeeder.java`) instead of `data.sql` — ensures passwords are properly BCrypt encoded at runtime.
5. **BigDecimal for money** — never use `double`/`float` for financial calculations (precision issues).
6. **Lombok** — reduces boilerplate. `@RequiredArgsConstructor` with `final` fields for constructor injection (Spring best practice).
7. **Database-level aggregations** — dashboard SUM/GROUP BY queries run in the database, not in Java memory.
8. **Enum for roles** — roles are fixed at compile time. If dynamic role creation were needed, a separate Role entity with many-to-many would be better.
9. **Consistent error format** — all errors return `ApiError` (status, message, errors map, timestamp) via `@ControllerAdvice`.

## What I Would Add in Production

- Token refresh / logout (token blacklist)
- Soft delete for records and users
- Rate limiting
- Audit logging
- Pagination metadata in response headers
- CORS configuration
- Environment-based configuration (profiles)
- Database migration tool (Flyway/Liquibase)
