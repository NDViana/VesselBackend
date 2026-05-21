# Vessel Monorepo

This repository contains the backend (Spring Boot) and the iOS app in a single workspace.

## Structure

- `backend/`: Spring Boot API (Maven)
- `ios/`: iOS app (Xcode)
- `docker/`: Docker Compose for local services
- `shared/`: Shared artifacts (API spec, schemas)
- `docs/`: Project documentation

## Quick start

### Backend (local)

```bash
cd backend
./mvnw spring-boot:run
```

### Backend + Postgres (Docker)

```bash
cd docker
docker compose up --build
```

### iOS

Open `ios/Vessel.xcworkspace` in Xcode.
