# Crew API

The server calls a crew a **group** (`/groups`, `groupId`, `GROUP_NOT_FOUND`). The app says crew everywhere; the server name stays inside the DTOs and `GroupService` in `data:crew`, and the mapper renames once.

Owned by `domain:crew` and `data:crew`. Every endpoint here uses `@AuthHttpClient`. IDs are 13-character TSID strings. Timestamps are UTC ISO-8601 strings. Counts the server sends as `Long` become `Int` in the domain.

## Endpoints

Implemented:

| Method | Path | Use |
| --- | --- | --- |
| `GET` | `/api/v1/groups?status=&cursor=&size=` | My crews, paged |
| `POST` | `/api/v1/groups` | Create (`201 CREATED`) |
| `POST` | `/api/v1/groups/invitations` | Look up a crew by invite code |
| `POST` | `/api/v1/groups/{groupId}/members` | Join |
| `GET` | `/api/v1/groups/{groupId}` | Detail and members |
| `GET` | `/api/v1/groups/{groupId}/promises/me` | My promises in the crew |
| `GET` | `/api/v1/groups/{groupId}/promises/friends` | Friends' promises in the crew |
| `GET` | `/api/v1/groups/{groupId}/verifications` | Today's verifications |
| `GET` | `/api/v1/groups/{groupId}/invite-code` | Current invite code |
| `POST` | `/api/v1/groups/{groupId}/invite-code` | Reissue the invite code (owner only) |
| `GET` | `/api/v1/groups/{groupId}/leave-preview` | Records lost on leaving |
| `POST` | `/api/v1/groups/{groupId}/end` | End the crew (owner only) |
| `DELETE` | `/api/v1/groups/{groupId}/members/me` | Leave the crew (member only) |
| `DELETE` | `/api/v1/groups/{groupId}/members/{groupMemberId}` | Kick a member (owner only) |


### `GET /api/v1/groups?status=&cursor=&size=`

`status`: `ONGOING` (default) or `ENDED`. `cursor`: the previous `nextCursor` of the same tab; omit for the first page. `size`: 1 to 100, default 20. Ongoing crews are ordered by most recent join, ended crews by most recent end.

| Response `data` | Type | Note |
| --- | --- | --- |
| `ongoingGroupCount`, `endedGroupCount` | Long | Totals for both tabs, whatever tab or page was read |
| `groups[]` | Array | One page, see below |
| `nextCursor` | String? | `null` on the last page |

| Response `data.groups[]` | Type | Note |
| --- | --- | --- |
| `groupId`, `groupName` | String | |
| `ownerNickname` | String? | `null` when the owner has no membership |
| `currentMemberCount` | Long | Includes the owner |
| `averageAchievementRate` | Int? | 0 to 100 for ongoing, `null` for ended |
| `endedAt` | String? | `null` while ongoing |

The response also has `myPromiseCount` and `myOngoingPromiseCount`; the app does not read them yet.

Errors: `400 INVALID_INPUT` (also a cursor from another tab or from a crew the member left; the server expects a fresh read from the first page).

### `POST /api/v1/groups`

Request: `name` (1 to 15 characters after space normalization, no emoji), `capacity` (1 to 10 including the owner, default 1). Response `data`: `groupId`, `groupName` (the stored, normalized name), `inviteCode`. Duplicate names are allowed. Errors: `400 INVALID_INPUT`, `503 INVITE_CODE_GENERATION_FAILED`.

### `POST /api/v1/groups/invitations`

Request: `inviteCode` (8 letters or digits; the server trims and uppercases). Response `data`: `groupId`, `groupName`, `ownerNickname`, `maxMemberCount` (Int), `currentMemberCount` (Long), `isAlreadyJoined`, `isFull`. A full crew or one already joined still returns 200. Errors: `400 INVALID_INPUT`, `404 INVITE_CODE_NOT_FOUND` (no ongoing crew, an ended crew, or a reissued old code), `404 GROUP_NOT_FOUND`.

