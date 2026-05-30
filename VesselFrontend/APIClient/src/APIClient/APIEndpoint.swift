//
//  APIEndpoint.swift
//  VesselFrontend
//
//  Created by Nathaniel Viana on 5/24/26.
//  

import Foundation

enum APIEndpoint {
    static let health = "/actuator/health"

    static let users = "/api/users"
    static let userByEmail = "/api/users/by-email"

    static let exercisesAll = "/api/exercises/all"
    static let exercisesByMuscleGroup = "/api/exercises/by-muscle-group"
    static let exercisesByName = "/api/exercises/by-name"
    static let exercisesSearch = "/api/exercises/search"

    static func workoutSessions(userId: Int) -> String {
        "/api/users/\(userId)/workout-sessions"
    }

    static func workoutSessionStart(userId: Int) -> String {
        "\(workoutSessions(userId: userId))/start"
    }

    static func workoutSessionStop(userId: Int) -> String {
        "\(workoutSessions(userId: userId))/stop"
    }
}
