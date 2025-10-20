# Expense Tracker API

This project evolves the original console-based budgeting tool into a secure REST API that powers a mobile-first experience. It exposes authenticated endpoints for managing expenses, retrieving analytics, and handling user accounts while persisting data in MongoDB Atlas via the native Java driver. The service now runs on Spring Boot 3.3.2.

The console application code still lives under `src/com/...` for reference, but the new API is implemented as a Spring Boot service in `src/main/java`.

## Features

- JWT-protected REST endpoints for creating, updating, listing, and deleting expenses.
- Aggregated reports: totals by category and by month for the authenticated user.
- User registration and login with salted BCrypt password hashing.
- MongoDB Atlas persistence using the official synchronous driver and typed repositories.
- Auto-generated Swagger/OpenAPI documentation for quick testing and integration.

## Prerequisites

- Java 17+
- Maven 3.9+ (used via `mvn`)
- MongoDB Atlas cluster (or any reachable MongoDB deployment)

## Configuration

The service reads its configuration from environment variables so secrets never live in source control:

| Variable | Required | Description |
| --- | --- | --- |
| `MONGODB_URI` | ✓ | Full MongoDB connection string (e.g., `mongodb+srv://user:pass@cluster.mongodb.net/`) |
| `MONGODB_DATABASE` | ✓ | Database name to use for the API |
| `JWT_SECRET` | ✓ | Shared secret (≥ 32 characters) for signing JWT tokens |
| `JWT_EXPIRATION_SECONDS` | ✗ | Token lifetime in seconds (defaults to 3600) |

You can also edit `src/main/resources/application.properties` to adjust defaults such as Swagger paths.

## Running the API

```bash
cp .env.example .env  # edit with your credentials
export MONGODB_URI='mongodb+srv://...'
export MONGODB_DATABASE='expense_tracker'
export JWT_SECRET='super-long-random-secret-value'
mvn spring-boot:run
```

Once started, the service listens on `http://localhost:8080`.

## API Overview

### Authentication

- `POST /api/auth/signup` – create an account with `email`, `name`, `password`.
- `POST /api/auth/login` – authenticate and receive a JWT bearer token.

### Expenses *(Authorization: Bearer <token>)*

- `GET /api/expenses` – list all expenses for the current user.
- `POST /api/expenses` – create a new expense (`amount`, `category`, `date`, optional `note`).
- `GET /api/expenses/{id}` – fetch a single expense.
- `PUT /api/expenses/{id}` – update an existing expense.
- `DELETE /api/expenses/{id}` – remove an expense.
- `GET /api/expenses/summary/categories` – totals grouped by category.
- `GET /api/expenses/summary/months` – totals grouped by year-month.

Swagger UI (with an authorize button for JWT tokens) is available at `http://localhost:8080/swagger-ui.html`, and raw OpenAPI JSON lives at `/api-docs`.

## Upgrade Tooling

The Maven build includes the OpenRewrite Spring Boot 3.3 migration recipe. After updating dependencies, run:

```bash
mvn rewrite:run
```

to apply any automated code adjustments suggested by the recipe.

## Security Notes

- Passwords are stored as BCrypt hashes; the plaintext never leaves the controller.
- JWTs include the user id, email, and display name and are required for every non-auth endpoint.
- CORS is enabled globally so a mobile/web client can interact with the API; tighten the allowed origins list before going to production.
- MongoDB indexes enforce uniqueness on user emails and speed up expense queries for each user.

## Testing

Add integration tests under `src/test/java` as the API stabilizes. For now, you can validate locally with:

1. `POST /api/auth/signup`
2. `POST /api/auth/login` to get a token
3. Attach `Authorization: Bearer <token>` to subsequent requests.

## Legacy Console App

The prior terminal implementation is still committed in `src/com/expensetracker/...`. Feel free to keep it for historical reference or remove it once the API is fully adopted.
