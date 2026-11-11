# Vessel backend guide

This guide explains the backend-only repository before you change the API,
database model, or authentication behavior.

## Repository structure

```text
src/main/java/com/example/vessel/
  controller/                 HTTP routes and DTO mapping
  controller/dto/             request and response wire models
  service/                    validation and business rules
  repository/                 Spring Data database queries
  entity/                     JPA persistence models
  security/                   stateless JWT security
  exception/                  JSON error handling
src/test/                     unit and application tests
docker/                       local PostgreSQL and backend Compose setup
Dockerfile                    container build
pom.xml                       Maven dependencies and build
```

The separate iOS client should consume this API through its documented HTTP
contract. Do not copy client code into this repository.

## Runtime shape

```text
HTTP client
    -> Spring MVC controllers
        -> services
            -> Spring Data repositories
                -> PostgreSQL
```

JPA auditing fills `createdAt` and `updatedAt`. The development schema is
managed with `spring.jpa.hibernate.ddl-auto=update`; production should use a
deliberate migration strategy before release.

## Authentication

```text
POST /api/auth/register       public
POST /api/auth/login          public
all other application routes  Authorization: Bearer <JWT>
```

Registration stores a BCrypt password hash. Login authenticates through
`AuthenticationManager` and returns a JSON response containing a signed JWT:

```json
{
  "token": "eyJ..."
}
```

The client must send that token on every protected request. JWTs are stateless:
the server does not keep a login session. Never commit `JWT_SECRET`, database
passwords, production credentials, or signing keys.

## HTTP API

All application routes are under `/api`; health is exposed by Actuator.

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/actuator/health` | Check application health |
| `POST` | `/api/auth/register` | Create a user |
| `POST` | `/api/auth/login` | Authenticate and return a JWT |
| `GET` | `/api/users/by-email?email=...` | Find a user |
| `GET` | `/api/exercises/all?userId=...` | List visible exercises |
| `POST` | `/api/exercises/create?userId=...` | Create a user exercise |
| `GET` | `/api/exercises/by-muscle-group?userId=...&muscleGroup=...` | Filter exercises |
| `GET` | `/api/exercises/by-name?userId=...&name=...` | Find one exercise |
| `GET` | `/api/exercises/search?userId=...&query=...` | Search exercises |
| `POST` | `/api/users/{userId}/workout-sessions/start` | Start a session |
| `POST` | `/api/users/{userId}/workout-sessions/stop` | End the active session |
| `GET` | `/api/users/{userId}/workout-sessions` | List sessions |
| `GET` | `/api/sessions/session/{sessionId}` | List sets in a session |
| `GET` | `/api/sessions/session/{sessionId}/exercise/{exerciseId}` | Filter session sets |
| `POST` | `/api/sessions/session/{sessionId}/sets/createSet` | Add a set |

Controllers return response DTOs instead of JPA entities. Request validation,
normalization, existence checks, and workflow rules belong in services.

## Docker setup

From the repository root:

```powershell
New-Item -ItemType File docker\db\password.txt
copy docker\.env.example docker\.env
docker compose -f docker\compose.yaml up --build
```

Set a local database password and Base64-encoded random `JWT_SECRET` in the
ignored files. The Compose database volume preserves local state; changing the
password file does not change credentials in an already-initialized volume.

Check the running API:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

## Testing

```powershell
.\mvnw.cmd test
```

For manual authentication testing, register or log in, save `response.token`,
then send `Authorization: Bearer <token>` to a protected route.

## Change workflow

1. Define or update request/response DTOs.
2. Add repository queries only for data access.
3. Put validation and business rules in a service.
4. Add the controller route and map entities to response DTOs.
5. Add focused tests.
6. Update this API guide when the wire contract changes.

Before a public release, agree on the production API URL, HTTPS deployment,
database backups, privacy/support links, and ownership of the separate client
and backend repositories.
