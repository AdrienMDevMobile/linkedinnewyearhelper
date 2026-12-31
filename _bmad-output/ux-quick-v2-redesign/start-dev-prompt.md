Implement the v2 redesign, **Sidebar version only**, in the Compose Multiplatform desktop app.

## Sources (read first, in this order)
1. `_bmad-output/ux-quick-v2-redesign/EXPERIENCE.md`: behaviour, states, rules TBL-1…TBL-18, new strings. It wins on conflict, except where the caveat below overrides it.
2. `_bmad-output/ux-quick-v2-redesign/DESIGN.md`: M3 colour roles (light + dark → `lightColorScheme`/`darkColorScheme`), type scale, shape tokens, sizes.
3. `_bmad-output/ux-quick-v2-redesign/mockups/new-year-helper-v2.html`: open it with `#version=sidebar&state=pending10&zoom=1` (change `state=`) as the visual reference. Ignore the Tabs and Free versions.
4. `CLAUDE.md`, `GLOSSARY.md`, `docs/adr/0002-view-data-architecture.md`, `docs/technology-choice.md`.

## Scope
- Sidebar navigation: a permanent 220 dp sidebar when the window is ≥ 1200 dp wide, an 80 dp `NavigationRail` below that. The send counter sits in the sidebar when expanded and floats when collapsed. Open data folder sits at the sidebar bottom (an icon button with a tooltip on the rail).
- Connections screen: alternating rows, focused Connection, copy-button fit rule (side by side when a column is ≥ 112 dp, otherwise stacked on the focused row only, with markers elsewhere), shared row/column hover overlay, inline countdown, every element kept.
- Message Template screen: left list (badges, warning dot, + Add with the limit hint) and right editor, plus all the listed states.
- Theme: a custom M3 `ColorScheme` that follows `isSystemInDarkTheme()`.
- The 20 new strings in `values/strings.xml` and `values-fr/strings.xml`. Move the hardcoded English out of `data/Message.kt`, `data/MessageTemplateName.kt` and `HelperViewModel` (data returns codes or values; view resolves strings).
- Remove nothing listed under "Keep every existing element" in `docs/design-brief-v2.md`.

## Caveat: focus moves when the copy is clicked (overrides TBL-5 and TBL-6)
- WHEN the user clicks a copy button on a Connection, the focused Connection shall move **at the same time as the countdown appears**, not when the Connection becomes Messaged:
    - to the next row below the copied Connection;
    - IF there is no row below, THEN to the row above;
    - IF it is the only Connection in the list, THEN focus does not move.
- The copied row keeps its countdown in place (normal 40 dp height when it is no longer focused, compact countdown: progress bar, "Messaged in N s", Cancel, Validate now).
- When the countdown ends or Validate now is pressed, the row leaves the list and focus does not move again.
- WHEN the user presses Cancel, jump back
- The mockup still shows the old behaviour (focus moves at Messaged). Follow this caveat, not the mockup.

## Open questions: use these defaults
Messaged view in compact mode shows markers only · system font (no Inter) · rail under 1200 dp.

## Architecture rules
- Focused Connection, hover-independent state and the countdowns live in `ConnectionsViewModel`'s `StateFlow` UiState. Composables never call a repository (ADR 0002).
- Hover is pure UI state (composable-local).
- ↑/↓ are handled on the table's focus target. Rows are not tab stops. The keyboard focus ring (3 dp `primary`, 2 dp offset) must look different from the focused row (fill + start bar).

## Done when
- `./gradlew :shared:jvmTest` passes, with new tests for: the focus-move caveat (next / previous / only one), Cancel keeping focus, the fit-rule threshold, and the new string-code mapping in `data/`.
- `./gradlew :desktopApp:run` at 1000×650 and 1280×800, light and dark, EN and FR, matches every state in the mockup's state list for the Sidebar version.
- `@Preview`s are updated for the changed composables.