# Cheer API

Owned by the `cheer` package of `domain:promise` and `data:promise` (`CheerRepository`, `CheerService`, `CheerRepositoryImpl`, `CheerExceptionMapper`, `CheerException`). The package refers to promises and verifications only by id; see [modularization](../architecture/modularization.md). Every endpoint here uses `@AuthHttpClient`. IDs are 13-character TSID strings. Counts the server sends as `Long` become `Int` in the domain.

## Endpoints

Implemented:

| Method | Path | Use | Screen |
| --- | --- | --- | --- |
| `POST` | `/api/v1/promises/{promiseId}/cheers` | Cheer a friend's promise (`201 CREATED`) | Crew detail cheer sheet |
| `POST` | `/api/v1/verifications/{verificationId}/cheers` | Cheer a friend's verification (`201 CREATED`) | Verification detail |
| `GET` | `/api/v1/promises/{promiseId}/cheers` | Cheers received by a promise and its verifications | Promise detail 받은 응원 tab |

### `POST .../cheers` (promise and verification)

Request: `cheerType`. Response `data`: `cheerId`, `promiseId`, `verificationId` (null for a promise cheer), `cheerType`, `sentAt`. The app does not read the response.

A promise takes one cheer per day in the sender's time zone (the server's user setting, `Asia/Seoul` when unset, not the device); it opens again at the next local midnight, and changing the card does not allow a second one. A verification takes one cheer ever. The two limits are counted separately. An ended crew takes no new cheers.

Errors: `400 INVALID_INPUT`, `403 CHEER_TO_SELF_NOT_ALLOWED`, `404 GROUP_NOT_FOUND`, `404 GROUP_MEMBER_NOT_FOUND` (the author left), `409 GROUP_ENDED`; promise also `404 PROMISE_NOT_FOUND` and `409 CHEER_ALREADY_SENT_TODAY`; verification also `404 VERIFICATION_NOT_FOUND`, `404 PROMISE_NOT_FOUND`, and `409 CHEER_ALREADY_SENT`.

### `GET /api/v1/promises/{promiseId}/cheers`

Response `data`: `receivedCheerCount` (Long, total) and `cheers[]` of `cheerType`, `receivedCount`, `lastReceivedAt`, ordered by `lastReceivedAt` newest first (ties in `GREAT_JOB`, `CONGRATULATIONS`, `KEEP_GOING`, `CHEER_UP` order). Types never received are absent; no cheers is `cheers: []`. The app reads only `cheers` and sums the types it can show for the tab label, so it ignores `receivedCheerCount`. Promise and verification cheers are summed. Current members of an ended crew can still read it. Errors: `404 PROMISE_NOT_FOUND`.

`cheerType` values are listed in [promise.md](promise.md). Unknown values are dropped.

## App behavior

- **Error mapping:** `CheerExceptionMapper.kt` is the only place that reads these codes: `CHEER_ALREADY_SENT_TODAY` and `CHEER_ALREADY_SENT` → `AlreadySent`, `CHEER_TO_SELF_NOT_ALLOWED` → `SelfCheer`, `PROMISE_NOT_FOUND`, `VERIFICATION_NOT_FOUND`, and `GROUP_MEMBER_NOT_FOUND` → `TargetNotFound`, `GROUP_NOT_FOUND` → `NotMember`, `GROUP_ENDED` → `CrewEnded`. Other codes stay `ProovException.Api`. The screens hide the cheer button on the viewer's own promise or verification, so `SelfCheer` only closes the sheet and shows the generic failure message.
- **Sending:** a second send to the same promise or verification while its cheer is in flight is ignored, even after closing and reopening the sheet. There is no loading indicator. `POST` is never retried automatically.
- **Crew detail:** success closes the sheet, marks the friend promise `isCheeredToday` locally, and shows the "○○! 응원을 보냈어요" snackbar. `AlreadySent` closes the sheet, marks it locally, and shows "오늘은 이미 응원을 보냈어요.". `TargetNotFound` closes the sheet, shows "삭제된 공약이에요.", and reloads the detail. `NotMember` closes the screen as not a member. `CrewEnded` closes the sheet and shows "이미 종료된 모임이라 응원할 수 없어요.". Other failures keep the sheet and the chosen card and show "응원 보내기에 실패했어요. 다시 시도해 주세요." (offline uses the network message). On re-entry the disabled "이미 응원을 보냈어요." button comes back from `cheeredToday`.
- **Verification detail:** success adds one to the chosen card (skipped when a reload in the meantime already returned `cheered`), marks `isCheerSent`, and closes the sheet with no snackbar. `AlreadySent` marks `isCheerSent` only, closes the sheet, and shows "이미 응원을 보낸 인증이에요."; the counts are not reloaded and catch up on the next `STARTED` load from `cheered`. `TargetNotFound` closes with "삭제된 인증이에요.", `NotMember` closes as not a member, and `CrewEnded` and other failures match the crew detail.
- **Promise detail:** the 받은 응원 tab loads on every `STARTED`, in parallel with the verification list. While a request is in flight and there is nothing to show, it shows the shared `green400` `ProovLoadingIndicator` in the middle of the tab (the screen starts in this state); once the request succeeds or fails it shows the result, the empty state included. A reload with cheers on screen keeps them without the indicator. It keeps the server order and shows only received types; the tab label shows the total. `TargetNotFound` closes with "삭제된 공약이에요."; other failures keep the previous list without a toast.
- **Overlapping sends (crew detail):** closing the sheet while a cheer is in flight lets the user open another friend's sheet and send right away. The earlier result still marks its own promise and shows its snackbar or toast, but closes the sheet only if it is still that promise's sheet.
- **Closing once:** crew screens send their close side effect through `CloseOnce` at most once, so a load and a cheer failing together close the screen once.