### `POST /api/v1/groups/{groupId}/members`

Request: `inviteCode`. Response `data`: `groupId`. Idempotent: a current member gets 200 without a new membership. The server locks the crew and checks ended, code changed, and full in that order. Errors: `400 INVALID_INPUT`, `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 INVITE_CODE_CHANGED`, `409 GROUP_CAPACITY_REACHED`. The 409s also carry `data.groupInfo`; the app does not read it (see below).

### `GET /api/v1/groups/{groupId}`

| Response `data` | Type | Note |
| --- | --- | --- |
| `groupId`, `groupName` | String | |
| `ownerNickname` | String? | |
| `maxMemberCount` | Int | |
| `currentMemberCount` | Long | |
| `averageAchievementRate` | Int? | 0 when none; `null` for an ended crew |
| `endedAt` | String? | |
| `myRole` | String | `OWNER` or `MEMBER` |
| `myGroupMemberId` | String | |
| `members[]` | Array | `groupMemberId`, `memberNickname`, `memberRole`; owner first, then join order |

Errors: `404 GROUP_NOT_FOUND` (no crew or not a current member).

### `GET /api/v1/groups/{groupId}/promises/me` and `/promises/friends`

Response `data`: `promises[]` (`promiseId`, `promiseTitle`, `authorNickname`, `weeklyTargetDays`, `dailyTargetCount`, `startsOn`, `endsOn`, `achievementRate` (`null` for an ended crew), `isEnded`; friends also `cheeredToday`), newest first, and `promiseCount` for the tab (ended promises included). `isEnded` is true once the author's today is past `endsOn` (false on the last day); the app never recomputes it from the device date. Errors: `404 GROUP_NOT_FOUND`.

### `GET /api/v1/groups/{groupId}/verifications`

Query: `cursor` (optional), `size` (1 to 100, default 20). The app always sends `size=10` and reads one page. Response `data`: `records[]` (`verificationId`, `promiseId`, `promiseTitle`, `authorNickname`, `content` (null for photo-only), `recordedAtUtc`, `authorLocalDate`), today in the caller's time zone, newest first, and `nextCursor`. Errors: `400 INVALID_INPUT`, `404 GROUP_NOT_FOUND`.

### `GET` and `POST /api/v1/groups/{groupId}/invite-code`

Response `data`: `groupId`, `inviteCode`. Any member can read; only the owner can reissue, which invalidates the old code. Errors: `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`; reissue also `403 GROUP_OWNER_ONLY`, `503 INVITE_CODE_GENERATION_FAILED`.

### `POST /api/v1/groups/{groupId}/end`, `DELETE .../members/me`, `DELETE .../members/{groupMemberId}`

- **End:** owner only. Response `data: null`. Ending again still returns 200 (the first end time is kept). Errors: `404 GROUP_NOT_FOUND`, `403 GROUP_OWNER_ONLY`.
- **Leave:** member only; deletes my promises, verifications, and cheers in the crew. Response `data: null`. Errors: `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 GROUP_OWNER_CANNOT_LEAVE`.
- **Kick:** owner only. `groupMemberId` is the membership id, not the user id. Hides the member's records in the crew and reissues the invite code. Response `data`: `groupId`, `inviteCode` (the new code; the app does not read it because the invite sheet fetches the code every time it opens). Errors: `404 GROUP_NOT_FOUND`, `403 GROUP_OWNER_ONLY`, `409 GROUP_ENDED`, `404 GROUP_MEMBER_NOT_FOUND`, `409 GROUP_OWNER_CANNOT_LEAVE`, `503 INVITE_CODE_GENERATION_FAILED`.

### `GET /api/v1/groups/{groupId}/leave-preview`

Response `data`: `groupName`, `promiseCount`, `verificationCount`, `receivedCheerCount`, `sentCheerCount` (all Long). Errors: `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 GROUP_OWNER_CANNOT_LEAVE`.

## App behavior

