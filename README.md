# Vessel Backend

Spring Boot API for the Vessel workout-tracking application. The iOS client is
maintained separately so the backend and client can be developed, tested, and
published independently.

## Structure

- `src/`: Spring Boot application source and tests
- `pom.xml`: Maven build configuration
- `Dockerfile`: production-style container build
- `docker/`: Docker Compose for local services
- `CODEBASE_GUIDE.md`: Refamiliarization guide

## Quick start

### Local development

```bash
./mvnw spring-boot:run
```

### Backend + Postgres (Docker)

```bash
New-Item -ItemType File docker\db\password.txt
# Edit docker/db/password.txt with a local-only password.
copy docker\.env.example docker\.env
# Replace JWT_SECRET in docker/.env with a generated Base64 secret.
cd docker
docker compose up --build
```

`docker/db/password.txt` and `docker/.env` are ignored and must never be
committed. Generate a JWT secret locally with PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
$JWT_SECRET
```

Copy the printed value into `docker/.env`. Production credentials should be
configured through the hosting provider's secret manager.

## Refamiliarization

See [CODEBASE_GUIDE.md](./CODEBASE_GUIDE.md) for the architecture, domain model,
API routes, local setup, JWT flow, and current gotchas.
