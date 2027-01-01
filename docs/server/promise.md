# Promise and Verification API

Owned by `domain:promise` and `data:promise`. Every endpoint here uses `@AuthHttpClient`. IDs are 13-character TSID strings. Calendar dates (`startsOn`, `endsOn`, `authorLocalDate`) are `YYYY-MM-DD` and become `LocalDate`; `recordedAtUtc` is a UTC instant shown in the viewer's device time zone. Counts the server sends as `Long` become `Int` in the domain. The server calls a crew a group; the DTOs keep `groupId`/`groupName` and the mapper renames them.

## Endpoints

Implemented:

| Method | Path | Use | Screen |
| --- | --- | --- | --- |
| `POST` | `/api/v1/promises` | Create (`201 CREATED`) | Promise create |
| `GET` | `/api/v1/promises/{promiseId}` | Author-only settings and this week's progress | Promise detail info tab and more sheet, edit, verification |
| `GET` | `/api/v1/promises/{promiseId}/summary` | Top card summary | Promise detail top card, edit, verification header |
| `PUT` | `/api/v1/promises/{promiseId}` | Update | Promise edit |
| `GET` | `/api/v1/promises/{promiseId}/deletion-preview` | Records lost on delete | Promise detail delete sheet |
| `DELETE` | `/api/v1/promises/{promiseId}` | Delete (`data: null`) | Promise detail |
| `POST` | `/api/v1/promises/{promiseId}/verifications` | Register a verification (`201 CREATED`) | Verification |
| `GET` | `/api/v1/promises/{promiseId}/verifications` | A promise's verifications | Promise detail tab, history group paging |
| `GET` | `/api/v1/verifications/{verificationId}` | Verification detail | Verification detail |
| `GET` | `/api/v1/users/me/verifications` | My verifications grouped by promise | 나의 인증 기록 (`CrewPromiseHistory`) |

Not implemented yet: the S3 photo upload endpoints (not on dev). Cheer endpoints are in [cheer.md](cheer.md).

### `POST /api/v1/promises` and `PUT /api/v1/promises/{promiseId}`

Request: `groupId` (create only), `title` (1 to 15 characters after space normalization, no emoji), `weeklyTargetDays` (1 to 7; 7 is daily), `dailyTargetCount` (1 to 10), `startsOn`, `endsOn`, `verificationMethods` (`TEXT`, `PHOTO`, one or more, no duplicates). The app sends a daily promise as 7 days and a weekly promise as 1 per day.

Response `data`: `promiseId`, `groupId`, `groupName`, `promiseTitle`, `verificationMethods`, `weeklyTargetDays`, `dailyTargetCount`, `startsOn`, `endsOn`, `revisionCount`, `remainingRevisionCount`. Unknown verification methods are dropped.

Create rules: a past start date or one more than 30 days ahead is rejected; daily promises last 3 to 84 days and weekly ones 7 to 84; when the first week has fewer days left than the weekly target, the server moves both dates to the next Monday. Update rules: `startsOn` must be the stored value; `endsOn` stays within 84 days of it and cannot move before today; at most three distinct revisions.

Errors: `400 INVALID_INPUT`, `400 PROMISE_TARGET_INVALID`, `400 PROMISE_PERIOD_INVALID`, `400 PROMISE_START_DATE_INVALID` (create), `400 PROMISE_START_DATE_IMMUTABLE` and `400 PROMISE_END_DATE_PASSED` (update), `403 FORBIDDEN`, `404 PROMISE_NOT_FOUND`, `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 PROMISE_REVISION_LIMIT` (update).

### `GET /api/v1/promises/{promiseId}`

