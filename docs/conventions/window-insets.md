# Window insets

Principles that hold on Android and iOS. The app is always edge-to-edge (`enableEdgeToEdge()` on Android). `MainActivity` declares `android:windowSoftInputMode="adjustResize"`: without it Android pans the whole window up when the keyboard opens, and `imePadding()` then lifts a bottom button a second time (a large gap above the keyboard and the top bar pushed under the status bar).

## Principles

1. **Edge-to-edge by default.** Content draws behind system bars. Add inset padding only to elements that must not be covered.
2. **Consume each inset once, at one place.** The Scaffold inside `ProovTabShell` applies the status bar inset and marks it with `consumeWindowInsets`. The bottom bar applies the navigation bar inset, and the shell marks it consumed on tab screens only (a screen without a tab is treated as having no bar immediately, even while the bar slides down). A screen without a tab bar applies the navigation bar inset itself with `navigationBarsPadding()`. Children never apply an inset that is already consumed.
3. **Lists and scroll areas.** Put the bottom inset in `contentPadding` at the end of the content. While scrolling, content shows behind the bar; at the end it is not covered.
4. **Keyboard.** An input screen applies `imePadding()` to its scroll container so the focused field is never hidden, and scrolls to the field on focus. The scroll container already follows a focused field frame by frame when the keyboard shrinks it, but only up to the field's own edge. On a screen with a fixed bottom button, wrap the scroll container in `ProovFieldScrollMargin` (`core:designsystem`): it adds the error and counter line below the field to that check, so they rise with the keyboard in the same frames instead of being covered by the button. Do not scroll again after the keyboard settles; a second scroll shows as a jump. A multi-line field (`TextFieldLineLimits.MultiLine`) only keeps its cursor line in view, so the margin is measured from that line; pass `bottomMargin` equal to the field's minimum height so the rest of the field and its counter rise too (reference: `MyPageWithdrawScreen` with `OtherReasonFieldMinHeight`). A `BringIntoViewRequester` on focus does not help: it runs before the keyboard shrinks the scroll area and is already satisfied.
5. **Fixed bottom button.** It follows the keyboard and stays visible above it. Only the scroll area above the button shrinks; never pad the whole screen.
6. **Dismissing the keyboard.** Tapping outside the input area, or the done action, closes the keyboard.
7. **Bottom tab bar and keyboard.** When the keyboard opens, the tab bar stays behind it. Do not add `imePadding` for the tab bar height a second time.

## Screen types

| Screen | Top | Bottom | Keyboard |
| --- | --- | --- | --- |
| Tab screen (tab bar visible) | status bar, handled by the Scaffold | The bottom bar floats over the content. `ProovTabShell` provides the Scaffold's bottom inner padding (the bar height only; the Android `+` button is not included, content scrolls under it) as `LocalBottomBarInset` (`core:navigation`); the tab's `XxxRoute` reads it and the screen adds it to the end of its scroll container's `contentPadding`. Do not pass it through `xxxEntry`: Navigation 3 caches entry content, so a parameter keeps the value from before the bar was measured | `imePadding()` on the scroll container |
| Other screen (no tab bar) | status bar, handled by the Scaffold | `navigationBarsPadding()` on the screen | `imePadding()` on the scroll container |
| Screen with a fixed bottom button | status bar, handled by the Scaffold | `navigationBarsPadding()` on the button area | Button area uses `imePadding()`; the scroll area above it shrinks |

| Don't | Do |
| --- | --- |
| `Modifier.navigationBarsPadding()` on a tab screen (the bottom bar already consumed it) | No bottom inset modifier on the tab screen; the bottom bar handles it |
| `Modifier.padding(bottom = 80.dp)` to keep a list clear of the bar | `LazyColumn(contentPadding = PaddingValues(bottom = ...))` |

Use `ProovFieldScrollMargin` only where content below the field must stay visible above a fixed bottom button.
