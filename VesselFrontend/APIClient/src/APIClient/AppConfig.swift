import Foundation

enum AppConfig {
    static let baseURL: String = {
        if let value = Bundle.main.object(forInfoDictionaryKey: "BackendBaseURL") as? String,
           !value.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            return value
        }
        return "http://localhost:8080"
    }()
}
