import AuthenticationServices
import GoogleSignIn
import KakaoSDKAuth
import KakaoSDKCommon
import KakaoSDKUser
import Shared
import UIKit

/// Kotlin `IosSocialLoginBridge` 구현. 카카오·Apple·Google SDK를 호출하고 결과를 콜백으로 돌려준다.
/// nonce는 서버가 준 값을 해시하지 않고 그대로 넘긴다.
final class SocialLoginBridge: NSObject, IosSocialLoginBridge {
    static let shared = SocialLoginBridge()

    // ASAuthorizationController는 delegate를 약하게 잡으므로 로그인이 끝날 때까지 여기서 붙잡는다
    private var appleDelegate: AppleLoginDelegate?

    func login(provider: String, nonce: String, callback: any IosSocialLoginCallback) {
        DispatchQueue.main.async {
            switch provider {
            case "KAKAO": self.loginWithKakao(nonce: nonce, callback: callback)
            case "GOOGLE": self.loginWithGoogle(nonce: nonce, callback: callback)
            case "APPLE": self.loginWithApple(nonce: nonce, callback: callback)
            default: callback.onFailure(message: "지원하지 않는 소셜 로그인: \(provider)")
            }
        }
    }

    // 카카오톡 앱 로그인을 먼저 시도하고, 카카오톡이 없거나 실패하면 카카오계정(웹)으로 로그인한다.
    // SDK 2.30부터 isKakaoTalkLoginAvailable()은 deprecated이며 completion의 오류로 판단하도록 안내한다
    // 기본값 .UniversalLink는 카카오톡이 없으면 Safari로 다운로드 페이지를 열고 오류를 주지 않으므로,
    // .UniversalLinkOnly로 열어 카카오톡이 없을 때 NotSupported 오류를 받아 카카오계정 로그인으로 넘어간다
    private func loginWithKakao(nonce: String, callback: any IosSocialLoginCallback) {
        UserApi.shared.loginWithKakaoTalk(launchMethod: .UniversalLinkOnly, nonce: nonce) { token, error in
            if let error, !Self.isKakaoCancel(error) {
                #if DEBUG
                print("[SocialLogin] 카카오톡 로그인 실패, 카카오계정 로그인으로 전환: \(error)")
                #endif
                UserApi.shared.loginWithKakaoAccount(nonce: nonce) { token, error in
                    Self.finishKakao(token: token, error: error, callback: callback)
                }
                return
            }
            Self.finishKakao(token: token, error: error, callback: callback)
        }
    }

    private static func finishKakao(token: OAuthToken?, error: Error?, callback: any IosSocialLoginCallback) {
        if let error {
            if isKakaoCancel(error) {
                callback.onCancel()
            } else {
                callback.onFailure(message: "카카오 로그인 실패: \(error)")
            }
            return
        }
        guard let idToken = token?.idToken else {
            callback.onFailure(message: "카카오 ID 토큰이 없다. 카카오 개발자 콘솔에서 OpenID Connect를 활성화해야 한다")
            return
        }
        callback.onSuccess(idToken: idToken, authorizationCode: nil)
    }

    private static func isKakaoCancel(_ error: Error) -> Bool {
        guard let sdkError = error as? SdkError, sdkError.isClientFailed else { return false }
        return sdkError.getClientError().reason == .Cancelled
    }

    private func loginWithGoogle(nonce: String, callback: any IosSocialLoginCallback) {
        guard let presenter = Self.topViewController() else {
            callback.onFailure(message: "Google 로그인을 띄울 화면이 없다")
            return
        }
        // GIDClientID와 GIDServerClientID는 Info.plist에서 읽는다
        GIDSignIn.sharedInstance.signIn(
            withPresenting: presenter,
            hint: nil,
            additionalScopes: nil,
            nonce: nonce
        ) { result, error in
            if let error = error as NSError? {
                if error.domain == kGIDSignInErrorDomain, error.code == GIDSignInError.canceled.rawValue {
                    callback.onCancel()
                } else {
                    callback.onFailure(message: "Google 로그인 실패: \(error.localizedDescription)")
                }
                return
            }
            guard let idToken = result?.user.idToken?.tokenString else {
                callback.onFailure(message: "Google ID 토큰이 없다")
                return
            }
            callback.onSuccess(idToken: idToken, authorizationCode: nil)
        }
    }

    private func loginWithApple(nonce: String, callback: any IosSocialLoginCallback) {
        let request = ASAuthorizationAppleIDProvider().createRequest()
        request.requestedScopes = []
        request.nonce = nonce

        let delegate = AppleLoginDelegate(callback: callback) { [weak self] in self?.appleDelegate = nil }
        appleDelegate = delegate

        let controller = ASAuthorizationController(authorizationRequests: [request])
        controller.delegate = delegate
        controller.presentationContextProvider = delegate
        controller.performRequests()
    }

    /// 카카오·Google 콘솔의 iOS 플랫폼에 등록할 값 출력. iOS는 키 해시가 없고 번들 ID로 앱을 식별한다.
    /// DEBUG 빌드에서만 출력한다.
    static func logConsoleKeys() {
        #if DEBUG
        print("[SocialLogin] 카카오·Google 콘솔에 등록할 번들 ID: \(Bundle.main.bundleIdentifier ?? "없음")")
        #endif
    }

    static func topViewController() -> UIViewController? {
        let keyWindow = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap(\.windows)
            .first(where: \.isKeyWindow)
        var top = keyWindow?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}

/// Apple 로그인 결과를 콜백으로 바꾼다. Apple은 ID 토큰과 함께 서버에 보낼 일회용 인가 코드를 준다.
private final class AppleLoginDelegate: NSObject,
    ASAuthorizationControllerDelegate,
    ASAuthorizationControllerPresentationContextProviding {
    private let callback: any IosSocialLoginCallback
    private let onFinish: () -> Void

    init(callback: any IosSocialLoginCallback, onFinish: @escaping () -> Void) {
        self.callback = callback
        self.onFinish = onFinish
    }

    func authorizationController(
        controller: ASAuthorizationController,
        didCompleteWithAuthorization authorization: ASAuthorization
    ) {
        defer { onFinish() }
        guard
            let credential = authorization.credential as? ASAuthorizationAppleIDCredential,
            let tokenData = credential.identityToken,
            let idToken = String(data: tokenData, encoding: .utf8)
        else {
            callback.onFailure(message: "Apple ID 토큰이 없다")
            return
        }
        let authorizationCode = credential.authorizationCode.flatMap { String(data: $0, encoding: .utf8) }
        callback.onSuccess(idToken: idToken, authorizationCode: authorizationCode)
    }

    func authorizationController(controller: ASAuthorizationController, didCompleteWithError error: Error) {
        defer { onFinish() }
        if (error as? ASAuthorizationError)?.code == .canceled {
            callback.onCancel()
        } else {
            callback.onFailure(message: "Apple 로그인 실패: \(error.localizedDescription)")
        }
    }

    func presentationAnchor(for controller: ASAuthorizationController) -> ASPresentationAnchor {
        SocialLoginBridge.topViewController()?.view.window ?? ASPresentationAnchor()
    }
}
