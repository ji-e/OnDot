import UIKit
import SwiftUI
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    var senderUid: String?

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(senderUid: senderUid)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
        // Compose 내부 navigation은 initialSenderUid로 처리하므로 
        // 여기서는 특별한 업데이트 로직이 필요하지 않을 수 있습니다.
    }
}

struct ContentView: View {
    var senderUid: String? = nil

    var body: some View {
        ComposeView(senderUid: senderUid)
            .ignoresSafeArea()
            .id(senderUid) // senderUid가 바뀔 때 뷰를 다시 그리도록 강제 (필요시)
    }
}
