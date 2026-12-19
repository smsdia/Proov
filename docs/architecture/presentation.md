# Presentation

Rules for screens in `presentation:<x>:impl`. Navigation is in [navigation](navigation.md); Compose style is in [compose](../conventions/compose.md).

## Route and Screen

| Piece | Visibility | Responsibility |
| --- | --- | --- |
| `XxxRoute` | `internal` | Gets the ViewModel with `metroViewModel()`, collects `UiState` and side effects, and passes only callbacks to navigation. The destination is decided by `xxxEntry` |
| `XxxScreen` | `private` | Receives `uiState` and lambdas. Never takes a ViewModel, so previews and tests need no ViewModel |

- Every `XxxScreen` has a `@Preview` wrapped in `ProovTheme`.
- Exception: a screen that an `XxxRoute` shows by switching on its own `UiState`, not by navigation, and that has no business logic or side effect of its own, may be `internal` and called directly from that route. It still receives only values and lambdas. Example: `CrewCompleteScreen` and `CrewInvitePreviewScreen` inside `CrewCreateRoute`.

| Don't | Do |
| --- | --- |
| `private fun HomeScreen(viewModel: HomeViewModel)` | `private fun HomeScreen(uiState: HomeUiState, onRefresh: () -> Unit)` |

## Actions

A user input that the screen sends to the ViewModel is an action. Direction matters: `XxxAction` goes UI to ViewModel, `XxxSideEffect` goes ViewModel to UI.

- Up to 3 actions: one lambda per action (`onRefresh`, `onItemClick`).
- 4 or more: define `sealed interface XxxAction` and pass one `onAction: (XxxAction) -> Unit` to the screen.
- `XxxRoute` receives the action and branches with `when`: call a ViewModel function, or call a navigation callback for an action that only navigates.
- Do not use an `Actions` interface with an anonymous `object` implementation. It hides which callbacks a child reads, and captured lambdas go stale when they are not remember keys.

| Don't | Do |
| --- | --- |
| `MyPageScreen(actions = object : MyPageActions { ... })` built in `remember` | `MyPageScreen(uiState = uiState, onAction = onAction)` with `sealed interface MyPageAction { data object TermsClick : MyPageAction; data object LogoutClick : MyPageAction }` |

## Contract file

Each screen has one `XxxContract.kt` that holds its top-level types: `XxxUiState`, `XxxSideEffect`, and `XxxAction` when the screen has one. Do not nest them in a wrapper object. If the file grows, split the file and keep the type names.

When `XxxUiState` is the only type (no side effect, and actions are lambdas), keep the name `XxxContract.kt` and add `@file:Suppress("ktlint:standard:filename")`, because ktlint otherwise requires a single-class file to be named after the class.

| Don't | Do |
| --- | --- |
| `object HomeContract { data class UiState(...); sealed interface SideEffect }` | `data class HomeUiState(...)` and `sealed interface HomeSideEffect` as separate top-level types in `HomeContract.kt` |

## UiState

