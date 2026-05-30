//
//  VesselFrontendApp.swift
//  VesselFrontend
//
//  Created by Nathaniel Viana on 5/23/26.
//

import SwiftUI

@main
struct VesselFrontendApp: App {
    private let api = VesselAPI(client: APIClient(baseURL: AppConfig.baseURL))

    var body: some Scene {
        WindowGroup {
            ContentView(api: api)
        }
    }
}
