//
//  ContentView.swift
//  VesselFrontend
//
//  Created by Nathaniel Viana on 5/23/26.
//

import SwiftUI

struct ContentView: View {
    let api: VesselAPI

    var body: some View {
        TabView {
            NavigationStack {
                HealthCheckView(api: api)
            }
            .tabItem {
                Label("Health", systemImage: "heart.text.square")
            }

            NavigationStack {
                UsersView(api: api)
            }
            .tabItem {
                Label("Users", systemImage: "person.crop.circle")
            }

            NavigationStack {
                ExercisesView(api: api)
            }
            .tabItem {
                Label("Exercises", systemImage: "figure.strengthtraining.traditional")
            }

            NavigationStack {
                WorkoutSessionsView(api: api)
            }
            .tabItem {
                Label("Sessions", systemImage: "stopwatch")
            }
        }
    }
}

#Preview {
    ContentView(api: VesselAPI(client: APIClient(baseURL: "http://localhost:8080")))
}
