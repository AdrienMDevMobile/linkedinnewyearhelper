---
title: v2 redesign, Sidebar version
source: prompt of 2026-12-31 (Sidebar version only, with the caveat that focus moves on copy)
references:
  - _bmad-output/ux-quick-v2-redesign/EXPERIENCE.md
  - _bmad-output/ux-quick-v2-redesign/DESIGN.md
  - _bmad-output/ux-quick-v2-redesign/mockups/new-year-helper-v2.html (#version=sidebar&state=<state>&zoom=1)
  - docs/design-brief-v2.md
  - docs/adr/0002-view-data-architecture.md
  - docs/technology-choice.md
  - GLOSSARY.md
---

# v2 redesign, Sidebar version

## Intent & Invariants

Restyle the desktop app with the v2 Sidebar design: a custom M3 theme, sidebar or rail navigation, a Connections table with a focused Connection, and a two-pane Message Template screen. All UI copy is shown in EN and FR. EXPERIENCE.md and DESIGN.md are the source for behaviour and visuals. This spec records only what overrides them or what they leave open.

- **INV-1** Composables shall not call a repository. The focused Connection and the countdowns shall live in the `ConnectionsViewModel` `StateFlow` UiState. Hover shall be composable-local state (ADR 0002).
- **INV-2** The `data/` package shall return codes or values, never user-visible English. The view shall resolve every string from `values/strings.xml` or `values-fr/strings.xml`.
- **INV-3** The app shall keep every element listed under "Keep every existing element" in `docs/design-brief-v2.md`.
- **INV-4** Flows and business rules shall stay unchanged: Pending/Messaged, the 3 s auto-mark unless cancelled, at most 10 Message Templates, EN/FR, the countdown stopping on Import and Reset, and quitting mid-countdown marking nothing.
- **INV-5** The keyboard focus ring (3 dp `primary`, 2 dp offset) shall look different from the focused row (fill and start bar).

**Overrides EXPERIENCE.md:** REQ-08 to REQ-11 replace TBL-5, TBL-6 and TBL-13 (focus moves when the copy is clicked). The user confirmed that TBL-15 stays as written: Cancel focuses the cancelled Connection again.

**Out of scope:** the Tabs and Free versions, bundling Inter (the system font is used), translating the unreadable `connections.csv` load error (it stays English), and copy buttons in the compact Messaged view.

**Must not change:** the `templates/<name>/EN.txt|FR.txt` layout, Reset and Import semantics, and the existing strings.xml keys and their wording.

## Requirements

### Data
- **REQ-01** The `Connection` model shall have a `position` field.
- **REQ-02** WHEN a Connections Export is imported, the parser shall read the `Position` column. IF the column is absent, THEN `position` shall be empty.
- **REQ-03** The data source shall save `position` as a column of `connections.csv`. IF a saved `connections.csv` has no `position` column, THEN the data source shall load it with an empty `position` and shall not treat the file as unreadable.
- **REQ-04** `copyBlockedReason` shall return a code: no version (with the language) or missing fields (with an ordered list of placeholders). `nameError` shall return a code: required, too long (with the max), invalid characters, duplicate (with the name), or too many (with the max). Import failure "not a Connections Export" shall return a code with the file name and the missing columns.
- **REQ-05** `HelperViewModel` notices shall carry a code with its arguments (imported n from file, all Pending again, not an export, load error text) instead of English text.

### Theme and navigation
- **REQ-06** The app shall use `lightColorScheme` or `darkColorScheme` with the DESIGN.md roles, chosen by `isSystemInDarkTheme()`.
- **REQ-07** WHILE the window is 1200 dp wide or wider, the app shall show a 220 dp sidebar with the app name, two nav items, the send counter card (on Connections, when Connections exist) and an Open data folder text button at the bottom. WHILE the window is narrower than 1200 dp, the app shall show an 80 dp `NavigationRail` with an Open data folder icon button and its tooltip, and the send counter shall float at the bottom right.

### Connections table (overrides TBL-5, TBL-6 and TBL-13)
- **REQ-08** WHEN the user copies a Message from a Pending row and the countdown starts, the ViewModel shall move the focused Connection to the next row below the copied row in the shown order.
- **REQ-09** IF no row is below the copied row, THEN the ViewModel shall move the focus to the row above. IF the copied row is the only row, THEN the focus shall not move.
- **REQ-10** WHEN a countdown ends, or the user presses Validate now, the row shall leave the Pending list and the focused Connection shall not move. IF the departing row was the focused Connection, THEN the focus shall go to the next row (or the previous one at the end).
- **REQ-11** WHILE a row that is not focused shows a countdown, the row shall be 40 dp tall and show the compact countdown: progress bar, "Messaged in N s", Cancel, Validate now.
- **REQ-12** WHEN the user presses Cancel, the countdown shall stop, the Connection shall stay Pending and the ViewModel shall focus that Connection (TBL-15).
- **REQ-13** WHEN a template column is 112 dp or wider, the table shall show EN and FR side by side on every row. Below 112 dp, it shall use compact mode (TBL-10, TBL-11). The column width shall be `(available − 280) / n`, clamped to 56–180 dp.
- **REQ-14** The table shall implement TBL-1 to TBL-4, TBL-7 to TBL-12 and TBL-14 to TBL-18 as written. ↑ and ↓ shall be handled on the table's single focus target. Rows shall not be tab stops.

### Message Template screen and strings
- **REQ-15** The Message Template screen shall follow EXPERIENCE.md "Message Template screen" and every Templates state in "State patterns".
- **REQ-16** The 20 new keys shall exist in both strings files with the EN and FR text from EXPERIENCE.md "New strings".

| Copy case | Code | EN shown |
|---|---|---|
| EN version empty | NoVersion(EN) | No EN version |
| `{company}` used, company blank | Missing([company]) | Missing company |
| `{firstName}` and `{lastName}` blank | Missing([firstName, lastName]) | Missing first name, last name |

## Verification

**Automated:** `./gradlew :shared:jvmTest` passes. New or updated tests:
- `ViewModelsTest`: REQ-08 (copy row 0 of 3 focuses row 1), REQ-09 (copy the last row focuses the previous row; with one row, focus stays), REQ-10 (the countdown ends and focus stays on the moved-to row), REQ-12 (Cancel focuses the cancelled Connection), TBL-2 (default top row), and notice codes (REQ-05).
- `MessageTest` and `MessageTemplateNameTest`: the code tables in REQ-04 and REQ-16.
- `ConnectionsExportTest` and `RepositoriesTest`: REQ-02, REQ-03 (an old 5-column `connections.csv` still loads), and the not-an-export code.
- A pure fit-rule function in `view/`: 112 dp shows side by side, 111 dp is compact, and the 56/180 clamps hold.

**Live:** run `./gradlew :desktopApp:run` at 1000×650 and 1280×800, in light and dark (macOS appearance), in EN and FR (`-Duser.language=fr`), and compare with each Sidebar state in the mockup's state list. `@Preview`s are updated for the changed composables.
