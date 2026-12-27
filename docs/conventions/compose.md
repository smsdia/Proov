# Compose

## Placement

A composable lives with the feature that uses it. Promote it only when the reuse is proven (Rule of Three).

| Situation | Location |
| --- | --- |
| Used by one screen | Private in that screen's file, or a file in the feature's `component/<screen>/` once it grows |
| Used by several screens of one feature | `internal` in the feature's `component/` folder |
| Used by a third feature | Move to `core:designsystem` |
| Defined as a shared component in the Figma design system (button, dialog, input field, chip) | Start in `core:designsystem` |

Rule of Three: the first two features may each keep their own copy. Abstract on the third use, when three real cases show the right API. Presentation modules cannot depend on each other, so promotion is also how a type or composable crosses a feature boundary (`core:designsystem` for UI, `core:model` for models).

A component that takes fixed content (Figma never changes the items) takes values, not a slot.

## Splitting

Do not keep a whole screen in one file or one composable. Split when:

- A section, card, or list item has one clear purpose.
- The block reads only a few values, so its parameters narrow to a few immutable values and lambdas.
- The screen function is hard to read in one pass.

Splitting improves readability and encapsulation, and a narrow parameter list lets Compose skip the child when the parent recomposes ([compose-performance](compose-performance.md)).

| Don't | Do |
| --- | --- |
| One `HomeScreen` of 400 lines with header, list, and card inline | `HomeScreen` composes `HomeHeader`, `PledgeList`, and `PledgeCard`, each with its own narrow parameters |

## Overlays

A bottom sheet, dialog, or popup menu is an overlay. Call it **after** the screen's main layout (below the root `Column`/`Box`), gated by its visibility state, so the body reads top to bottom: layout first, overlays last. Do not put overlays above the main layout.

- Visibility comes from `XxxScreenState` or `UiState` ([presentation](../architecture/presentation.md#screenstate-ui-only-state)); open and close through its functions, and pass them as method references (`screenState::closeMoreSheet`).
- When one overlay opens another (a menu that opens a confirm sheet), close the first and open the second in the same callback.
- Reference: `CrewPromiseDetailScreen` (`CrewPromiseDetailDeleteBottomSheet` and `CrewPromiseDetailInfoMoreBottomSheet` below the main `Column`).

| Don't | Do |
| --- | --- |
| `if (isDeleteSheetVisible) { DeleteBottomSheet(...) }` above the root `Column` | The same `if` block after the root `Column` closes |

## Parameters

Order: required parameters, `modifier: Modifier = Modifier`, optional parameters, `content`. Do not document `modifier` in `@param`.

| Don't | Do |
| --- | --- |
| `fun PledgeCard(modifier: Modifier = Modifier, title: String, onClick: () -> Unit)` | `fun PledgeCard(title: String, onClick: () -> Unit, modifier: Modifier = Modifier)` |

## Shared components

- `ProovButton` splits its variants into three independent axes instead of one flat list: `appearance` (visual hierarchy: `Filled`, `Outlined`, `Tonal`, `Inverted`, `InvertedOutlined`), `tone` (color meaning: `Default`, `Danger`), and `enabled` (availability). Do not add a state or a color meaning to `appearance`; a disabled button is `enabled = false`, never an appearance.
- `ProovDialog` takes its bottom buttons as `ProovDialogAction` (`ProovConfirmAction`, `ProovCancelAction`) instead of a free `@Composable` slot, so only a button can be placed there. A one-button dialog passes only `confirmAction`; a two-button dialog also passes `cancelAction`. A destructive or irreversible confirmation sets `tone = ProovButtonTone.Danger` on `ProovConfirmAction`. Free-form body content still goes in the `content` slot.

## Tokens

Colors, typography, and theme come from `ProovTheme`, `ProovColors`, `ProovTypography` ([DESIGN.md](../../DESIGN.md)). Never hardcode a color, text style, or font.

## Text

Text that must keep its meaning stays on one line in a fixed cell; use an auto-size or ellipsis rule instead of letting it wrap. Everything else may wrap. All user-visible text uses `stringResource` ([resources](resources.md)).

- Button labels stay on one line (`maxLines = 1`, `softWrap = false`); the button grows to fit its label.
- Put buttons that sit side by side in a `FlowRow`, not a `Row`, so a button moves to the next line when the width runs out. Screens are designed at 402dp but devices can be 360dp or narrower, and font scale makes labels wider. Do not scale padding by screen width or density, and do not shrink or ellipsize the label.

## Input length

A text field with a length limit never blocks or truncates input (no `InputTransformation.maxLength`). When the text is too short or too long, the field shows the error below it in `danger800`, turns its border and counter red, and the submit button stays off.

- Every length check uses `TextLengthRule` from `core:common` and reports `TextLengthError` (`TOO_SHORT`, `TOO_LONG`). Do not declare a feature-specific length enum.
- The feature that owns the text declares its rule as a constant and chooses how to trim (`normalize`) and how to count (`count`, for example `codePointLength` so an emoji counts as one). Names use `NameLengthRule`; verification text uses `VerificationTextRule`; the withdraw reason uses `OtherReasonRule`.
- An optional field passes `allowEmpty = true` so empty text is not an error. The counter shows `rule.length(text)`.
- `UiState` getters call the rule, so a ViewModel test pins it. When the screen reads a length or error that changes on every keystroke, pass it as a lambda so only the field recomposes (`CrewPromiseVerificationText`).

## Previews

Every screen-level composable has a `@Preview` wrapped in `ProovTheme`, with representative state passed in (the screen takes `uiState`, so no ViewModel is needed).
