# Home API

Owned by `domain:home` and `data:home` (`HomeRepository`, `HomeService`, `HomeRepositoryImpl`). Every endpoint here is a `GET` with `@AuthHttpClient`, so 503 and transient I/O failures are retried. IDs are 13-character TSID strings. Dates are `YYYY-MM-DD` in the member's time zone (the server's user setting, `Asia/Seoul` when unset), never the device's.

## Endpoints

Implemented (Notion `Progress` is `dev 배포`):

| Method | Path | Use | Screen |
| --- | --- | --- | --- |
| `GET` | `/api/v1/home/onboarding` | Next onboarding step | Tutorial card |
| `GET` | `/api/v1/home/today-promises` | Today's promises and tab counts | Promise list and filter tabs |
| `GET` | `/api/v1/home/today-verification` | Server today and promises that met today's goal | Today card; the base date for this week |
| `GET` | `/api/v1/home/calendar` | Daily achievement rate for a date range | Week and month calendar |
| `GET` | `/api/v1/home/average-achievements` | Average achievement rate for a date range | This week card |

### `GET /api/v1/home/onboarding`

Response `data`: `isOnboardingCompleted`, `nextOnboardingStep` (`JOIN_OR_CREATE_GROUP`, `CREATE_FIRST_PROMISE`, `MAKE_FIRST_VERIFICATION`; `null` when completed). Completion is set by the first verification and never goes back. The steps are computed on each call and also never go back. The domain maps them to `OnboardingStep` (`JOIN_OR_CREATE_CREW`, `CREATE_FIRST_PROMISE`, `MAKE_FIRST_VERIFICATION`). A completed onboarding or an unknown step becomes `null`.

### `GET /api/v1/home/today-promises`

Query `status` (`PENDING`, `COMPLETED`, omitted for all). The app always omits it. Response `data`: `totalCount`, `pendingCount`, `completedCount` (the same for any `status`), and `promises[]` with `promiseId`, `promiseTitle`, `groupId`, `groupName`, `isCompleted`, newest created promise first. `isCompleted` is `true` when today's goal is met or this week's (Monday to Sunday) target days are already reached. Errors: `400 INVALID_INPUT` for a bad `status`.

### `GET /api/v1/home/today-verification`

Response `data`: `today`, `verifiedPromiseCount` (promises whose daily target count is fully met today). A promise that is complete only because its weekly target is met is not counted, so this can differ from the 완료 tab count. Ended crews, crews the member left, and deleted promises and verifications are excluded.

### `GET /api/v1/home/calendar` and `GET /api/v1/home/average-achievements`

Query `startDate`, `endDate`: both required, inclusive, at most 31 days, and start no later than end. Errors: `400 INVALID_INPUT`.

- `calendar` returns `days[]` with `date` and `achievementRate` (0 to 100) for every day in the range, in date order. A day with no promise is 0.
- `average-achievements` returns `averageAchievementRate` (0 to 100, rounded) over the range. It replaces `weekly-achievement`, which was never deployed.

## App behavior

- **Loading:** the home tab reloads everything on every `STARTED` and cancels the previous load. `onboarding` and `today-promises` start right away. `today-verification` runs first, and then this week's `average-achievements` and the visible calendar page run in parallel, based on the server `today`. Before the server `today` arrives, the calendar and the today card use the device date.
- **Partial failure:** each section updates when its own call succeeds. A failed section keeps its previous value. One load shows at most one message:
    - If a section that had no value before this load fails (onboarding, today's promises, either card, or a visible calendar page not loaded yet), the section keeps its skeleton. An error `SnackbarState` appears with "네트워크 오류가 발생했어요." when offline, otherwise "화면을 불러오지 못했어요.". Its "다시 시도" button reloads everything.
    - Otherwise a toast appears: "네트워크 연결을 확인한 뒤 다시 시도해 주세요" offline, otherwise "잠시 후 다시 시도해 주세요". A calendar page that fails while swiping also uses this toast.
- **Skeletons:** only while a value has never loaded. The this week card draws the gray ring track with a shimmer bar for the number. The today card keeps its date, title, and mascot and shows a shimmer bar for the badge. The promise list shows skeleton rows until both onboarding and today's promises have loaded. If the first onboarding call fails, the list is shown instead of the tutorial.
- **Tutorial:** shown while onboarding is not complete, with the server step as the current step. 모임 만들기 opens `CrewCreate`. 초대 코드 입력 opens `CrewCreate(startWithInviteCode = true)` (see [crew.md](crew.md#app-behavior)). 공약 만들러 가기 opens `CrewPromiseCreate`. 인증하러 가기 switches to the `Crew` tab.
- **Promise list:** loaded once without `status` and filtered on the device by `isCompleted`. The tab counts come from the server counts. Tapping a promise opens its crew's `CrewDetail`. With no promise today, the empty state's button opens `CrewPromiseCreate`. When there are promises but the selected tab has none, a short message without a button appears instead ("인증할 공약이 없어요", "완료한 공약이 없어요").
- **This week card:** always this week (the Monday to Sunday that holds the server `today`), whatever calendar page is visible.
- **Calendar:** each day's rate becomes a level: 0, 1 to 25, 26 to 50, 51 to 75, and 76 to 100. Days after today are drawn as future. Week mode and month mode both swipe left and right. The last page is this week or this month, and the first page is the week or month 12 months before today.
    - `// TODO`: when `users/me` adds the sign-up date, the first page becomes the sign-up date.
    - Tapping the title in week mode expands to the month of the visible week. Collapsing always returns to this week.
    - The week title ("N월 M주차") counts a week in the month that holds its Thursday. A month page is an ordinary calendar grid: every week that has a day of that month (4 to 6 rows). Days from other months are dimmed and not colored, so a month page requests only its own 1st to last day.
    - The last month page is the later of today's month and the month of this week's Thursday, so today and this week are both reachable in month mode (for example on Fri 2027-01-01, whose week counts as December).
    - Each settled page requests its range with days after today cut off. A range already requested is not requested again until the next reload, and a failed range is retried the next time it shows. A reload cancels page requests still in flight and requests the visible page itself, so a stale response cannot overwrite a newer one and the page's failure counts toward the reload's single message. A page reported while the reload is still waiting for the server `today` is only remembered, and the reload requests it after `today` arrives. If that page was this week by the device date, the reload requests this week by the server date instead. A page counts as never loaded when any of its days up to today is missing.
    - Tapping a day does nothing, because no endpoint returns a day's details.