- A ViewModel exposes one `UiState` as `StateFlow`.
- Name the private mutable flow `uiStateFlow`, not `_uiState`. `UiState` is `internal`, so the exposed `uiState` cannot be public, and ktlint's `backing-property-naming` allows the `_` prefix only when the matching property is public.
- Dialog and sheet visibility follows the boundary in [ScreenState](#screenstate-ui-only-state). Keep it in `UiState` only when the ViewModel opens or closes it.
- Lists in `UiState` use `ImmutableList` so the screen can skip recomposition (see [compose-performance](../conventions/compose-performance.md)).
- Business state that must survive configuration change or process death belongs in `UiState`, not in `ScreenState`. UI-only input that must survive it (mainly form fields) follows the saving rule in [ScreenState](#screenstate-ui-only-state).
- Name an image source by where it comes from: `xxxUri` for a local resource the app reads itself (photo picker, file), `xxxUrl` for one the server provides. An image that is uploaded and then returned by the server becomes `xxxUrl` at that point.
- Name a user's display name `nickname` (`nextLeaderNickname` when a role qualifies it), never `userName`, `profileName`, or `memberName`. Keep `name` only for values that are not a person (crew name) and for shared code that takes both, such as `CrewInfoItem(name = ...)` and the `NameValidation` rule in `core:common`.

## Side effects

- One-off events (toast, navigation, snackbar) are `XxxSideEffect`, sent through a `Channel(BUFFERED)` and exposed with `receiveAsFlow()`. Never keep them in `UiState`.
- Screens collect side effects only while `STARTED` and call `LocalGlobalUiEventTrigger.current` for app-wide UI events (see `core:trigger` in [modularization](modularization.md)).

## ScreenState (UI-only state)

- Default: use `remember` / `rememberSaveable` in `Route` or `Screen` for one or two variables without logic.
- Create `XxxScreenState` with `rememberXxxScreenState()` when three or more UI-only variables belong together, or when UI logic (scroll, focus, `derivedStateOf`) makes the composable hard to read.
- Mark the class `@Stable` and keep values in Compose `State`. Whether the annotation is required is decided by measurement ([compose-performance](../conventions/compose-performance.md)).
- Name it `XxxScreenState`, the `XxxState` form that Compose itself uses (`LazyListState`, `ScaffoldState`) with `Screen` to separate it from `XxxUiState`. Do not name it `XxxUiState` or `UiStateHolder`; both are confused with `UiState`.
- Expose values as `var x by mutableStateOf(...)` with `private set`, and change them only through functions (`openInviteSheet()`, `closeInviteSheet()`), so the screen cannot write them directly.

Where a state lives:

| Place | Rule | Example |
| --- | --- | --- |
| `ScreenState` | The user only taps to open or close it, and the ViewModel has no reason to change it | Invite sheet, end dialog, leave sheet, more menu, leave confirm checkbox |
| `UiState` | It opens from an async result, it carries business data when it opens, or the ViewModel must test it | Cheer sheet (`cheerTargetPromise`, `selectedCheerType`) |

Surviving rotation: `remember` loses the value when the activity is recreated. Dialog and menu visibility may be lost. Input the user has typed (form fields) must not be lost.

- Keep the input in a `@Serializable` value and hold it with `rememberSerializable { mutableStateOf(...) }` (`androidx.compose.runtime.saveable`). It needs no `Saver`; the serializer is found from the type.
- Use `rememberSaveable` only for a primitive or a type with no `@Serializable`.
- The module needs the `proov.kmp.serialization` convention plugin.
- Put only small values in it. Large data goes to the ViewModel or storage.

## ViewModel

- A ViewModel calls `Repository` interfaces or UseCases from `domain:<feature>`. It never uses `data:*`, Ktor, or storage directly.
- Turn a failed `Result` into `UiState` or a side effect with `when` on `ProovException` ([error-handling](error-handling.md)).
- User-visible text is not built in the ViewModel. Send a `StringResource` or an error type and let the UI resolve it ([resources](../conventions/resources.md)).

## Fake data

Placeholder data used before the server is connected lives in the UiModel's `companion object` as `fakes()`, not in the ViewModel. Previews, the ViewModel, and tests then share one source, and removing it at server integration is a single deletion.

- Mark it with `// TODO: 서버 연동 시 … 제거` and a KDoc that says it is temporary.
- If the data depends on the current time, take `now: Instant` as a parameter instead of calling `Clock.System.now()` inside, so previews and tests get deterministic values.
- Keep it in `commonMain`, because previews live there. Do not put it in `commonTest`.

| Don't | Do |
| --- | --- |
| `private val TestCrews = listOf(...)` at the top of `HomeViewModel.kt`, and a second hand-built copy in a `@Preview` | `HomeCrewUiModel.fakes()` used by the ViewModel and the preview |
