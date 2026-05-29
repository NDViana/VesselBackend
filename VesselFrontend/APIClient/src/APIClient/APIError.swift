//
//  APIError.swift
//  VesselFrontend
//
//  Created by Nathaniel Viana on 5/24/26.
//

import Foundation

// API Specific errors
enum APIError: Error {
    case invalidURL
    case requestFailed(Error)
    case invalidResponse
    case decodingFailed(Error)
    case encodingFailed(Error)
    case httpError(statusCode: Int, data: Data?)
}
