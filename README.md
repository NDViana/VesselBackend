# Vessel (Spring Boot) — Beginner-Friendly Overview

Vessel is a Spring Boot project that is being built into a workout logging application.

At the moment, the project primarily contains the **data layer** (database models) and the **service layer** (business logic). As you add controllers/endpoints later, these layers will become accessible through HTTP APIs.

---

Notes:

- `spring.jpa.hibernate.ddl-auto=update` means Hibernate will try to create/update tables automatically based on your Entities.
- In real projects, avoid committing real passwords to source control. Consider environment variables or a local-only config.

---

## Project structure (high level)

Source code is under `src/main/java/com/example/vessel/`:

- `entity/` — JPA Entities (tables/rows)
- `repository/` — Spring Data JPA Repositories (database queries)
- `service/` — Services (business logic)
- `controller/dto/` — DTOs (objects used for HTTP request/response payloads)

---

## Key concepts (in beginner terms)

### Entities ("what gets saved")
**Entities** are Java classes that represent data stored in the database.

Think of an Entity like a **blueprint for a table row**.

Examples in this project:

- `UserEntity` → a user account
- `WorkoutSessionEntity` → a workout session (start/end time)
- `ExerciseEntity` → an exercise (name, muscle group)
- `ExerciseSetEntity` → a set performed during a session (reps/weight/order)

Entities use annotations like `@Entity`, `@Table`, `@Id`, and relationship annotations like `@ManyToOne`.

This project also enables **JPA Auditing** (`@EnableJpaAuditing` in `VesselApplication`) so fields like `createdAt` / `updatedAt` can be automatically filled in for you.

---

### Repositories ("how we talk to the DB")
**Repositories** are the classes that *actually query the database*.

In Spring Data JPA, you usually create an interface that extends `JpaRepository`, and Spring generates the implementation.

Think of a Repository as your **database helper**.

Examples:

- `UserRepository` — find users (ex: by email)
- `WorkoutSessionRepository` — find sessions for a user, find the current active session
- `ExerciseSetRepository` — get sets for a session, get exercise history

Repositories should be “dumb” (mostly just queries). Complex rules belong in Services.

---

### Services ("the rules of your app")
**Services** contain business logic and rules.

Think of a Service as the place where you answer questions like:

- “Can a user start a session right now?”
- “Only one active session is allowed — do we already have one?”
- “When creating a session, set the `startTime` to the current time.”

Services depend on Repositories to load/save Entities.

Examples:

- `WorkoutSessionService.startSession(userId)` checks if there’s an active session and creates a new one
- `ExerciseSetService.getExerciseSetHistory(exerciseId)` loads historical sets for an exercise

---

### DTOs ("what goes over the network")
**DTO** stands for *Data Transfer Object*.

DTOs are the objects you use for **API requests and responses**. They are not meant to be saved directly to the database.

Think of DTOs as:

- **Request DTOs**: what the client is allowed to send
- **Response DTOs**: what the client is allowed to see

Why DTOs are useful:

1. **Security**: you never want to return sensitive fields (like password hashes)
2. **Stability**: your API can stay the same even if your Entities change later
3. **Avoid JPA serialization issues**: returning Entities directly can cause lazy-loading errors or infinite JSON loops

In this repo you’ll see DTOs under:

- `controller/dto/request/` (example: `UserCreationRequest`)
- `controller/dto/response/` (example: `UserResponse`, `WorkoutSessionResponse`)

Tip: A good DTO typically uses simple types and IDs (e.g., `exerciseId`, `workoutSessionId`) rather than embedding full Entity objects.

---

## How it all works together (the usual flow)

Once controllers are added, a typical request flow looks like this:

1. **Controller** receives an HTTP request (JSON)
2. JSON is parsed into a **Request DTO**
3. Controller calls a **Service**
4. Service uses one or more **Repositories** to load/save **Entities**
5. Controller converts the result into a **Response DTO**
6. Controller returns JSON back to the client

Even if you haven’t written the controllers yet, your Entities/Repositories/Services are already set up to support this pattern.

---

## Next suggested steps

If you’re building the API next, a good order is:

1. Add an `ExerciseController` with `GET /exercises`
2. Add a `UserController` with `POST /users`
3. Add a `WorkoutSessionController` with `POST /users/{userId}/sessions/start`
4. Add an `ExerciseSetController` with `POST /sessions/{sessionId}/sets`

As you add endpoints, keep using DTOs so you don’t return Entities directly.

