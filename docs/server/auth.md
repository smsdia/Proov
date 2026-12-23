# Auth API

Owned by `domain:auth` and `data:auth`. Every endpoint here uses `@NoAuthHttpClient`. Timestamps are UTC ISO-8601 strings.

## Login flow

1. `POST /api/v1/auth/login/start` returns a one-time `loginToken` and `nonce`.
2. The platform SDK signs in with that `nonce` and returns an `idToken` (Apple also returns an `authorizationCode`).
3. `POST /api/v1/auth/login` returns tokens for an existing member, or `isCompletedSignUp=false` for a new account.
4. A new account signs up with `POST /api/v1/users`, resending the same `provider`, `idToken`, `loginToken`, and Apple `authorizationCode` with a nickname.

`AuthRepository.login(provider)` runs steps 1 to 3. Providers: Android Kakao and Google; iOS Kakao, Apple, and Google.

## Endpoints

### `POST /api/v1/auth/login/start`

| Request | Type | Note |
| --- | --- | --- |
| `provider` | String | `APPLE`, `KAKAO`, `GOOGLE` |

| Response `data` | Type | Note |
| --- | --- | --- |
| `loginToken` | String | One-time, sent to login and sign-up |
| `nonce` | String | Passed to the social SDK as is |
| `expiresAt` | String | Default 5 minutes |

Errors: `400 INVALID_INPUT`, `503 SERVICE_UNAVAILABLE`.

### `POST /api/v1/auth/login`

