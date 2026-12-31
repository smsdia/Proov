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

Not implemented yet: leave (`DELETE .../members/me`), kick (`DELETE .../members/{groupMemberId}`), end (`POST .../end`). Their UI stays with a `TODO`.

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

Response `data`: `promises[]` (`promiseId`, `promiseTitle`, `authorNickname`, `weeklyTargetDays`, `dailyTargetCount`, `startsOn`, `endsOn`, `achievementRate` (`null` for an ended crew), `isEnded`; friends also `cheeredToday`), newest first, and `promiseCount` for the tab. The app does not read `isEnded` yet. Errors: `404 GROUP_NOT_FOUND`.

### `GET /api/v1/groups/{groupId}/verifications`

Query: `cursor` (optional), `size` (1 to 100, default 20). The app always sends `size=10` and reads one page. Response `data`: `records[]` (`verificationId`, `promiseId`, `promiseTitle`, `authorNickname`, `content` (null for photo-only), `recordedAtUtc`, `authorLocalDate`), today in the caller's time zone, newest first, and `nextCursor`. Errors: `400 INVALID_INPUT`, `404 GROUP_NOT_FOUND`.

### `GET` and `POST /api/v1/groups/{groupId}/invite-code`

Response `data`: `groupId`, `inviteCode`. Any member can read; only the owner can reissue, which invalidates the old code. Errors: `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`; reissue also `403 GROUP_OWNER_ONLY`, `503 INVITE_CODE_GENERATION_FAILED`.

### `GET /api/v1/groups/{groupId}/leave-preview`

Response `data`: `groupName`, `promiseCount`, `verificationCount`, `receivedCheerCount`, `sentCheerCount` (all Long). Errors: `404 GROUP_NOT_FOUND`, `409 GROUP_ENDED`, `409 GROUP_OWNER_CANNOT_LEAVE`.

## App behavior

- **Error mapping:** `CrewExceptionMapper.kt` in `data:crew` is the only place that reads these codes: `GROUP_NOT_FOUND` → `NotFound`, `GROUP_ENDED` → `Ended`, `INVITE_CODE_NOT_FOUND` → `InviteCodeNotFound`, `INVITE_CODE_CHANGED` → `InviteCodeChanged`, `GROUP_CAPACITY_REACHED` → `CapacityReached`. Other codes stay `ProovException.Api`.
- **Freshness:** no cache. The crew tab, detail, and member screens reload every time they reach `STARTED`; a failed reload keeps what is on screen.
- **Crew tab:** loads the first page of `ONGOING` and `ENDED` in parallel and switches tabs without a new request. If either fails, a toast shows and the old lists stay. The tab counts are the server totals (`ongoingGroupCount`, `endedGroupCount`), updated from every page. Scrolling near the end of the selected tab reads its next page with `CursorPager` (size 20) and shows the `CrewLoadingFooter`; a failed next page keeps the list and the cursor and shows a toast, including a stale-cursor `INVALID_INPUT`; the next `STARTED` reload starts from the first page again. Each tab keeps its own scroll position. Reading every page for the promise create picker stops if the server repeats the same `nextCursor`. An ongoing card reads "○○○ 외 N명" (`currentMemberCount - 1`); the owner alone shows only the nickname; a missing owner shows "N명 참여 중". An ended card reads "M월 d일에 종료됐어요." in the device time zone, with the year added when it is not this year. Ended cards cannot be opened until the ended-crew detail is designed.
- **Create:** sends `name` and `capacity` only. The picked photo stays on the device and only the completion screen shows it, until the photo upload API ships. The completion screen uses the response `groupName` and `inviteCode`.
- **Invite code dialog:** `CrewCreate(startWithInviteCode = true)` (the home tutorial "초대 코드 입력") opens the create screen with the dialog already shown; until the user picks "모임 만들기" on the preview, dismissing the dialog or leaving the preview goes back to the previous screen instead of the create form. The dialog looks the code up with the confirm button disabled while loading. `INVITE_CODE_NOT_FOUND` or `GROUP_NOT_FOUND` keeps the dialog open with "초대코드가 올바르지 않아요." until the code changes; other failures show a toast.
- **Invite preview:** `isAlreadyJoined` wins over `isFull`. Join failures stay on the preview, disable "입장하기", and show a red reason (`danger600`) with a gray guide (`n500`): `GROUP_CAPACITY_REACHED` → full, `INVITE_CODE_CHANGED` → code changed (no create button), `GROUP_ENDED` or `GROUP_NOT_FOUND` → deleted. The card is not refreshed from `data.groupInfo`. "Already joined" keeps "입장하기" enabled and still calls the join endpoint. Tapping the code box reopens the dialog with the current code filled in. Success replaces the screen with `CrewDetail` (`Navigator.replace`).
- **Detail:** loads detail, both promise lists, and today's verifications in parallel. Only my promise cards open the promise detail; a friend's card is not clickable (only its cheer button works), because the promise detail endpoint is author-only. A detail failure keeps the screen and shows a toast; a list failure keeps that section. Today's verifications are empty cards until the server sends photos. A friend promise with `cheeredToday` shows the disabled "이미 응원을 보냈어요." button; sending a cheer follows [cheer.md](cheer.md). The promise card frequency is inferred from `weeklyTargetDays` and `dailyTargetCount` (7 days is daily).
- **Roles:** the owner sees "모임 종료하기" and never "모임 나가기" (the server rejects owner leave); a member sees the opposite.
- **Not a member:** `GROUP_NOT_FOUND` from any detail, member, or sheet call shows the Info snackbar "모임에 더 이상 참여하고 있지 않아요." and closes the screen.
- **Invite sheet:** fetches the code every time it opens and opens after it arrives. `GROUP_ENDED` shows "이미 종료된 모임이라 초대할 수 없어요." Reissue exists in the repository with no UI until it is designed.
- **Copy invite code:** copies with `rememberTextCopier`. Android 13 and later show the system clipboard notice, so the app shows "초대 코드를 복사했어요." only on Android 12 and earlier and on iOS (`TextCopier.showsSystemFeedback`). The completion screen uses the global toast; the invite sheet draws its own `ProovToast`, because the modal sheet covers the global toast.
- **Leave sheet:** opens after the leave preview arrives and shows `promiseCount`, `verificationCount`, and `receivedCheerCount`. `sentCheerCount` is not used.

## Open with the server team

- Photos (`coverImage`, `coverImageId`, `members[].profileImage`, `records[].image`) arrive with server PR #51; not on dev yet.
