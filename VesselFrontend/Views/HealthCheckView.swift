import SwiftUI

struct HealthCheckView: View {
    let api: VesselAPI

    @State private var statusText = "Not checked"
    @State private var errorMessage: String?
    @State private var isLoading = false

    var body: some View {
        Form {
            Section("Health") {
                Text(statusText)
                    .foregroundStyle(errorMessage == nil ? Color.primary : Color.red)

                if let errorMessage {
                    Text(errorMessage)
                        .font(.footnote)
                        .foregroundStyle(.red)
                }

                Button(isLoading ? "Checking..." : "Check Health") {
                    Task { await checkHealth() }
                }
                .disabled(isLoading)
            }
        }
        .navigationTitle("Health")
    }

    @MainActor
    private func checkHealth() async {
        errorMessage = nil
        isLoading = true
        defer { isLoading = false }

        do {
            let response = try await api.health()
            statusText = "Status: \(response.status)"
        } catch {
            statusText = "Request failed"
            errorMessage = error.localizedDescription
        }
    }
}
