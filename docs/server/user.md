# User API

Owned by `domain:user` and `data:user` (`UserRepository`, `UserService`, `UserRepositoryImpl`, `UserExceptionMapper`). Every endpoint here uses `@AuthHttpClient`. IDs are 13-character TSID strings.

## Endpoints

Implemented:

| Method | Path | Use | Screen |
| --- | --- | --- | --- |
| `GET` | `/api/v1/users/me` | My id and nickname | My page card, profile edit |
| `PATCH` | `/api/v1/users/me` | Change my nickname | Profile edit |
| `GET` | `/api/v1/users/me/verification-streak` | Current and longest streak | My page card |

### `GET` and `PATCH /api/v1/users/me`

Response `data`: `id`, `nickname`. On dev the request takes only `nickname` (required; the sign-up policy: 1 to 15 characters after space normalization, no emoji). Errors on `PATCH`: `400 INVALID_INPUT`, `400 NICKNAME_LENGTH`, `400 NICKNAME_INVALID_CHAR`, `400 NICKNAME_EMOJI_NOT_ALLOWED`, `409 NICKNAME_TAKEN`, `503 SERVICE_UNAVAILABLE`.

Not on dev yet (Notion lists them; OpenAPI does not): `ongoingGroupCount` (server PR #106), `profileImage` and `imageId`/`resetImage` (PR #48), `timeZone` (PR #93). The app does not read or send them.

### `GET /api/v1/users/me/verification-streak`

Response `data`: `currentStreakDays` (consecutive days up to today or yesterday in my time zone, counted by `authorLocalDate`), `longestStreakDays` (ended crews included).

## App behavior

- **Error mapping:** `UserExceptionMapper.kt` in `data:user` is the only place that reads these codes: `NICKNAME_TAKEN` → `NicknameTaken`; `NICKNAME_LENGTH`, `NICKNAME_INVALID_CHAR`, `NICKNAME_EMOJI_NOT_ALLOWED` → `InvalidNickname`. Other codes stay `ProovException.Api`.
- **My page:** every `STARTED` reloads `users/me` and the streak in parallel. Each part keeps its last value when a reload fails, and one load shows at most one toast ("네트워크 연결을 확인한 뒤 다시 시도해 주세요" offline, otherwise "잠시 후 다시 시도해 주세요"). Before the first load the nickname is empty and the numbers are 0.
    - The crew count stays 0 until `ongoingGroupCount` (PR #106) is on dev (`TODO` in `MyPageViewModel`).
    - The profile photo stays the default until `profileImage` (PR #48) is on dev.
    - The reminder count in the menu stays 0: reminders live only on the device and nothing counts them per promise yet.
    - The app version comes from the installed app, not the server: `@Named(APP_VERSION)` from `core:common`, provided by `androidApp` (`BuildConfig.VERSION_NAME`) and `IosAppGraph` (`CFBundleShortVersionString`).
- **Profile edit:** loads `users/me` once when it opens and does not reload. Until it arrives the empty field shows no error and saving is ignored; the nickname fills the field only if the user has not typed yet, so early input is kept. If the load fails, it shows the failure toast and closes.
    - The photo can still be picked, taken, or reset on screen, but nothing is sent: the server has no photo field or upload endpoint on dev. The picked photo is lost after saving and reopening.
    - Saving with the same nickname finishes without a request (also when only the photo changed). A changed nickname is sent normalized; success shows "프로필 수정이 완료되었어요." and goes back. A second save while it runs is ignored.
    - `NicknameTaken` shows the duplicated error under the field until the input changes. `InvalidNickname` → "사용할 수 없는 닉네임이에요.", offline → the network message, others → "프로필 저장에 실패했어요. 다시 시도해 주세요.". The input stays.

## Open with the server team

- `ongoingGroupCount`, `profileImage`, `timeZone`, and the photo upload endpoints on dev.
- Design check: "사용할 수 없는 닉네임이에요." and "프로필 저장에 실패했어요. 다시 시도해 주세요." are not in the design.