- **Error mapping:** `CrewExceptionMapper.kt` in `data:crew` is the only place that reads these codes: `GROUP_NOT_FOUND` → `NotFound`, `GROUP_ENDED` → `Ended`, `INVITE_CODE_NOT_FOUND` → `InviteCodeNotFound`, `INVITE_CODE_CHANGED` → `InviteCodeChanged`, `GROUP_CAPACITY_REACHED` → `CapacityReached`, `GROUP_MEMBER_NOT_FOUND` → `MemberNotFound`. Other codes stay `ProovException.Api`.
- **Freshness:** no cache. The crew tab, detail, and member screens reload every time they reach `STARTED`; a failed reload keeps what is on screen.
- **Crew tab:** loads the first page of `ONGOING` and `ENDED` in parallel and switches tabs without a new request. If either fails, a toast shows and the old lists stay. The tab counts are the server totals (`ongoingGroupCount`, `endedGroupCount`), updated from every page. Scrolling near the end of the selected tab reads its next page with `CursorPager` (size 20) and shows the `CrewLoadingFooter`; a failed next page keeps the list and the cursor and shows a toast, including a stale-cursor `INVALID_INPUT`; the next `STARTED` reload starts from the first page again. Each tab keeps its own scroll position. Reading every page for the promise create picker stops if the server repeats the same `nextCursor`. An ongoing card reads "○○○ 외 N명" (`currentMemberCount - 1`); the owner alone shows only the nickname; a missing owner shows "N명 참여 중". An ended card reads "M월 d일에 종료됐어요." in the device time zone, with the year added when it is not this year. Ended cards cannot be opened until the ended-crew detail is designed.
- **Create:** sends `name` and `capacity` only. The picked photo stays on the device and only the completion screen shows it, until the photo upload API ships. The completion screen uses the response `groupName` and `inviteCode`; with no picked photo it shows the default green mascot (`img_mascot_image_picker`) in the mascot's head. Its copy and share buttons are handled by `CrewCreateRoute` (share opens the system share sheet with `crew_invite_share_text`). "나의 첫 공약 만들기" replaces the completion screen with `CrewPromiseCreate(crewId)`, so back never returns to it.
- **Invite code dialog:** `CrewCreate(startWithInviteCode = true)` (the home tutorial "초대 코드 입력" and the `+` menu "초대 코드로 입장") opens the create screen with the dialog already shown; until the user picks "모임 만들기" on the preview, dismissing the dialog or leaving the preview goes back to the previous screen instead of the create form. The dialog looks the code up with the confirm button disabled while loading. `INVITE_CODE_NOT_FOUND` or `GROUP_NOT_FOUND` keeps the dialog open with "초대코드가 올바르지 않아요." until the code changes; other failures show a toast.
- **Invite preview:** `isAlreadyJoined` wins over `isFull`. Join failures stay on the preview, disable "입장하기", and show a red reason (`danger600`) with a gray guide (`n500`): `GROUP_CAPACITY_REACHED` → full, `INVITE_CODE_CHANGED` → code changed (no create button), `GROUP_ENDED` or `GROUP_NOT_FOUND` → deleted. The card is not refreshed from `data.groupInfo`. "Already joined" keeps "입장하기" enabled and still calls the join endpoint. Tapping the code box reopens the dialog with the current code filled in. Success replaces the screen with `CrewDetail` (`Navigator.replace`).
- **Detail:** loads detail, both promise lists, and today's verifications in parallel. Only my promise cards open the promise detail; a friend's card is not clickable (only its cheer button works), because the promise detail endpoint is author-only. A detail failure keeps the screen and shows a toast; a list failure keeps that section. Today's verifications show only records with a photo, because the card has no text layout; until the server sends photos the row stays empty. A friend promise with `cheeredToday` shows the disabled "이미 응원을 보냈어요." button; sending a cheer follows [cheer.md](cheer.md). The promise card frequency is inferred from `weeklyTargetDays` and `dailyTargetCount` (7 days is daily).
- **Ended promises:** a promise with `isEnded` is drawn as the ended card (`n200` background, title18 in `n600`, the frequency line, and a "종료된 공약" chip with an `n70` background and label14) with no rate, progress bar, or button. My ended promise still opens the promise detail; a friend's does not. Order stays the server order.
- **진행 중인 공약만:** a `ProovCheckbox` row 12dp below the promise tabs (6dp between the box and the caption12 text). One checkbox applies to both tabs, starts off, and resets when the screen goes away. Checked, both tabs hide ended promises; the tab counts stay the server `promiseCount`. If nothing is left, the usual empty state shows.
- **End and leave:** confirming closes the dialog or sheet and sends the request; a second confirm while it runs is ignored and `POST`/`DELETE` are never retried. Success returns to the crew tab with no message; the crew tab reloads on `STARTED`. Failure stays on the detail: end (any code, including an unexpected `Ended`) → "모임 종료에 실패했어요. 다시 시도해 주세요.", leave `Ended` → "이미 종료된 모임이라 나갈 수 없어요.", other leave failures → "모임 나가기에 실패했어요. 다시 시도해 주세요." (offline uses the network message for both). `NotFound` closes as not a member.
- **Kick:** the dialog says the member's records in the crew are deleted and that kicking also changes the crew invite code (the server reissues it, so the kicked member cannot rejoin with the old code and everyone invites with the new one). Confirming closes the dialog and sends the request. Another member can be kicked while an earlier kick is still running; confirming the same member again only closes the dialog. Success removes the member and shows "내보내기가 완료되었어요.". `MemberNotFound` also removes the member and shows "이미 모임을 나간 멤버예요."; `Ended` → "이미 종료된 모임이라 내보낼 수 없어요."; `NotFound` closes as not a member; others → "멤버 내보내기에 실패했어요. 다시 시도해 주세요." (offline uses the network message). The list stays on other failures.
- **Roles:** the owner sees "모임 종료하기" and never "모임 나가기" (the server rejects owner leave); a member sees the opposite.
- **Not a member:** `GROUP_NOT_FOUND` from any detail, member, or sheet call shows the Info snackbar "모임에 더 이상 참여하고 있지 않아요." and closes the screen.
- **Invite sheet:** fetches the code every time it opens and opens after it arrives. `GROUP_ENDED` shows "이미 종료된 모임이라 초대할 수 없어요." Only the owner sees "초대코드 재발급" under the code (placeholder `ic_refresh` until the design icon arrives); it asks for confirmation first because the old code stops working. Success swaps the code in the open sheet and shows "새 초대 코드를 발급했어요." inside the sheet; `GROUP_ENDED`, offline, and other failures keep the code and show their message inside the sheet (the modal sheet hides the global toast); `GROUP_NOT_FOUND` closes the screen. A result that arrives after the sheet closed is dropped.
- **Copy invite code:** copies with `rememberTextCopier`. Android 13 and later show the system clipboard notice, so the app shows "초대 코드를 복사했어요." only on Android 12 and earlier and on iOS (`TextCopier.showsSystemFeedback`). The completion screen uses the global toast; the invite sheet draws its own `ProovToast`, because the modal sheet covers the global toast.
- **Leave sheet:** opens after the leave preview arrives and shows `promiseCount`, `verificationCount`, and `receivedCheerCount`. `sentCheerCount` is not used.

## Open with the server team

- Photos (`coverImage`, `coverImageId`, `members[].profileImage`, `records[].image`) arrive with server PR #51; not on dev yet.
- Design check: the end, leave, and kick failure messages ("모임 종료에 실패했어요. 다시 시도해 주세요.", "이미 종료된 모임이라 나갈 수 없어요.", "모임 나가기에 실패했어요. 다시 시도해 주세요.", "이미 모임을 나간 멤버예요.", "이미 종료된 모임이라 내보낼 수 없어요.", "멤버 내보내기에 실패했어요. 다시 시도해 주세요.") are not in the design.
