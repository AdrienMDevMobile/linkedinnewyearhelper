---
title: "v2 redesign, Sidebar version"
ticket: ""
source: "_bmad-output/spec-v2-sidebar-redesign.md"
status: built
interactive: true
review: "medium"
baseline_revision: "7ac357a7eba9c7949d91af84bbec32e1f06c7c49"
---

# v2 redesign, Sidebar version: result

## Verification & AC Proof

Commands run after the last edit: `./gradlew :shared:jvmTest :desktopApp:compileKotlin --rerun-tasks` gave exit 0, 38 tests, 0 failures. `./gradlew :desktopApp:run` launched and ran for about 30 s with no exception. Nobody drove the UI.

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
|---|---|---|---|
| REQ-01 | `data/models/Connection.kt` (`position`) | jvmTest | pass |
| REQ-02 | `data/ConnectionsExport.kt` (`field("Position")`) | `ConnectionsExportTest`: parse + no Position column | pass |
| REQ-03 | `data/FileConnectionDataSource.kt` (`isSet("position")`, header) | `RepositoriesTest`: reload + pre-v2 5-column file | pass |
| REQ-04 | `data/Message.kt` `CopyBlocked`, `data/MessageTemplateName.kt` `NameError`, `ConnectionsExport.kt` `NotAConnectionsExport`, `ConnectionRepository.kt` `ImportError` | `MessageTest`, `MessageTemplateNameTest`, `ConnectionsExportTest`, `RepositoriesTest` | pass |
| REQ-05 | `view/viewmodel/HelperViewModel.kt` `Notice` | `ViewModelsTest`: Reset, import, unreadable file | pass |
| REQ-06 | `view/theme/Theme.kt` | compile, launch | pass; light and dark NOT VERIFIED visually |
| REQ-07 | `view/AppScreen.kt` `Sidebar`, `Rail`, `SIDEBAR_FROM` | launch | NOT VERIFIED visually |
| REQ-08 | `ConnectionsViewModel.startCountdown` → `neighbour` | `ViewModelsTest`: copy row 0 focuses row 1; copy non-focused row | pass |
| REQ-09 | `ConnectionsViewModel.neighbour` | `ViewModelsTest`: last row → previous; only row stays | pass |
| REQ-10 | `ConnectionsViewModel.markMessaged` | `ViewModelsTest`: countdown end keeps focus; validate focused → next/previous | pass |
| REQ-11 | `ConnectionRow.kt` (40 dp, `Countdown(compact = !focused)`) | compile | NOT VERIFIED visually |
| REQ-12 | `ConnectionsViewModel.cancelCountdown` | `ViewModelsTest`: Cancel focuses the cancelled Connection | pass |
| REQ-13 | `view/view/connections/TemplateColumns.kt` | `TemplateColumnsTest` (112/111, 56/180 clamps) | pass |
| REQ-14 | `ConnectionsTable.kt` (one `focusable`, `onPreviewKeyEvent` ↑/↓), `ConnectionRow.kt` (`detectTapGestures`, not clickable) | `ViewModelsTest`: arrows stop at ends; clicks | VM pass; keyboard/hover NOT VERIFIED live |
| REQ-15 | `view/view/templates/TemplatesScreen.kt`, `TemplateList.kt` | compile | NOT VERIFIED visually |
| REQ-16 | both `strings.xml` (20 keys) | compile (Res accessors generated), reviewer diffed against EXPERIENCE.md | pass |
| INV-1 | focus in `ConnectionsUiState.focusedId`; hover in composable `remember` | review | pass |
| INV-2 | `view/view/shared/Texts.kt` resolves every code | review | pass (load-error text stays English, out of scope) |
| INV-3 | AppScreen keeps Open data folder, notice, empty import, Reset dialogs, counter, switch, sort | review | pass |
| INV-4 | countdown/reset code unchanged; `resets` also clears focus | existing `ViewModelsTest` | pass |
| INV-5 | `Theme.kt` `focusRing` (outline) vs row fill + bar | review | NOT VERIFIED visually |
| TBL-2 | `ConnectionsViewModel` uiState `focusedId` fallback | `ViewModelsTest` | pass |
| Live run at 1000×650 / 1280×800, light/dark, EN/FR | — | — | NOT VERIFIED: the IDE preview renderer fails for this JVM module (even on untouched previews), and nobody drove the UI |

Rulings:
- Ruling: icons are inlined Material paths (`AppIcons.kt`), not a new dependency - six icons - cost if wrong: switch to `material-icons-core`.
- Ruling: the focus ring is applied to the table and the new or changed controls (copy, countdown, nav-adjacent buttons, template entries), not globally - M3 has no global hook - cost if wrong: add `focusRing()` to the remaining buttons.
- Ruling: clicking a row gives the table keyboard focus (so ↑/↓ work at once) and hides the ring until focus comes back with Tab - like `:focus-visible` - cost if wrong: one flag in `ConnectionsTable`.
- Ruling: an import IO failure (not "not an export") shows the system message as is (`ImportError.Unreadable`) - same treatment as the load error - cost if wrong: one more string key.
- Ruling: the countdown takes at least 360 dp, borrowing room from the Connection cell when 1–2 template columns are narrower - FR text and buttons don't fit in 180 dp - cost if wrong: that row's Connection cell is narrower than 280 dp.
- Ruling: the placeholder insert buttons stay in the editor, although the mockup omits them - they are an existing element - cost if wrong: delete one Row.

## Review

Medium level: one fresh general-purpose subagent reviewer on the session model (no reviewer target was set). Verdict: no confirmed defects. It covered all changed files and their callers, except `AppIcons.kt`, `FileTemplateDataSource.kt` (unchanged), DESIGN.md and the mockup.

The reviewer raised three items. I fixed each one cheaply, without a failing test, because they are UI-only:
- Scroll-into-view could measure the row before it grows to 76 dp. Fix: wait one frame first (`ConnectionsTable.kt`).
- The column highlight could stay on after its cell turns into the countdown. Fix: clear it when the pointer leaves the table.
- TBL-18: the no-name label showed even when a company exists. Fix: the company is the label then.
