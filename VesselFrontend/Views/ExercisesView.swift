import SwiftUI

struct ExercisesView: View {
    let api: VesselAPI

    @State private var userIdText = ""
    @State private var searchQuery = ""
    @State private var muscleGroup = ""
    @State private var exercises: [ExerciseResponse] = []
    @State private var errorMessage: String?
    @State private var isLoading = false

    var body: some View {
        Form {
            Section("User") {
                TextField("User ID", text: $userIdText)
                    .keyboardType(.numberPad)
            }

            Section("Exercises") {
                Button(isLoading ? "Loading..." : "Load All") {
                    Task { await loadAll() }
                }
                .disabled(isLoading || userIdText.isEmpty)

                TextField("Muscle Group (e.g., CHEST)", text: $muscleGroup)
                    .textInputAutocapitalization(.characters)

                Button(isLoading ? "Loading..." : "Filter by Muscle Group") {
                    Task { await loadByMuscleGroup() }
                }
                .disabled(isLoading || userIdText.isEmpty || muscleGroup.isEmpty)

                TextField("Search", text: $searchQuery)

                Button(isLoading ? "Loading..." : "Search") {
                    Task { await searchExercises() }
                }
                .disabled(isLoading || userIdText.isEmpty || searchQuery.isEmpty)
            }

            Section("Results") {
                if exercises.isEmpty {
                    Text("No exercises loaded")
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                } else {
                    ForEach(exercises) { exercise in
                        VStack(alignment: .leading) {
                            Text(exercise.name)
                            Text(exercise.muscleGroup)
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                        }
                    }
                }
            }

            if let errorMessage {
                Section("Error") {
                    Text(errorMessage)
                        .foregroundStyle(.red)
                        .font(.footnote)
                }
            }
        }
        .navigationTitle("Exercises")
    }

    @MainActor
    private func loadAll() async {
        errorMessage = nil
        exercises = []
        isLoading = true
        defer { isLoading = false }

        guard let userId = Int(userIdText) else {
            errorMessage = "User ID must be a number"
            return
        }

        do {
            exercises = try await api.exercisesAll(userId: userId)
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    @MainActor
    private func loadByMuscleGroup() async {
        errorMessage = nil
        exercises = []
        isLoading = true
        defer { isLoading = false }

        guard let userId = Int(userIdText) else {
            errorMessage = "User ID must be a number"
            return
        }

        do {
            exercises = try await api.exercisesByMuscleGroup(userId: userId, muscleGroup: muscleGroup)
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    @MainActor
    private func searchExercises() async {
        errorMessage = nil
        exercises = []
        isLoading = true
        defer { isLoading = false }

        guard let userId = Int(userIdText) else {
            errorMessage = "User ID must be a number"
            return
        }

        do {
            exercises = try await api.exercisesSearch(userId: userId, query: searchQuery)
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
