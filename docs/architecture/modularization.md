# Modularization

Single source for the module list, naming, dependency rules, and adding modules.

## Module tree

```
app/        androidApp, iosApp, shared
core/       common, crypto, designsystem, localstorage, model, navigation, network, trigger
presentation/<feature>/   api, impl   (home, crew, mypage, notification, splash)
presentation/auth/<feature>/   api, impl   (login, signup; `auth` is only a folder, not a module)
domain/<feature>          (auth, crew, promise; others are created with the first feature that needs them)
data/<feature>            (auth, crew, promise; others are created with the first feature that needs them)
```

`core:*` holds modules that more than one feature uses. `domain` and `data` are top-level groups, not part of `core`, so a path pattern (`:domain:*`, `:data:*`) is enough to enforce rules.

## Modules

| Module | Responsibility |
| --- | --- |
| `app:androidApp` | Android entry point (`MainActivity`) and Android-only settings |
| `app:iosApp` | iOS entry point. SwiftUI code lives only here. The Xcode build calls `:app:shared:embedAndSignAppleFrameworkForXcode`. `Configuration/Config.xcconfig` holds the fixed bundle ID `com.proov.proov` (same as the Android `applicationId`; registered in App Store Connect and the Kakao and Google consoles, so it never changes) and the Apple `TEAM_ID`, which is a public identifier and is committed. Signing is automatic; certificates, profiles, and `.p8` keys never enter the repo |
| `app:shared` | iOS Framework umbrella and the composition point. `commonMain` holds `ui` (`ProovRoot`, `ProovApp`, `ProovAppState`, `MainViewModel`, `MainTab`, `ProovNavConfig`) and `di` (`AppGraph`, ViewModel factory, image loader binding). Platform graphs (`AndroidAppGraph`, `IosAppGraph`) and the iOS entry (`MainViewController`) live in the platform source sets |
| `presentation:<x>:api` | `NavKey` types, `Navigator` extension functions, and the `<Feature>NavSerializersModule` that registers them only. No UI, resources, domain, or data code |
| `presentation:<x>:impl` | Screens, `UiState`, ViewModel, `xxxEntry` extensions on `EntryProviderScope` |
| `core:common` | Shared extensions (`extension`) and utilities (`util`, including `suspendRunCatching`, `TextLengthRule` with `TextLengthError` and `codePointLength` for every input length check, and `NameValidation`, the shared nickname, crew-name, and promise-title rule: normalize spaces, `NameLengthRule` of 1 to 15 characters, no emoji). Depends only on Compose and Lifecycle KMP artifacts, declared `implementation`. No platform APIs, no other `core:*`. `ClockProvider` binds `kotlin.time.Clock` so classes that read the time inject it and tests fix it |
| `core:model` | Models shared by presentation, domain, and data |
| `core:designsystem` | Theme (`ProovTheme`, `ProovColors`, `ProovTypography`), shared components, fonts. Platform APIs bound to composition (system image picker `rememberImagePicker`, text sharing `rememberTextSharer`, clipboard copy `rememberTextCopier`) live in the `platform` package as a `fun interface` plus `@Composable expect fun rememberXxx()`; promote to a `core:ui` module when it grows or needs dependencies the design system should not carry |
| `core:navigation` | `Route`, `MainRouteTab`, `NavigationState`, `Navigator`. Rules are in [navigation.md](navigation.md) |
| `core:trigger` | App-wide UI events (toast, snackbar, dialog): `GlobalUiEventHolder`, `LocalGlobalUiEventTrigger`, `GlobalMessageHost`, `DialogType`. `ProovApp` provides the holder and shows one dialog slot. Screens collect side effects and call `LocalGlobalUiEventTrigger.current`. `DialogType` holds app-wide policy only; a feature-specific dialog is declared in that screen with `ProovDialog` |
| `core:localstorage` | General settings storage (DataStore Preferences, shared KMP implementation). `LocalStorageProvider` provides `DataStore<Preferences>`; only the file path (`@Named(PREFERENCES_FILE)`) comes from the platform graph. Sensitive values go to `core:crypto` |
| `core:crypto` | Secure storage for sensitive values such as tokens. `SecureStorage` (`put`/`get`/`remove`) and `SecureKey` (`ACCESS_TOKEN`, `REFRESH_TOKEN`; the fixed `id` is used for the file name, Keychain account, and GCM AAD) are in `commonMain`; implementations bind with `@ContributesBinding`. Android (`AndroidSecureStorage`) stores per-key files encrypted with a Keystore AES-256-GCM key (direct JCA, no Tink) in `noBackupFilesDir`; it recreates the key and retries once only on key-related exceptions, and clears all stored items when it recreates the key. iOS (`IosSecureStorage`) uses Keychain (`AfterFirstUnlockThisDeviceOnly`) and clears leftover items after reinstall. `get` deletes a permanently failed item and returns `null`; only transient errors propagate. The memory cache and the fallback on save failure belong to `TokenManager` (`token` package of this module: `accessToken()`, `refreshToken()`, `refreshTokenExpiresAt()`, `save`, `clear`, `expireSession`; storage only, no network; `SecureKey.REFRESH_TOKEN_EXPIRES_AT` keeps the expiry for auto-login) |
| `core:network` | Ktor `HttpClient` creation and Metro `NetworkProvider`. The base URL comes from `base.url` in `local.properties` (exposed as `BuildKonfig.BASE_URL`). A missing value only warns at build time, because CI has no `local.properties`; `createHttpClient` fails at startup with a message naming the key. Two clients share one setup (serialization, timeout, logging, `HttpResponseValidator`): `@AuthHttpClient` adds the bearer `Auth` plugin, `@NoAuthHttpClient` does not. There is no unqualified `HttpClient` binding, so every Service must choose; token refresh always uses `@NoAuthHttpClient`. The bearer plugin reads tokens from `TokenManager` (`core:crypto`) with Ktor's token cache off, so a logout or new login takes effect on the next request, and merges concurrent refreshes with a mutex: a request that waited reuses the token another request already refreshed and refreshes through the `AuthTokenRefresher` interface declared here; `data:auth` implements it because the refresh endpoint and its rules are auth feature knowledge. An expired access token is refreshed silently. When refresh cannot recover (`REFRESH_TOKEN_INVALID`, `REFRESH_TOKEN_REUSED`), the refresher calls `TokenManager.expireSession()` and returns `false`; a transient refresh failure (offline, timeout, 503) throws instead, so only the original request fails and the session stays; any token 401 that survives the refresh and retry (for example `INVALID_TOKEN`) also calls it through the validator's `onUnauthorized` hook on `@AuthHttpClient`. `expireSession()` clears the tokens and emits `sessionExpired` once; `ProovAppState` collects it, shows the expiry toast, and resets the back stack to `Login`. User logout calls `clear()` and emits nothing. The refresh token expiry is fixed at first login and rotation does not extend it, so there is no proactive refresh. `NetworkMonitor` (`isOnline: Flow<Boolean>`) is common; `AndroidNetworkMonitor` and `iOSNetworkMonitor` bind with `@ContributesBinding` in their platform source sets. `ProovAppState.isOffline` exposes the result |
| `domain:auth` | Auth business types: `AuthRepository` (login, sign-up, nickname, logout, `hasValidSession`), `LoginResult` (`LoggedIn`, `NeedsSignUp`), `AuthException` (`NicknameTaken`, `InvalidNickname`, `LoginAttemptExpired`, `AlreadySignedUp`, `WithdrawalInProgress`; `data:auth` maps server codes to it), `SocialProvider`, `SocialCredential`, the `SocialLoginClient` interface and `SocialLoginException` (`Cancelled`, `Failed`). Depends only on `core:model` |
| `data:auth` | Auth implementations. `AuthService` (`@NoAuthHttpClient`), `AuthRepositoryImpl` (keeps a new account's login credentials in memory until sign-up), and `AuthTokenRefresherImpl` (implements `core:network`'s `AuthTokenRefresher`). Platform social login: `AndroidSocialLoginClient` (Kakao, Google via Credential Manager) with `CurrentActivityHolder` and a `SocialLoginInitializer` that androidx.startup runs at app start (Kakao SDK init, activity tracking); `IosSocialLoginClient` delegates to the Swift `IosSocialLoginBridge`, which `app:shared` exports to the iOS framework. Keys come from BuildKonfig (`KAKAO_NATIVE_APP_KEY`, `GOOGLE_WEB_CLIENT_ID`) |
| `domain:crew` | Crew business types: `CrewRepository` (list, create, invitation, join, detail, crew promises, today's verifications, invite code, leave preview), the crew models (`Crew`, `CrewDetail`, `CrewInvitation`, `CrewPromise`, `CrewTodayVerification`, `CrewLeavePreview`), and `CrewException` (`NotFound`, `Ended`, `InviteCodeNotFound`, `InviteCodeChanged`, `CapacityReached`; `data:crew` maps server codes to it). The crew promise and verification types are read models for crew screens, not the promise source; `domain:promise` links to them only by `promiseId`. Depends only on `core:model` |
| `data:crew` | Crew implementations. `GroupService` (`@AuthHttpClient`; the server calls a crew a group, and that name stays inside the DTOs and the Service) and a stateless `CrewRepositoryImpl` with `CrewExceptionMapper` |
| `domain:promise` | Promise and verification business types: `PromiseRepository` (create, update, deletion preview, delete), `VerificationRepository` (register, a promise's verifications, detail, my verifications grouped by promise), the models (`PromiseSettings`, `SavedPromise`, `PromiseDeletionPreview`, `VerificationMethod`, `RegisteredVerification`, `VerificationRecord`, `VerificationDetail`, `PromiseVerificationGroup`, `CheerType`, `CursorPage`), and `PromiseException` (`data:promise` maps server codes to it). Verification lives here, not in its own module, because its endpoints sit under a promise and a later use case combines both repositories. Depends on `core:model` and `kotlinx-datetime` (calendar dates are `LocalDate`) |
| `data:promise` | Promise and verification implementations. One `PromiseService` (`@AuthHttpClient`) for both, stateless `PromiseRepositoryImpl` and `VerificationRepositoryImpl`, and `PromiseExceptionMapper` |

`core:network` depends on `core:model` (api, for `ProovException`) and `core:crypto` (for `TokenManager`). `core:network`, `core:crypto`, and `core:localstorage` are infrastructure: they set things up and do not fetch feature data. Only `data:*` and `app:shared` may depend on them.

## Dependency rules

The layer rules are in [ARCHITECTURE.md](../ARCHITECTURE.md#dependency-direction). Module-level rules:

- `@DependencyGraph` lives only in the platform source sets of `app:shared`. Metro collects contributions from the owning module's compile classpath, so `app:shared` must depend directly on every module that uses `@ContributesTo` / `@ContributesBinding` / `@ContributesIntoMap`.
- `presentation:*`, `domain:*`, `data:*`, and `core:*` never depend on `app:*`.
- `presentation:<x>:impl` modules never depend on each other. To navigate to another feature, depend on that feature's `api` and call `Navigator`.
- `presentation:<x>:api` depends only on `core:navigation` and serialization.
- `domain:*` modules never depend on each other.

## Adding a module

- Apply a convention plugin through its catalog alias, for example `alias(libs.plugins.proov.kmp.library)`: `proov.kmp.library`, `proov.kmp.compose`, `proov.kmp.serialization`, `proov.kmp.feature`, and `proov.android.application` for the app module. A feature `api` applies `proov.kmp.serialization`; an `impl` applies `proov.kmp.feature` and references its own `api`. A new plugin is registered in `build-logic` (`gradlePlugin`) and in the `[plugins]` section of `libs.versions.toml`.
- Plugin classes (entry points) sit at the root of `build-logic/convention/src/main/kotlin`. Implementation (`DependencyManager`, `AppConfig`, `Catalog`) is `internal` in `com.proov.proov.buildlogic`. Dependencies a plugin adds are grouped per feature in `DependencyManager`. SDK and JVM versions, namespace rules, and plugin ID constants live in `AppConfig.kt`. The JVM target is 11.
- Depend on modules through type-safe accessors, for example `implementation(projects.core.model)`. Inside `build-logic` accessors are unavailable, so only the core dependencies added by `DependencyManager.addFeatureDependencies` stay as path strings.
- Register the module in `settings.gradle.kts` and update the tables above. Extend `verifyModuleDependencies` if the module introduces a new rule.

## Dependency policy

Add a new dependency only with a stated reason and impact. Keep verified stable versions; do not upgrade just because a newer version exists.

## Lint and format

`ktlint` runs on every module through the convention plugins; rules are in the root `.editorconfig` (`intellij_idea` style, 120 columns, Composable function names allowed). Build-generated sources under `build/` are excluded.
