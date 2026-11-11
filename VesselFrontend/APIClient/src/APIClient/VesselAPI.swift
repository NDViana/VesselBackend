import Foundation

final class VesselAPI {
    private let client: APIClient

    init(client: APIClient) {
        self.client = client
    }

    func health() async throws -> HealthResponse {
        try await client.request(path: APIEndpoint.health)
    }

    func createUser(_ request: UserCreationRequest) async throws -> UserResponse {
        try await client.request(path: APIEndpoint.users, method: .post, body: request)
    }

    func userByEmail(_ email: String) async throws -> UserResponse {
        try await client.request(
            path: APIEndpoint.userByEmail,
            queryItems: [URLQueryItem(name: "email", value: email)]
        )
    }

    func exercisesAll(userId: Int) async throws -> [ExerciseResponse] {
        try await client.request(
            path: APIEndpoint.exercisesAll,
            queryItems: [URLQueryItem(name: "userId", value: String(userId))]
        )
    }

    func exercisesByMuscleGroup(userId: Int, muscleGroup: String) async throws -> [ExerciseResponse] {
        try await client.request(
            path: APIEndpoint.exercisesByMuscleGroup,
            queryItems: [
                URLQueryItem(name: "userId", value: String(userId)),
                URLQueryItem(name: "muscleGroup", value: muscleGroup)
            ]
        )
    }

    func exercisesByName(userId: Int, name: String) async throws -> ExerciseResponse {
        try await client.request(
            path: APIEndpoint.exercisesByName,
            queryItems: [
                URLQueryItem(name: "userId", value: String(userId)),
                URLQueryItem(name: "name", value: name)
            ]
        )
    }

    func exercisesSearch(userId: Int, query: String) async throws -> [ExerciseResponse] {
        try await client.request(
            path: APIEndpoint.exercisesSearch,
            queryItems: [
                URLQueryItem(name: "userId", value: String(userId)),
                URLQueryItem(name: "query", value: query)
            ]
        )
    }

    func startWorkoutSession(userId: Int) async throws -> WorkoutSessionResponse {
        try await client.request(path: APIEndpoint.workoutSessionStart(userId: userId), method: .post)
    }

    func stopWorkoutSession(userId: Int) async throws -> WorkoutSessionResponse {
        try await client.request(path: APIEndpoint.workoutSessionStop(userId: userId), method: .post)
    }

    func workoutSessions(userId: Int) async throws -> [WorkoutSessionResponse] {
        try await client.request(path: APIEndpoint.workoutSessions(userId: userId))
    }
}