| Request | Type | Note |
| --- | --- | --- |
| `provider` | String | |
| `idToken` | String | Up to 16,384 characters |
| `loginToken` | String | Up to 128 characters |
| `authorizationCode` | String? | Apple only (required after server PR #16) |

| Response `data` | Type | Note |
| --- | --- | --- |
| `isCompletedSignUp` | Boolean | `false` means sign-up is needed |
| `tokens` | [Tokens](#tokens)? | Only for an existing member |

Errors: `400 INVALID_INPUT`, `401 INVALID_ID_TOKEN`, `401 LOGIN_ATTEMPT_INVALID`, `409 WITHDRAWAL_PENDING`, `409 WITHDRAWAL_MANUAL_REQUIRED`, `503 SOCIAL_LOGIN_UNAVAILABLE`, `503 SERVICE_UNAVAILABLE`.

### `POST /api/v1/users` (sign-up, `201 CREATED`)

Request: the login request fields plus `nickname` (1 to 15 characters after space normalization, no emoji). Response `data`: [Tokens](#tokens).

Errors: `400 INVALID_INPUT`, `400 NICKNAME_LENGTH`, `400 NICKNAME_INVALID_CHAR`, `400 NICKNAME_EMOJI_NOT_ALLOWED`, `409 NICKNAME_TAKEN`, `409 ALREADY_SIGNED_UP`, `401 INVALID_ID_TOKEN`, `401 LOGIN_ATTEMPT_INVALID`, `409 WITHDRAWAL_PENDING`, `409 WITHDRAWAL_MANUAL_REQUIRED`, `503 SOCIAL_LOGIN_UNAVAILABLE`, `503 SERVICE_UNAVAILABLE`.

### `POST /api/v1/auth/refresh`

Request: `refreshToken` (up to 128 characters). Response `data`: [Tokens](#tokens) (both tokens rotate).

Errors: `400 INVALID_INPUT`, `401 REFRESH_TOKEN_INVALID` (missing, expired, revoked, or under 60 seconds left), `409 REFRESH_TOKEN_RACE` (an already rotated token resent within 10 seconds; use the stored latest token, do not resend), `401 REFRESH_TOKEN_REUSED` (the whole session is revoked), `503 SERVICE_UNAVAILABLE`.

### `POST /api/v1/auth/logout`

No `Authorization` header. Request: `refreshToken`. Response `data`: `null`. An unknown or already revoked token still returns 200. Errors: `400 INVALID_INPUT`, `503 SERVICE_UNAVAILABLE`.

### `GET /api/v1/nicknames/suggestion`

Response `data`: `nickname` (String). Not a reservation. Errors: `503 SERVICE_UNAVAILABLE` (all candidates taken).

### `GET /api/v1/nicknames/availability?value=`

Response `data`: `available` (Boolean; `false` means taken). Errors: `400 INVALID_INPUT`, `400 NICKNAME_LENGTH`, `400 NICKNAME_INVALID_CHAR`, `400 NICKNAME_EMOJI_NOT_ALLOWED`. The final duplicate check happens at sign-up.

### Tokens

| Field | Type | Note |
| --- | --- | --- |
| `accessToken` | String | JWT, default 30 minutes |
| `accessTokenExpiresAt` | String | |
| `refreshToken` | String | Replaced on every refresh |
| `refreshTokenExpiresAt` | String | Fixed at first login (default 30 days); refresh does not extend it |

## App behavior

- **Login screen:** `LoginViewModel` calls `AuthRepository.login`. An existing member goes to Home (`navigateAndClear`), a new account to `Signup`. A cancelled SDK sheet shows nothing; offline, withdrawal codes, and other failures show a toast. Taps are ignored while a login is running.
- **Sign-up screen:** the nickname field is prefilled from `/nicknames/suggestion` (left empty on failure). "Next" signs up with the normalized nickname; `AuthException.NicknameTaken` shows the duplicate error under the field, `InvalidNickname` shows a toast, and `LoginAttemptExpired`, `AlreadySignedUp`, or `WithdrawalInProgress` show a toast and return to Login. On success the back stack is reset to Home and `CrewCreate(isOnboarding = true)` opens on top; only this entry shows "나중에 하기". The profile photo is not sent until the S3 upload API is deployed. Leaving the screen calls `cancelSignUp()`.
- **Sign-up handoff:** for a new account, `data:auth` keeps the login credentials in an `@SingleIn(AppScope)` memory holder and returns `NeedsSignUp`; they never go into a `NavKey`. The sign-up screen calls `signUp(nickname)`. The holder is cleared on sign-up success or on returning to login, and kept on nickname errors so the user can retry. If the holder is empty (process restart) or the server returns `LOGIN_ATTEMPT_INVALID` or `INVALID_ID_TOKEN`, the screen shows the login-expired toast and returns to login.
- **Token refresh (`AuthTokenRefresherImpl`):** `REFRESH_TOKEN_INVALID`, `REFRESH_TOKEN_REUSED`, `INVALID_INPUT`, or no stored refresh token expire the session. `REFRESH_TOKEN_RACE` continues only if a newer refresh token was stored meanwhile; otherwise the rotation response was lost and resending the old token would revoke the whole session, so the session expires. Any other failure (offline, 503) is thrown and the session stays.
- **Error mapping:** `AuthExceptionMapper.kt` in `data:auth` is the only place that reads these codes for screens: `NICKNAME_TAKEN` → `NicknameTaken`; `NICKNAME_LENGTH`, `NICKNAME_INVALID_CHAR`, `NICKNAME_EMOJI_NOT_ALLOWED` → `InvalidNickname`; `LOGIN_ATTEMPT_INVALID`, `INVALID_ID_TOKEN` → `LoginAttemptExpired`; `ALREADY_SIGNED_UP` → `AlreadySignedUp`; `WITHDRAWAL_PENDING`, `WITHDRAWAL_MANUAL_REQUIRED` → `WithdrawalInProgress`. Other codes stay `ProovException.Api`.
- **Sign-up expiry:** a missing holder or `LoginAttemptExpired` on sign-up clears the holder; nickname errors keep it for a retry.
- **Auto-login:** `TokenManager` stores `refreshTokenExpiresAt` (`SecureKey.REFRESH_TOKEN_EXPIRES_AT`) with the tokens. `AuthRepository.hasValidSession()` is true when a refresh token exists and expires more than 60 seconds from now; otherwise the tokens are cleared. `SplashViewModel` runs this check alongside the animation and then goes to Home or Login. No server call, so it works offline.
- **Session expiry:** see `core:network` in [modularization](../architecture/modularization.md).
- **Logout:** `MyPageViewModel.logout()` then the logout snackbar and `navigateAndClear(Login)`. The repository calls the endpoint once and ignores the result, then always calls `TokenManager.clear()` (no expiry toast) and goes to Login. Withdrawal is out of scope until its API is deployed.

## Open with the server team

- Apple: the app passes the raw `nonce` to Apple (not its SHA-256 hash), so the `nonce` claim holds the raw value; confirm the server compares it as is.
- Apple `authorizationCode` depends on server PR #16; the app sends it for Apple either way.
