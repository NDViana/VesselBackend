import Foundation

struct HealthResponse: Decodable {
    let status: String
}

struct UserCreationRequest: Encodable {
    let name: String
    let email: String
    let password: String
}

struct UserResponse: Decodable, Identifiable {
    let id: Int
    let name: String
    let email: String
    let role: String
    let createdAt: Date
}

struct ExerciseResponse: Decodable, Identifiable {
    let id: Int
    let name: String
    let muscleGroup: String
}

struct WorkoutSessionResponse: Decodable, Identifiable {
    let id: Int
    let userId: Int
    let startTime: Date
    let endTime: Date?
    let createdAt: Date
    let updatedAt: Date
}
