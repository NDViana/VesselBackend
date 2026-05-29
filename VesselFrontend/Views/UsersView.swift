1import SwiftUI

struct UsersView: View {
    let api: VesselAPI

    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var lookupEmail = ""
    @State private var createResult: UserResponse?
    @State private var lookupResult: UserResponse?
    @State private var errorMessage: String?
    @State private var isLoading = false

    var body: some View {
        Form {
            Section("Create User") {
                TextField("Name", text: $name)
                TextField("Email", text: $email)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                SecureField("Password", text: $password)

                Button(isLoading ? "Creating..." : "Create User") {
                    Task { await createUser() }
                }
                .disabled(isLoading || name.isEmpty || email.isEmpty || password.isEmpty)

                if let createResult {
                    Text("Created: #\(createResult.id) \(createResult.name) (\(createResult.email))")
                        .font(.footnote)
                }
            }

            Section("Find User by Email") {
                TextField("Email", text: $lookupEmail)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()

                Button(isLoading ? "Searching..." : "Find User") {
                    Task { await findUser() }
                }
                .disabled(isLoading || lookupEmail.isEmpty)

                if let lookupResult {
                    Text("Found: #\(lookupResult.id) \(lookupResult.name) (\(lookupResult.email))")
                        .font(.footnote)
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
        .navigationTitle("Users")
    }

    @MainActor
    private func createUser() async {
        errorMessage = nil
        isLoading = true
        defer { isLoading = false }

        do {
            let request = UserCreationRequest(name: name, email: email, password: password)
            createResult = try await api.createUser(request)
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    @MainActor
    private func findUser() async {
        errorMessage = nil
        isLoading = true
        defer { isLoading = false }

        do {
            lookupResult = try await api.userByEmail(lookupEmail)
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
