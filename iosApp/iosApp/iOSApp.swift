import SwiftUI
import FirebaseCore
import FirebaseAuth
import FirebaseFirestore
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
                .onReceive(NotificationCenter.default.publisher(
                    for: UIApplication.willEnterForegroundNotification
                )) { _ in
                    Task {
                        guard let uid = Auth.auth().currentUser?.uid else { return }
                        let now = Int64(Date().timeIntervalSince1970 * 1000)
                        try? await Firestore.firestore()
                            .collection("users").document(uid)
                            .setData(["lastPhoneUsedAt": now], merge: true)
                    }
                }
        }
    }
}
