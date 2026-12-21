# Subscription Platform

A REST API for managing internet and mobile subscriptions,
built with Java, Spring Boot, MySQL and Redis.

The platform allows service providers to manage their subscription
plans and customers to browse, create, change and cancel subscriptions.

## Project Background

Developed as an individual project during the Lexicon Java
Fullstack Developer programme.

The project extends a starter application provided by
[Simon Elbrink](https://github.com/SimonElbrink).

[Original starter repository](https://github.com/SimonElbrink/G62-ProjectTest-Subscription-Platform)

My contributions include:

- Domain modelling for plans and subscriptions.
- JPA repositories and database relationships.
- Transactional services and business rule enforcement.
- REST controllers, DTOs and MapStruct mappings.
- Role-based access and resource ownership checks.
- Custom exception handling and request validation.
- Extended seed data and local development configuration.
- An isolated application context test using H2.

## Features

### Administration

- Create, update and delete service providers.
- Manage active and inactive subscription plans.
- View and manage customer accounts.
- Prevent deletion of plans with existing subscriptions.
- Prevent deletion of operators with existing plans.

### Customer functionality

- Register and manage a personal account.
- Browse active plans by service type or operator.
- Create subscriptions.
- View active and historical subscriptions.
- Change subscription plans.
- Cancel subscriptions.

### Authentication and Authorization

- JWT-based authentication.
- Role-based authorization using Spring Security.
- Ownership checks for customer accounts and subscriptions.
- BCrypt password hashing.
- Redis-based token blacklisting on logout.

## Business Rules

- A customer may have one active internet subscription
  and one active mobile subscription.
- Only active plans can be subscribed to.
- Plan changes must remain within the same operator
  and service type.
- Cancelled subscriptions retain their cancellation date.
- Customers cannot modify subscriptions belonging to
  other customers.
- Plans with existing subscriptions cannot be deleted.

## Domain Model

```mermaid
erDiagram
    CUSTOMER ||--o{ SUBSCRIPTION : has
    PLAN ||--o{ SUBSCRIPTION : used_by
    OPERATOR ||--o{ PLAN : offers
    CUSTOMER ||--o| CUSTOMER_DETAIL : has
```

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Spring Boot 4 | Application framework |
| Spring Data JPA | Database persistence |
| Spring Security | Authentication and authorization |
| JWT | Stateless authentication |
| MySQL | Relational database |
| Redis | Token blacklisting |
| MapStruct | Entity and DTO mapping |
| Lombok | Boilerplate reduction |
| Swagger / OpenAPI | Interactive API documentation |
| Maven | Build and dependency management |
| Docker Compose | Local infrastructure |
| JUnit and H2 | Application context testing |

## Architecture

The application follows a layered architecture.

```mermaid
flowchart TD
    A[REST Client / Swagger] --> B[Spring Security]
    B --> C[REST Controllers]
    C --> D[Service Layer]
    D --> E[JPA Repositories]
    E --> F[(MySQL)]
    D --> G[DTO Mappers]
    B --> H[(Redis)]
```

Business rules are implemented in the service layer.
Controllers handle HTTP requests, while DTOs separate the
API contract from the persistence model.

## Getting Started

### Prerequisites

- Java 25
- Maven
- Docker and Docker Compose

### 1. Configure environment variables

The application requires two environment variables:

| Variable | Purpose |
|---|---|
| `MYSQL_ROOT_PASSWORD` | Local MySQL password |
| `JWT_SECRET` | JWT signing secret of at least 64 bytes |

Generate a new signing secret for your local environment.
Never commit actual secrets to version control.

#### Windows PowerShell

```powershell
$env:MYSQL_ROOT_PASSWORD = [System.Net.NetworkCredential]::new(
    '',
    (Read-Host "MySQL root password" -AsSecureString)
).Password

$bytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

#### Linux / macOS (Bash, with OpenSSL installed)

```bash
read -rsp "MySQL root password: " MYSQL_ROOT_PASSWORD
echo
export MYSQL_ROOT_PASSWORD
export JWT_SECRET="$(openssl rand -hex 64)"
```

If an existing MySQL volume is reused, use its existing
root password.

### 2. Start the infrastructure

From the repository root, run:

```bash
docker compose up -d
```

The development infrastructure uses:

| Service | Local port |
|---|---:|
| MySQL | 3307 |
| Redis | 6379 |

### 3. Start the application

In the same terminal session, run:

```bash
mvn -pl subscription-api spring-boot:run
```

Alternatively, configure the environment variables in
IntelliJ IDEA and run `SubscriptionApiApplication`.

### 4. Explore the API

Swagger UI:

http://localhost:8080/swagger-ui.html

OpenAPI specification:

http://localhost:8080/v3/api-docs

Log in through the authentication endpoint and use the
returned JWT with the Swagger Authorize button.

## Example API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/auth/register` | Register customer |
| POST | `/api/v1/auth/login` | Authenticate |
| POST | `/api/v1/auth/logout` | Log out |
| GET | `/api/v1/operators` | Browse operators |
| GET | `/api/v1/plans/active` | Browse active plans |
| POST | `/api/v1/plans` | Create plan (admin) |
| POST | `/api/v1/subscriptions` | Create subscription |
| GET | `/api/v1/subscriptions/me` | View own subscriptions |
| PATCH | `/api/v1/subscriptions/{id}/plan` | Change plan |
| PATCH | `/api/v1/subscriptions/{id}/cancel` | Cancel subscription |

The complete list of endpoints is available in Swagger UI.

## Development Seed Data

The application includes fictional development accounts:

| Role | Email | Password |
|---|---|---|
| Admin | admin@example.com | password |
| Customer | user@example.com | password |

Sample operators and both active and inactive plans
are also created automatically.

These accounts are intended exclusively for local testing.
Do not expose an installation containing these accounts
to public networks.

## Testing

Run the automated application context test from the
repository root:

```bash
mvn clean test
```

The test uses an isolated H2 in-memory database, a temporary
JWT secret and disabled Redis token blacklisting.

Docker and external credentials are not required to run it.

The test verifies application context initialization.
Comprehensive automated tests for business rules, authorization
and MySQL/Redis integration remain future improvements.

## Scope and Limitations

This is an educational backend project intended for local
development, not a production-ready subscription platform.

- No dedicated frontend or payment integration.
- Limited automated test coverage.
- Application-level subscription rules are not designed
  to guarantee consistency under concurrent requests.
- Hibernate manages the development database schema.
- Production deployment would require further security
  hardening and database migration management.