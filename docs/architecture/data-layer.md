# Data layer

`data:<feature>` implements the Repository interfaces declared in `domain:<feature>`. It is created with the first feature that needs it.

## Contents

```
data/<feature>/src/commonMain/kotlin/.../data/<feature>/
  repository/   XxxRepositoryImpl
  remote/service/   XxxService
  remote/dto/request/, remote/dto/response/
  remote/datasource/   only when combining services or remote + local
  local/   only when the feature stores values
  di/   only when a @Provides is needed
```

| Item | Rule |
| --- | --- |
| Service | `@Inject internal class`, one function per endpoint. Injects `@AuthHttpClient` or `@NoAuthHttpClient` (both when the feature mixes them), returns the DTO via `body<BaseResponse<T>>().requireData()`, and throws the `ProovException` produced by the `core:network` validator. No error checks per call |
| Repository implementation | `internal`. Binds to its domain interface with `@ContributesBinding(AppScope::class)`. The only place that wraps calls in `suspendRunCatching` and maps with `toDomain()` |
| DataSource | Created only when two or more Services, or remote and local, are combined repeatedly. A class without an interface unless a second implementation exists. A DataSource that only forwards a Service call is not created |
| DTO | `internal`, `@Serializable`. Never leaves the module. Holds the response shape and its `toDomain()` only: no injected collaborators and no side effects. Work that several callers repeat with a collaborator goes in an `internal` extension on that collaborator (`suspend fun TokenManager.save(tokens: TokensResponse)`) |
| Mapper | Lives in the DTO's file. Response: a member function of the response DTO, `fun toDomain()`. Request: an `internal` extension on the source type named `toDto()` (`fun SocialCredential.toDto(loginToken)`), so both directions read source-first as `toXxx`. Name it after the target (`toSignUpDto()`) only when one source maps to two DTOs with the same parameters. A request that only copies one value calls the DTO constructor directly. Covered by tests |
| Storage access | Uses `core:localstorage` for general values and `core:crypto` for sensitive ones |

Ktor is used without a Retrofit-style code generator (no Ktorfit, no KSP): the Service plays the role of a Retrofit service, and a wrapper interface over `HttpClient` is not added because `HttpClient` already abstracts the engine.

## Dependencies

- Allowed: its own `domain:<feature>`, `core:model`, `core:network`, `core:crypto`, `core:localstorage`, `core:common`.
- Never depended on by `presentation:*`. `app:shared` depends on it directly so Metro can collect its bindings.
- Ktor types do not cross the module boundary.

## Platform SDKs

A platform SDK that a feature needs (social login) is hidden behind an interface in `domain:<feature>` and implemented in the platform source sets of `data:<feature>`, so `domain` stays free of `Context` and `expect`/`actual`.

- Android: an SDK that needs an `Activity` (Kakao login, Credential Manager) reads it from a `CurrentActivityHolder` inside that `data` module, which keeps the resumed `Activity` as a `WeakReference` through `ActivityLifecycleCallbacks`. The application `Context` is not used, because Kakao rejects it. An androidx.startup `Initializer` in the `data` module registers the holder and initializes the SDK at app start, so the app module calls nothing. A manifest entry that needs a placeholder (the Kakao `AuthCodeHandlerActivity` scheme `kakao${KAKAO_NATIVE_APP_KEY}`) lives in the app manifest, because only the app module supplies `manifestPlaceholders`.
- iOS: a Swift-only SDK (KakaoSDK) is implemented in Swift in `app:iosApp` (`SocialLoginBridge.swift`) and passed to `MainViewController(socialLoginBridge:)`, which hands it to the `IosAppGraph` factory. Apple and Google sign-in use the same bridge so all providers follow one path. Swift Package Manager packages: `kakao-ios-sdk` (KakaoSDKAuth, KakaoSDKCommon, KakaoSDKUser) and `GoogleSignIn-iOS`; Sign in with Apple is an Xcode capability.
- The `nonce` from the server goes to every SDK as is, never hashed.
- Keys: `local.properties` is the single source (`base.url`, `kakao.native.app.key`, `google.web.client.id`, `google.ios.client.id`). Kotlin reads them through BuildKonfig and Android manifest placeholders. The `app:shared` task `generateIosSecrets` writes the untracked `app/iosApp/Configuration/Secrets.xcconfig` (`KAKAO_APP_KEY`, `GOOGLE_IOS_CLIENT_ID`, derived `GOOGLE_REVERSED_CLIENT_ID`), which `Config.xcconfig` includes with `#include?`; Xcode reads xcconfig when a build starts, so the shared `iosApp` scheme runs it as a Build pre-action (log: `$PROJECT_TEMP_DIR/generateIosSecrets.log`), and `embedAndSignAppleFrameworkForXcode` runs it again as a fallback. Surrounding quotes in `local.properties` values are stripped. In Release (Archive), `checkIosSecrets` fails the build when a required key is empty (the Google iOS client ID is optional until iOS Google login ships) or any key differs from what Xcode read at build start, so a build without keys or with stale keys never reaches TestFlight. `GoogleService-Info.plist` is not used. These are public identifiers that ship in the app; real secrets stay on the server.
- `data:auth` runs the whole login (`login/start`, the SDK with the server `nonce`, `login`, token save) inside `AuthRepository.login(provider)`; the ViewModel makes one call.

## Network calls

- Wrap suspend work with `suspendRunCatching`, never plain `runCatching` (see [error-handling](error-handling.md)).
- Transport failures and server error codes reach this layer already mapped to `ProovException` by the `core:network` validator.
- The request, response, auth, and error code contract comes from `docs/server/`. Do not start a server call before its spec exists there.

## Tests

Required: error mapping (use Ktor `MockEngine` in `commonTest`) and DTO-to-model mapping. Build the Service under test on `createHttpClient(baseUrl, engine = MockEngine(...), retryBaseDelayMillis = 1)` from `core:network`, so the test goes through the same validator as the app. App code never calls `createHttpClient`; it injects a qualified client. Do not write tests that only check delegation or library behavior. See [HARNESS](../HARNESS.md#required-tests-by-layer).
