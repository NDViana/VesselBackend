//
//  APIClient.swift
//  VesselFrontend
//
//  Created by Nathaniel Viana on 5/24/26.
//

import Foundation


// Singleton API Client for handling all API interactions
class APIClient{
    private let baseURL: String
    private let session: URLSession
    private let decoder: JSONDecoder
    private let encoder: JSONEncoder

    var authToken : String?  // TODO: Implement secure storage for auth token (e.g., Keychain)

    private struct EmptyResponse: Decodable {}

    init(baseURL: String, session: URLSession = .shared) {
        self.baseURL = baseURL
        self.session = session
        
        // Encoder and Decoder for JSON with snake_case keys and ISO8601 date format
        self.decoder = JSONDecoder()
        decoder.keyDecodingStrategy = .convertFromSnakeCase
        decoder.dateDecodingStrategy = .iso8601
        
        self.encoder = JSONEncoder()
        encoder.keyEncodingStrategy = .convertToSnakeCase
        encoder.dateEncodingStrategy = .iso8601
    }
    
    // Generic request method for no-body operations
    func request<T: Decodable>(
        path: String,
        method: HTTPMethod = .get, // Default to GET, but can be POST, PUT, DELETE, etc.
        queryItems: [URLQueryItem]? = nil  // Optional query parameters
    ) async throws -> T {
        let request = try makeRequest(path: path, method: method, body: nil, queryItems: queryItems)
        return try await perform(request)
    }

    // Generic request method for body operations
    func request<T: Decodable, Body: Encodable>(
        path: String,
        method: HTTPMethod,
        body: Body,
        queryItems: [URLQueryItem]? = nil  // Optional query parameters
    ) async throws -> T {
        let data: Data
        do {
            data = try encoder.encode(body)
        } catch {
            throw APIError.encodingFailed(error)
        }
        let request = try makeRequest(path: path, method: method, body: data, queryItems: queryItems)
        return try await perform(request)
    }

    // Convenience method for operations that do not return a body
    func requestNoContent(
        path: String,
        method: HTTPMethod = .delete,
        queryItems: [URLQueryItem]? = nil
    ) async throws {
        let _: EmptyResponse = try await request(path: path, method: method, queryItems: queryItems)
    }

    // Convenience method for body operations that do not return a body
    func requestNoContent<Body: Encodable>(
        path: String,
        method: HTTPMethod = .delete,
        body: Body,
        queryItems: [URLQueryItem]? = nil
    ) async throws {
        let _: EmptyResponse = try await request(path: path, method: method, body: body, queryItems: queryItems)
    }

    private func makeRequest(
        path: String,
        method: HTTPMethod,
        body: Data?,
        queryItems: [URLQueryItem]?
    ) throws -> URLRequest {
        let url = try makeURL(path: path, queryItems: queryItems)
        var request = URLRequest(url: url)
        request.httpMethod = method.rawValue
        request.setValue("application/json", forHTTPHeaderField: "Accept") // JSON response accepted

        if let body = body {
            request.httpBody = body
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        }

        if let token = authToken {
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }

        return request
    }

    private func makeURL(path: String, queryItems: [URLQueryItem]?) throws -> URL {
        guard let base = URL(string: baseURL) else {
            throw APIError.invalidURL
        }

        let trimmedPath = path.hasPrefix("/") ? String(path.dropFirst()) : path
        var url = base.appendingPathComponent(trimmedPath)

        if let queryItems = queryItems, !queryItems.isEmpty {
            guard var components = URLComponents(url: url, resolvingAgainstBaseURL: false) else {
                throw APIError.invalidURL
            }
            components.queryItems = queryItems
            guard let finalURL = components.url else {
                throw APIError.invalidURL
            }
            url = finalURL
        }

        return url
    }

    private func perform<T: Decodable>(_ request: URLRequest) async throws -> T {
        let data: Data
        let response: URLResponse

        do {
            (data, response) = try await session.data(for: request)
        } catch {
            throw APIError.requestFailed(error)
        }

        guard let httpResponse = response as? HTTPURLResponse else {
            throw APIError.invalidResponse
        }

        guard (200...299).contains(httpResponse.statusCode) else {
            throw APIError.httpError(statusCode: httpResponse.statusCode, data: data)
        }

        if data.isEmpty {
            if T.self == EmptyResponse.self {
                return EmptyResponse() as! T
            }
            throw APIError.decodingFailed(DecodingError.dataCorrupted(.init(codingPath: [], debugDescription: "Empty response body")))
        }

        do {
            return try decoder.decode(T.self, from: data)
        } catch {
            throw APIError.decodingFailed(error)
        }
    }
}
