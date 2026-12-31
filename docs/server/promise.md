# Promise and Verification API

Owned by `domain:promise` and `data:promise`. Every endpoint here uses `@AuthHttpClient`. IDs are 13-character TSID strings. Calendar dates (`startsOn`, `endsOn`, `authorLocalDate`) are `YYYY-MM-DD` and become `LocalDate`; `recordedAtUtc` is a UTC instant shown in the viewer's device time zone. Counts the server sends as `Long` become `Int` in the domain. The server calls a crew a group; the DTOs keep `groupId`/`groupName` and the mapper renames them.

## Endpoints

Implemented:

| Method | Path | Use | Screen |
| --- | --- | --- | --- |
| `POST` | `/api/v1/promises` | Create (`201 CREATED`) | Promise create |
| `PUT` | `/api/v1/promises/{promiseId}` | Update | Repository only (see below) |
| `GET` | `/api/v1/promises/{promiseId}/deletion-preview` | Records lost on delete | Promise detail delete sheet |
| `DELETE` | `/api/v1/promises/{promiseId}` | Delete (`data: null`) | Promise detail |
| `POST` | `/api/v1/promises/{promiseId}/verifications` | Register a verification (`201 CREATED`) | Verification |
| `GET` | `/api/v1/promises/{promiseId}/verifications` | A promise's verifications | Promise detail tab, history group paging |
| `GET` | `/api/v1/verifications/{verificationId}` | Verification detail | Verification detail |
| `GET` | `/api/v1/users/me/verifications` | My verifications grouped by promise | 나의 인증 기록 (`CrewPromiseHistory`) |

Not implemented yet: promise detail `GET /api/v1/promises/{promiseId}` (`진행 중`) and the S3 photo upload endpoints (`진행 중`). Cheer endpoints are in [cheer.md](cheer.md).

### `POST /api/v1/promises` and `PUT /api/v1/promises/{promiseId}`

Request: `groupId` (create only), `title` (1 to 15 characters after space normalization, no emoji), `weeklyTargetDays` (1 to 7; 7 is daily), `dailyTargetCount` (1 to 10), `startsOn`, `endsOn`, `verificationMethods` (`TEXT`, `PHOTO`, one or more, no duplicates). The app sends a daily promise as 7 days and a weekly promise as 1 per day.

Response `data`: `promiseId`, `groupId`, `groupName`, `promiseTitle`, `verificationMethods`, `weeklyTargetDays`, `dailyTargetCount`, `startsOn`, `endsOn`, `revisionCount`, `remainingRevisionCount`. Unknown verification methods are dropped.

Create rules: a past start date or one more than 30 days ahead is rejected; daily promises last 3 to 84 days and weekly ones 7 to 84; when the first week has fewer days left than the weekly target, the server moves both dates to the next Monday. Update rules: `startsOn` must be the stored value; `endsOn` stays within 84 days of it and cannot move before today; at most three distinct revisions.

Errors: `400 INVALID_INPUT`, `400 PROMISE_TARGET_INVALID`, `400 PROMISE_PERIOD_INVALID`, `400 PROMISE_START_DATE_INVALID` (create), `400 PROMISE_START_DATE_IMMUTABLE` and `400 PROMISE_END_DATE_PASSED` (update), `403 FORBIDDEN`, `404 PROMISE_NOT_FOUND`, `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 PROMISE_REVISION_LIMIT` (update).

### `GET .../deletion-preview` and `DELETE /api/v1/promises/{promiseId}`

Preview `data`: `promiseTitle`, `verificationCount`, `receivedCheerCount`. Delete returns `data: null`; the promise, its verifications, and cheers are soft-deleted together. Errors: `403 FORBIDDEN` (not the author), `404 PROMISE_NOT_FOUND`, `404 GROUP_NOT_FOUND`.

### `POST /api/v1/promises/{promiseId}/verifications`