Only the author can read it. Response `data`: `verificationMethods`, `weeklyTargetDays`, `dailyTargetCount`, `startsOn`, `endsOn`, `thisWeekAchievedDays` (days this Monday-to-Sunday week that met the daily target, at most `weeklyTargetDays`), `todayVerificationCount` (Long; today in the author's time zone). An ended promise returns the same fields. Errors: `403 FORBIDDEN` (another member), `404 PROMISE_NOT_FOUND`.

### `GET /api/v1/promises/{promiseId}/summary`

Any current member of the crew can read it. Response `data`: `promiseTitle`, `groupId`, `groupName`, `isMine`, `endsOn`, `isEnded` (true from the day after `endsOn`, in the author's time zone), `progress` (`null` when ended: `achievementRate` (Int?, `null` for an ended crew), `verificationCount`, `currentStreakDays`, `targetVerificationCount`), `remainingRevisionCount` (Int?, author only). Errors: `404 PROMISE_NOT_FOUND`.

### `GET .../deletion-preview` and `DELETE /api/v1/promises/{promiseId}`

Preview `data`: `promiseTitle`, `verificationCount`, `receivedCheerCount`. Delete returns `data: null`; the promise, its verifications, and cheers are soft-deleted together. Errors: `403 FORBIDDEN` (not the author), `404 PROMISE_NOT_FOUND`, `404 GROUP_NOT_FOUND`.

### `POST /api/v1/promises/{promiseId}/verifications`

Request: `content` (trimmed, 15 to 300 code points) and `imageId` (server PR #47, not on dev yet; the app's request field is still named `photoId` and never sent), each only for the chosen method. The app does not send a time; the server records the request time. Response `data`: `verificationId`, `promiseId`, `recordedAtUtc`, `authorLocalDate`, `todayVerificationCount` (Long, including this one), `dailyTargetCount`, `previousAchievementRate`, `achievementRate` (can equal the previous one when the verification goes past the daily or weekly target).

On develop the server accepts only promises whose only method is `TEXT`; any promise that includes `PHOTO` gets `VERIFICATION_METHOD_MISMATCH`. Errors: `400 INVALID_INPUT`, `400 VERIFICATION_METHOD_MISMATCH`, `403 FORBIDDEN`, `404 PROMISE_NOT_FOUND`, `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 VERIFICATION_OUTSIDE_PROMISE_PERIOD`; with photos also `404 IMAGE_NOT_FOUND`, `409 IMAGE_NOT_UPLOADED`, `409 IMAGE_ALREADY_ATTACHED`.

### `GET /api/v1/promises/{promiseId}/verifications`

Query: `cursor` (a previous `nextCursor` or a group's `nextRecordsCursor`), `size` (1 to 100, default 20). Response `data`: `authorNickname`, `isMine`, `verificationCount` (Long, whole promise, any page), `records[]` (`verificationId`, `content` (null for photo-only), `image` (PR #47, not on dev yet), `recordedAtUtc`, `authorLocalDate`, `cheers[]` of `{cheerType, count}`), newest first, and `nextCursor`. Errors: `400 INVALID_INPUT`, `404 PROMISE_NOT_FOUND`.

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
- **Create:** `CrewPromiseCreate(crewId)` with a crew (from the crew detail or the crew create completion screen) opens STEP2 with that crew already chosen; back goes to STEP1 with it still selected. Without one it starts at STEP1. STEP1 lists every `ONGOING` crew from `GET /api/v1/groups`, reading all pages with `size=100` (`CrewRepository.getCrews`). The start button recomputes the period for today, then sends the request; a second tap while it runs is ignored. The completion card uses the response title, crew name, and dates. The period-changed snackbar shows when the saved dates differ from the period on screen (a date change or the server's first-week shift). `PROMISE_START_DATE_INVALID` recomputes today and retries once; a second rejection shows a toast. `GROUP_ENDED`, `GROUP_NOT_FOUND`, and `403` close as not a member. The reminder stays on the device and is not sent.
- **Verification input:** opening the screen loads `/summary` (promise and crew names) and `/promises/{promiseId}` (today's count, the daily target, and the methods) in parallel, once; coming back from the camera or album does not reload, so the sections never change mid-entry. Until the detail arrives no input section shows and the button is off. Then only the sections for the promise's methods show, and every visible section must be filled: `TEXT` needs text, `PHOTO` needs a photo, both need both. If the detail fails, or none of its methods is one the app knows, both sections show and either one is enough; a failed load also shows a toast. A hidden section never blocks the button. `PromiseNotFound` and `NotMember` close the screen. Text, once started, must be 15 to 300 code points after trimming. Input is never truncated: under 15 shows "15자 이상 인증해야 해요" and over 300 shows "300자까지 인증할 수 있어요", both with a red border and counter (`danger800`). Only the trimmed text is sent, and only when the text section is visible; a photo-only submit sends no `content`, so the server rejects it until photos ship. Errors: `OutsidePeriod` → "공약 기간이 아니라 인증할 수 없어요.", `MethodMismatch` → "사진 인증은 아직 준비 중이에요.", `CrewEnded` → "이미 종료된 모임이라 인증할 수 없어요.", `PromiseNotFound` → close with "삭제된 공약이에요.", others → "인증 등록에 실패했어요. 다시 시도해 주세요." (offline uses the network message). The input stays on failure.
- **Verification complete:** every value comes from the register response: `verificationId`, the time (`recordedAtUtc` in the device time zone), `todayVerificationCount` of `dailyTargetCount`, and `previousAchievementRate` to `achievementRate`. "내 인증 보러 가기" closes the verification screen and opens the verification detail. "모임에서 보기" closes it and opens the crew detail of the route's `crewId` (`navigateToCrewDetail`); the navigator moves an existing crew detail to the top instead of stacking a second one, so its selected tab is kept.
- **Promise detail:** opens only for my own promises (a friend's card in the crew detail is not clickable), because `/promises/{promiseId}` is author-only. Every `STARTED` reloads `/summary` and `/promises/{promiseId}` in parallel; each part keeps its last value when a reload fails, and one load shows at most one message (`PromiseNotFound` closes with "삭제된 공약이에요.", `NotMember` closes as not a member, others are a toast).
    - Top card: from `/summary`. Before it ever arrives, the card frame stays and the name, rate, progress bar, and three stat values are `proovShimmer` skeletons. An ended promise (`isEnded`) shows the shared ended card instead, decided by `isEnded`, not by a missing `progress` (`CrewEndedCard`: promise title, "M월 d일에 종료됐어요." from `endsOn`, the year added when it is not this year, and the 종료 badge). A `null` `achievementRate` is drawn as 0.
    - Info tab: from `/promises/{promiseId}`. Before it arrives, the tab shows `ProovLoadingIndicator` in the middle, like the cheer tab. 현재 상태 reads "주 N일 중 M일 달성" (`weeklyTargetDays`, `thisWeekAchievedDays`) for every promise. The reminder comes from the device store, not the server.
    - Verification tab: author nickname and the tab count come from the list response (`authorNickname`, `verificationCount`). It pages with `size=20` and appends on scroll, with `ProovLoadingIndicator` (`CrewLoadingFooter`) at the end while a page loads; a failed next page keeps the list and shows a toast. The cheer tab follows [cheer.md](cheer.md).
    - The more menu (history, reminder, edit, delete) opens only when `isMine` and the info tab values have arrived.
- **Delete:** choosing delete loads the preview first (under `ProovLoadingOverlay`) and opens the sheet with `promiseTitle` and `verificationCount` (`receivedCheerCount` is not used). Confirming closes the sheet first, because the overlay cannot cover a sheet window, and sends the delete under the overlay. Success shows "공약이 삭제되었어요." and goes back, keeping the overlay until the screen leaves; the crew detail reloads on `STARTED`. Failure removes the overlay and shows "공약 삭제에 실패했어요. 다시 시도해 주세요.".
- **Verification detail:** shows the author, `authorLocalDate` as "M월 d일", the title, text, and cheers in `CrewCheerType` order. The photo section shows only when a photo exists. `VerificationNotFound` or `PromiseNotFound` closes with "삭제된 인증이에요.". Sending a cheer follows [cheer.md](cheer.md).
- **나의 인증 기록:** groups page with `size=20` and `recordSize=20`. Tapping a header expands or collapses it; expanded groups stay expanded across reloads. When the last record of an expanded group shows, the app reads the next records with the group's `nextRecordsCursor` through `GET /api/v1/promises/{promiseId}/verifications`. The header count is the server `verificationCount`. There is no scroll to the promise the screen was opened from.
- **Update:** the edit screen loads `/summary` (title, `remainingRevisionCount`) and `/promises/{promiseId}` (settings) once when it opens and shows `ProovLoadingIndicator` until both arrive; it does not reload, so the input being edited is never overwritten. If either fails it closes (`PromiseNotFound` with "삭제된 공약이에요.", `NotMember` as not a member, offline with the network message, others with "공약 수정에 실패했어요. 다시 시도해 주세요.").
    - The start date is the stored `startsOn` and never moves (`CrewPromiseInputUiModel.fixedStart`). A period card means "N weeks from the stored start" (`endsOn = startsOn + 7N - 1`); a card whose end is before today is disabled, except the card that ends on the stored `endsOn`, which can always be sent again. On open, the card matching the stored period is selected, otherwise CUSTOM holds the stored period. CUSTOM with no picked dates also falls back to the stored period, never to 4 weeks. Only the length rules apply (daily 3 days, weekly 7 days, at most 84 days); the create screen's start-date range check does not.
    - The save button is on only while loaded, not saving, the input is valid, and `remainingCount > 0`. Success saves the reminder on the device and closes; the detail reloads on `STARTED`. Failure keeps the input: `RevisionLimit` → "이 공약은 더 이상 고칠 수 없어요." and the count drops to 0, `EndDatePassed` → "종료일이 지났어요. 기간을 다시 골라 주세요.", `CrewEnded` → "이미 종료된 모임이라 공약을 고칠 수 없어요.", `PromiseNotFound` and `NotMember` close, others → "공약 수정에 실패했어요. 다시 시도해 주세요." (offline uses the network message).

## Open with the server team

- Photo verification: the create screen defaults to `TEXT` and keeps the `PHOTO` chip selectable; a `PHOTO` promise cannot be verified until the S3 upload endpoints and server PR #47 ship. Then reopen the default and send `imageId`.
- Design check: the withdraw reason over-300 message "300자까지 입력할 수 있어요" was not in the design.
- Design check: the edit error messages ("이 공약은 더 이상 고칠 수 없어요.", "종료일이 지났어요. 기간을 다시 골라 주세요.", "이미 종료된 모임이라 공약을 고칠 수 없어요.", "공약 수정에 실패했어요. 다시 시도해 주세요.") and the "주 N일 중 M일 달성" wording are not in the design. The Notion screenshot reads "주 3일 중 1회 달성"; the app uses 일 because the value counts days.
