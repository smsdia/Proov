# Error handling

## Return type

Repositories return `kotlin.Result<T>`. There is no custom `Result` type.

## Exception types

`core:model` defines a sealed `ProovException` (`com.proov.proov.core.model.exception`) so every `domain:*`, `data:*`, and `core:network` can share it without depending on each other. Add a subtype only when a screen reacts to it differently.

| Subtype | Meaning |
| --- | --- |
| `NetworkUnavailable` | The device cannot reach the server |
| `Unauthorized` | The token is missing or rejected |
| `Api(status, code, message)` | The server rejected the request with an error envelope (`code` is a String such as `NICKNAME_TAKEN`) |
| `Unknown` | Anything else |

`Api` is named after the contract, not `Server` or `Response`: `Unauthorized` is also a server response, and `Response` collides with `BaseResponse`, `ErrorResponse`, and Ktor `HttpResponse` in the data layer. Screens never compare `code` strings.

## Feature errors

A feature whose screens react to specific server codes declares a sealed exception in `domain:<feature>` with one subtype per distinct screen reaction (for example `AuthException.NicknameTaken`). `data:<feature>` converts `ProovException.Api` to it in a single mapping function (`AuthExceptionMapper.kt`), so each code string appears in exactly one place; codes no screen reacts to stay `ProovException.Api`. ViewModels branch on the types with `when`. Codes that only steer data-layer policy (for example the refresh-token codes in `AuthTokenRefresherImpl`) stay in that class's `when` and never reach a screen.

The `core:network` validator maps failures as follows:

| Failure | Subtype |
| --- | --- |
| No response (I/O error, connection failure, timeout) | `NetworkUnavailable` |
| 401 with a token code (`UNAUTHORIZED`, `EXPIRED_TOKEN`, `INVALID_TOKEN`) or no envelope, after the refresh attempt | `Unauthorized` |
| 401 with any other code (`INVALID_ID_TOKEN`, `LOGIN_ATTEMPT_INVALID`, `REFRESH_TOKEN_*`) | `Api`, because screens branch on it |
| 4xx/5xx with a parsable error envelope | `Api(status, code, message)` |
| Unparsable error body (406 without a body, HTML error page) or a success envelope whose `data` is `null` where data is required | `Unknown` (keeps the status and the cause) |

The envelope's `errors` map is not carried: screens branch on `code` (for example `NICKNAME_TAKEN`). Add it when a screen uses field messages.

## Retry

`HttpRequestRetry` retries only `GET` requests on 503 and transient I/O failures, at most twice with exponential backoff. Non-idempotent requests (`POST`, `PUT`, `PATCH`, `DELETE`) are never retried automatically, because a lost response could duplicate a created promise, verification, or cheer; their 503 reaches the screen as `Api(503, "SERVICE_UNAVAILABLE")` and the user retries.

## Flow of a failure

1. The `HttpResponseValidator` installed by `core:network` maps every failed call (error envelope, transport failure, timeout) to `ProovException` in one place, so no call site can skip it. Ktor types stay inside `core:network` and `data`.
2. The Repository returns `Result.failure(ProovException)`.
3. The ViewModel branches with `when` and turns the failure into `UiState` (an inline error state) or a side effect (toast, dialog). App-wide dialog policy reuses `DialogType` from `core:trigger`.
4. The UI turns the error type into text with a `StringResource`.

## Coroutines

- In `suspend` code use `suspendRunCatching` from `core:common`, not `runCatching`. Plain `runCatching` swallows `CancellationException`.
- `suspendRunCatching` rethrows `CancellationException`, but treats `TimeoutCancellationException` as a failure.

| Don't | Do |
| --- | --- |
| `runCatching { api.fetch() }` in a `suspend` function | `suspendRunCatching { api.fetch() }` |