Request: `content` (trimmed, 15 to 300 code points) and `imageId` (server PR #47, not on dev yet; the app's request field is still named `photoId` and never sent), each only for the chosen method. The app does not send a time; the server records the request time. Response `data`: `verificationId`, `promiseId`, `recordedAtUtc`, `authorLocalDate`.

On develop the server accepts only promises whose only method is `TEXT`; any promise that includes `PHOTO` gets `VERIFICATION_METHOD_MISMATCH`. Errors: `400 INVALID_INPUT`, `400 VERIFICATION_METHOD_MISMATCH`, `403 FORBIDDEN`, `404 PROMISE_NOT_FOUND`, `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 VERIFICATION_OUTSIDE_PROMISE_PERIOD`; with photos also `404 IMAGE_NOT_FOUND`, `409 IMAGE_NOT_UPLOADED`, `409 IMAGE_ALREADY_ATTACHED`.

### `GET /api/v1/promises/{promiseId}/verifications`

Query: `cursor` (a previous `nextCursor` or a group's `nextRecordsCursor`), `size` (1 to 100, default 20). Response `data`: `records[]` (`verificationId`, `content` (null for photo-only), `image` (PR #47, not on dev yet), `recordedAtUtc`, `authorLocalDate`, `cheers[]` of `{cheerType, count}`), newest first, and `nextCursor`. Errors: `400 INVALID_INPUT`, `404 PROMISE_NOT_FOUND`.

### `GET /api/v1/verifications/{verificationId}`

Response `data`: `verificationId`, `promiseId`, `promiseTitle`, `groupId`, `groupName`, `ownerNickname`, `isMine`, `content`, `image` (PR #47, not on dev yet), `recordedAtUtc`, `authorLocalDate`, `cheers[]`, `cheered`. Errors: `404 VERIFICATION_NOT_FOUND`.

### `GET /api/v1/users/me/verifications`

Query: `cursor`, `size` (promises per page, 1 to 100, default 20), `recordSize` (records per promise, 1 to 20, default 20). Response `data`: `promises[]` (`promiseId`, `promiseTitle`, `groupId`, `groupName`, `verificationCount`, `latestRecordedAtUtc`, `records[]`, `nextRecordsCursor`), most recent first, and `nextCursor`. Deleted promises are excluded. Errors: `400 INVALID_INPUT`.

`cheerType` values: `GREAT_JOB` (대단해), `CONGRATULATIONS` (축하해), `KEEP_GOING` (조금만 더), `CHEER_UP` (파이팅). Unknown values are dropped.

## App behavior

- **Error mapping:** `PromiseExceptionMapper.kt` in `data:promise` is the only place that reads these codes: `PROMISE_NOT_FOUND` → `PromiseNotFound`, `VERIFICATION_NOT_FOUND` → `VerificationNotFound`, `GROUP_NOT_FOUND` and `FORBIDDEN` → `NotMember`, `GROUP_ENDED` → `CrewEnded`, `PROMISE_START_DATE_INVALID` → `StartDateInvalid`, `PROMISE_REVISION_LIMIT` → `RevisionLimit`, `PROMISE_END_DATE_PASSED` → `EndDatePassed`, `PROMISE_START_DATE_IMMUTABLE` → `StartDateImmutable`, `VERIFICATION_OUTSIDE_PROMISE_PERIOD` → `OutsidePeriod`, `VERIFICATION_METHOD_MISMATCH` → `MethodMismatch`. Other codes stay `ProovException.Api`.
- **Paging:** every cursor list uses `CursorPager` in `presentation:crew:impl` (`paging`). A refresh cancels a next-page load in flight; a failure keeps the items and turns the loading footer off.
- **Freshness:** no cache. Promise detail, verification detail, and 나의 인증 기록 reload their first page every time they reach `STARTED`.
- **Not a member:** `NotMember` shows the Info snackbar "모임에 더 이상 참여하고 있지 않아요." and closes the screen. A deleted promise shows "삭제된 공약이에요." and closes.
- **Create:** STEP1 lists every `ONGOING` crew from `GET /api/v1/groups`, reading all pages with `size=100` (`CrewRepository.getCrews`). The start button recomputes the period for today, then sends the request; a second tap while it runs is ignored. The completion card uses the response title, crew name, and dates. The period-changed snackbar shows when the saved dates differ from the period on screen (a date change or the server's first-week shift). `PROMISE_START_DATE_INVALID` recomputes today and retries once; a second rejection shows a toast. `GROUP_ENDED`, `GROUP_NOT_FOUND`, and `403` close as not a member. The reminder stays on the device and is not sent.
- **Verification input:** both the photo and text sections show. The button turns on when there is a photo or valid text; text, once started, must be 15 to 300 code points after trimming, even with a photo. Input is never truncated: under 15 shows "15자 이상 인증해야 해요" and over 300 shows "300자까지 인증할 수 있어요", both with a red border and counter (`danger800`). Only the trimmed text is sent; a photo-only submit sends no `content`, so the server rejects it until photos ship. Errors: `OutsidePeriod` → "공약 기간이 아니라 인증할 수 없어요.", `MethodMismatch` → "사진 인증은 아직 준비 중이에요.", `CrewEnded` → "이미 종료된 모임이라 인증할 수 없어요.", `PromiseNotFound` → close with "삭제된 공약이에요.", others → "인증 등록에 실패했어요. 다시 시도해 주세요." (offline uses the network message). The input stays on failure.
- **Verification complete:** `verificationId` and the time (`recordedAtUtc` in the device time zone) are real. Today's count, the daily target, and the achievement rates stay placeholder values until the promise detail endpoint ships.
- **Promise detail:** the cheer tab follows [cheer.md](cheer.md). The verification tab pages with `size=20` and appends on scroll, with a `green400` `CircularProgressIndicator` at the end while a page loads; a failed next page keeps the list and shows a toast. The top card, info tab, author nickname, and `isMine` stay placeholder values until the promise detail endpoint ships. The more menu (history, reminder, edit, delete) shows only when `isMine` is true, so for a server promise it stays hidden until then.
- **Delete:** choosing delete loads the preview first and opens the sheet with `promiseTitle` and `verificationCount` (`receivedCheerCount` is not used). Success shows "공약이 삭제되었어요." and goes back; the crew detail reloads on `STARTED`. Failure closes the sheet and shows "공약 삭제에 실패했어요. 다시 시도해 주세요.".
- **Verification detail:** shows the author, `authorLocalDate` as "M월 d일", the title, text, and cheers in `CrewCheerType` order. The photo section shows only when a photo exists. `VerificationNotFound` or `PromiseNotFound` closes with "삭제된 인증이에요.". Sending a cheer follows [cheer.md](cheer.md).
- **나의 인증 기록:** groups page with `size=20` and `recordSize=20`. Tapping a header expands or collapses it; expanded groups stay expanded across reloads. When the last record of an expanded group shows, the app reads the next records with the group's `nextRecordsCursor` through `GET /api/v1/promises/{promiseId}/verifications`. The header count is the server `verificationCount`. There is no scroll to the promise the screen was opened from.
- **Update:** `PromiseRepository.updatePromise` exists with its error mapping, but the edit screen keeps its placeholder until the promise detail endpoint ships, because the request needs the stored `startsOn` and the screen needs the stored values and `remainingRevisionCount`.

## Open with the server team

- Promise detail `GET /api/v1/promises/{promiseId}` deployment: it fills the promise detail screen, the verification header and completion numbers, the edit screen, and `isMine`.
- Photo verification: the create screen defaults to `TEXT` and keeps the `PHOTO` chip selectable; a `PHOTO` promise cannot be verified until the S3 upload endpoints and server PR #47 ship. Then reopen the default and send `imageId`.
- Showing only the sections for the promise's methods on the verification screen needs `verificationMethods`, which `GET /api/v1/groups/{groupId}/promises/me` does not return.
- Design check: the withdraw reason over-300 message "300자까지 입력할 수 있어요" was not in the design.
