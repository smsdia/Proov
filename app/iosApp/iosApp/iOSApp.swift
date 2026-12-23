import GoogleSignIn
import KakaoSDKAuth
import KakaoSDKCommon
import SwiftUI

@main
struct iOSApp: App {
    init() {
        // 키는 Secrets.xcconfig → Info.plist로 들어온다. 없으면 카카오 로그인만 실패한다
        if let appKey = Bundle.main.object(forInfoDictionaryKey: "KAKAO_APP_KEY") as? String, !appKey.isEmpty {
            KakaoSDK.initSDK(appKey: appKey)
        }
        SocialLoginBridge.logConsoleKeys()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                // 카카오톡·Google 로그인을 마치고 앱으로 돌아오는 URL을 각 SDK에 넘긴다
                .onOpenURL { url in
                    if AuthApi.isKakaoTalkLoginUrl(url) {
                        _ = AuthController.handleOpenUrl(url: url)
                    } else {
                        GIDSignIn.sharedInstance.handle(url)
                    }
                }
        }
    }
}
