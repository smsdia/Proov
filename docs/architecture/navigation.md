# Navigation

## Approach

Navigation 3 (JetBrains `navigation3-ui`). Routes are `@Serializable` objects or classes that implement `NavKey`. Screens register with `entry<Route> { }` in `EntryProviderScope`, and `NavDisplay` in `app:shared` draws them.

Navigation 3 was chosen because it uses the same model on Android and iOS and allows size-based layout (`SceneStrategy`) later.

## Core types (`core:navigation`)

| Type | Role |
| --- | --- |
| `Route : NavKey` | Marker for every route |
| `MainRouteTab : Route` | Marker for top-level routes shown in the bottom tab bar |
| `NavigationState` | Holds tab order (`topLevelStack`) and per-tab back stacks (`subStacks`). `rememberNavigationState` restores it after process death |
| `Navigator` | The only entry point for moving between screens. Provides `navigate(key)`, `replace(key)`, and `goBack()` |

## Module structure

Each feature with a key has `presentation:<x>:api` and `presentation:<x>:impl`. Dependency rules are in [modularization](modularization.md#dependency-rules).

| Module | Content |
| --- | --- |
| `api` | `NavKey` implementations, `Navigator` extension functions, and the module's `<Feature>NavSerializersModule` only |
| `impl` | Screens, ViewModel, `xxxEntry(navigator)` extension. |

- To go to another feature, call `navigator.navigate(key)` with a key from that feature's `api`. The extension that builds the key (`Navigator.navigateToXxx(id)`) lives in that `api`.

## Rules

- Navigation decisions are made only inside `xxxEntry`. A screen (`XxxRoute`) only receives callbacks.
- Each `impl` module exposes one public `xxxEntries(navigator)`, and `ProovApp` registers only that function. When a subdomain with its own package inside the feature grows (as `impl/promise/` does in crew), move its entries into an `internal fun EntryProviderScope<NavKey>.xxxSubEntries(navigator)` in that package, in a file named `XxxSubEntry.kt`, and call it from the public function. Example: `crewEntries` calls `crewPromiseEntries` (`promise/CrewPromiseEntry.kt`). Keys and `<Feature>NavSerializersModule` stay as they are in the `api` module.
- Features never touch the back stack directly; they use `Navigator`. Tabs switch from the bottom bar, or from an `xxxEntry` that calls `navigator.navigate(<tab root key>)` when a screen sends the user to another tab (the home tutorial "인증하러 가기" opens the `Crew` tab).
- `ProovApp` in `app:shared` assembles `NavDisplay` and registers each feature's `xxxEntry` in `entryProvider`. The tab list (`MainTab`) and tab label resources also live in `app:shared` under `ui.navigation`.
- Screen transitions are the same on every platform: a 700 ms fade (`proovFadeTransition` in `app:shared` `navigation/ProovNavTransitions.kt`) for push, pop, and gesture back. Navigation 3 defaults differ by platform (Android fade, iOS slide), so `NavDisplay` always sets `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec`. `NAV_TRANSITION_MILLIS` there is also the glass tab bar's capture refresh time.
- The bottom bar UI differs by platform but the navigation logic does not. `ProovTabShell` (`ui.component`, common) owns the Scaffold, the `+` menu overlay, and the inset handling. Only the look is platform-specific, through `TabChrome` from `rememberTabChrome()` (`expect/actual`, all in `ui.platform`): iOS uses the Liquid Glass pill (`GlassTabChrome`), Android uses a flat bar with a floating button (`FlatTabChrome`). The shell only receives `currentTab` and callbacks, and the bar slides down whenever `currentTab` is null.
- Register every route in the `<Feature>NavSerializersModule` of its own `api` module, in the same change that adds the key. iOS has no reflection, so an unregistered route breaks back stack save and restore.
  - One module per `api` module, named `<Feature>NavSerializersModule` after the feature (`CrewNavSerializersModule`, `LoginNavSerializersModule`), in a file of the same name at the root of the `api` package. It is a public top-level `val` built with `polymorphic(NavKey::class) { subclass(...) }`.
  - `ProovNavConfig` in `app:shared` only `include`s these modules and lists no route. A new `api` module adds one `include` line there.
  - Register a route only in its own module. The same class in two modules is a review failure even though the build does not report it.
  - The module holds serialization registration only. Keep UI, DI, resources, and `impl` types out of it so the `api` module stays light.
- Dialogs and bottom sheets are not `NavKey`s; they are `UiState` (`isXxxDialogVisible`).
- A `NavKey` carries an id or a small value only. Never put a list or a large object in it; the next screen loads data from the data layer.
- The `entryDecorators` order is `rememberSaveableStateHolderNavEntryDecorator`, then `rememberViewModelStoreNavEntryDecorator`; `NavigationState.toEntries` guarantees it. A screen's `ViewModel` is cleared when its back stack entry is removed.

## `Navigator` behavior

| Call | Behavior |
| --- | --- |
| `navigate(root key of the current tab)` | Pops the current tab's back stack to its root |
| `navigate(root key of another tab)` | Switches tabs. Each tab keeps its back stack |
| `navigate(any other key)` | Pushes onto the current tab's back stack. If it already exists, moves it to the top |
| `navigateAndClear(top-level key)` | Clears every back stack and makes the key the new start. Other tabs are emptied down to their root, so their ViewModels are cleared and the root is created again the next time the tab opens; nothing from the previous session (such as another account's data) survives. Use it for splash to home and logout to login. The key must be registered as a top-level key, otherwise it throws |
| `replace(key)` | Replaces the top of the current tab's back stack with the key, so back skips the replaced screen. At a tab root it pushes instead, keeping the root. Use it to leave a screen that must not come back, such as the invite-code screen after joining a crew |
| `goBack()` | Inside a tab, goes to the previous screen. At the root of a non-start tab, goes to the previous tab. At the root of the start key, does nothing |

## Out of scope

- Deep links and external `Intent` delivery (such as the Kakao login callback): design them with the first consumer.
- Adaptive layout (`SceneStrategy`, list-detail): introduce with the first consumer. Mark a screen's role with the `entry` `metadata`.
- ViewModels that take a key argument: introduce with the first consumer using Metro `assistedMetroViewModel`.
- Passing results between screens (`ResultEventBus`): introduce with the first consumer.
