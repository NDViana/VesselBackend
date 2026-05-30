import SwiftUI

struct WorkoutSessionsView: View {
    let api: VesselAPI

    @State private var userIdText = ""
    @State private var sessions: [WorkoutSessionResponse] = []
    @State private var errorMessage: String?
    @State private var isLoading = false

    var body: some View {
        Form {
            Section("User") {
                TextField("User ID", text: $userIdText)
                    .keyboardType(.numberPad)
            }

            Section("Session Actions") {
                Button(isLoading ? "Starting..." : "Start Session") {
                    Task { await startSession() }
                }
                .disabled(isLoading || userIdText.isEmpty)

                Button(isLoading ? "Stopping..." : "Stop Session") {
                    Task { await stopSession() }
                }
                .disabled(isLoading || userIdText.isEmpty)

                Button(isLoading ? "Loading..." : "Load Sessions") {
                    Task { await loadSessions() }
                }
                .disabled(isLoading || userIdText.isEmpty)
            }

            Section("Results") {
                if sessions.isEmpty {
                    Text("No sessions loaded")
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                } else {
                    ForEach(sessions) { session in
                        VStack(alignment: .leading) {
                            Text("Session #\(session.id)")
                            Text("Start: \(session.startTime.formatted(date: .abbreviated, time: .shortened))")
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                            if let endTime = session.endTime {
                                Text("End: \(endTime.formatted(date: .abbreviated, time: .shortened))")
                                    .font(.footnote)
                                    .foregroundStyle(.secondary)
                            }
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
        .navigationTitle("Sessions")
    }

    @MainActor
    private func startSession() async {
        errorMessage = nil
        isLoading = true
        defer { isLoading = false }

        guard let userId = Int(userIdText) else {
            errorMessage = "User ID must be a number"
            return
        }

        do {
            let session = try await api.startWorkoutSession(userId: userId)
            sessions = [session]
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    @MainActor
    private func stopSession() async {
        errorMessage = nil
        isLoading = true
        defer { isLoading = false }

        guard let userId = Int(userIdText) else {
            errorMessage = "User ID must be a number"
            return
        }

        do {
            let session = try await api.stopWorkoutSession(userId: userId)
            sessions = [session]
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    @MainActor
    private func loadSessions() async {
        errorMessage = nil
        isLoading = true
        defer { isLoading = false }

        guard let userId = Int(userIdText) else {
            errorMessage = "User ID must be a number"
            return
        }

        do {
            sessions = try await api.workoutSessions(userId: userId)
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
