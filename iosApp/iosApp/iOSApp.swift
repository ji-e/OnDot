import SwiftUI
import FirebaseCore
import ComposeApp

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate

    init() {
        KoinInitializerKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView(senderUid: delegate.notificationManager.selectedSenderUid)
        }
    }
}
