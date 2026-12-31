---
name: New Year Helper v2
status: draft
sources:
  - ../../docs/design-brief-v2.md
  - ../../GLOSSARY.md
  - ../../shared/src/jvmMain/composeResources/values/strings.xml
  - ../../shared/src/jvmMain/composeResources/values-fr/strings.xml
updated: 2026-12-31
---

# New Year Helper v2 — Experience spec

Terms follow [GLOSSARY.md](../../GLOSSARY.md). Visual tokens are in [DESIGN.md](DESIGN.md). The interactive reference is [mockups/new-year-helper-v2.html](mockups/new-year-helper-v2.html) (version, theme, language, window size and state switches; deep link `#version=free&state=pending10&theme=dark&zoom=1`). **This file wins on conflict.**

## Foundation

A macOS desktop app built with Compose Multiplatform and Material 3. Flows and business rules are unchanged from v1. The theme follows the macOS light/dark setting. The UI comes in EN and FR, and layouts are checked against the longer FR strings.

## Versions

| Version | Navigation | Connections (Pending) | Send counter | Open data folder |
|---|---|---|---|---|
| **Tabs** (baseline) | `PrimaryTabRow`: Message Template / Connections, with icons | Table | Floating, bottom-right | Text button, end of the tab row |
| **Sidebar** | Permanent sidebar (220 dp) at a window width of 1200 dp or more; `NavigationRail` (80 dp) below that | Table | Sidebar card (expanded), floating (rail) | Sidebar bottom: text button, or icon button with tooltip on the rail |
| **Free: focus mode** | Segmented button in the top bar | Queue (left) + focused Connection card (right) | Floating, bottom-right | Text button, top bar end |

All three versions share the Messaged table, the Message Template screen, the empty import state, the notice bar and the dialogs.

**Chosen version (2026-12-31): Sidebar.** Tabs and Free stay in the mockup for reference only.

## Connections screen

### Header

From left to right: **Pending (n) | Messaged (n)** segmented button (the switch), a spacer, **Export order | Alphabetical** segmented button (sort toggle, Pending view only, as today), then an outlined **Reset** button.

### Table rules

- **TBL-1 — Alternating rows.** The Connections table shall alternate row backgrounds (`surfaceContainerLowest`, `surfaceContainer`) in the Pending and Messaged views.
- **TBL-2 — Default focus.** WHEN the Pending view shows and no focused Connection is set, the table shall focus the top row.
- **TBL-3 — Click focus.** WHEN the user clicks a row (outside its buttons and link), the table shall focus that Connection.
- **TBL-4 — Arrow focus.** WHEN the table holds keyboard focus and the user presses ↑ or ↓, the table shall move the focused Connection one row and scroll it into view. Focus stops at the first and last row.
- **TBL-5 — Focus moves on copy.** WHEN the user clicks a copy button, the table shall move the focused Connection at the same moment the countdown appears: to the row below the copied Connection; IF there is no row below, THEN to the row above; IF the copied Connection is the only row, THEN the focus does not move. This applies to a copy from any row, focused or not.
- **TBL-6 — No second move.** WHEN the countdown ends or the user presses **Validate now**, the row leaves the Pending list and the focused Connection shall not move. Clicking a profile link focuses its row.
- **TBL-7 — Focused row.** The focused row shall be 76 dp tall and show the name in `titleMedium` with "position · company" on a second line. Its copy buttons are 36 dp tall and filled, and no wider than on other rows.
- **TBL-8 — No focus in Messaged.** WHILE the Messaged view shows, the table shall show no focused row.
- **TBL-9 — Side-by-side copy.** WHILE a template column is 112 dp or wider, every Pending row shall show EN and FR buttons side by side.
- **TBL-10 — Compact copy.** WHILE a template column is narrower than 112 dp, only the focused row shall show copy buttons, stacked EN above FR. Every other row shall show a template marker with the tooltip "Select this row to copy its Message".
- **TBL-11 — Compact Messaged.** WHILE the Messaged view shows in compact mode, rows shall show markers only, with no copy buttons. `[ASSUMPTION: there is no focused row in Messaged, so copying there needs a widened window. See open questions.]`
- **TBL-12 — Hover.** WHILE the pointer is over a row, the table shall paint that row with the hover overlay. WHILE the pointer is over a template column (header included), the table shall paint that column with the same overlay. The crossing cell is painted once.
- **TBL-13 — Inline countdown.** WHEN the user copies a Message, the row shall replace its template cells with the countdown (progress bar over the same width, "Messaged in N s", **Cancel**, **Validate now**) and keep its height. Because of TBL-5, the copied row is usually no longer focused, so it shows the compact countdown at 40 dp.
- **TBL-14 — Countdown end.** WHEN the countdown reaches 3 s, or the user presses **Validate now**, the app shall mark the Connection Messaged, and the row leaves the Pending list.
- **TBL-15 — Cancel.** WHEN the user presses **Cancel**, the row shall restore its copy cells, the Connection shall stay Pending, and the table shall focus that Connection again (the row where Cancel was clicked).
- **TBL-16 — Disabled copy.** IF a Message can't be copied, THEN the copy button shall be disabled and keep a tooltip giving the reason ("Missing company", "No FR version").
- **TBL-17 — No URL.** IF a Connection has no profile URL, THEN its name shall be plain text (not a link), with the tooltip "No profile URL in the Connections Export".
- **TBL-18 — No name.** IF a Connection has neither name nor company, THEN the row shall show "(no name in the Connections Export)".

### Free version (focus mode)

- The queue lists the Pending Connections in "name · company" form, single line, with alternating rows, hover, and the focused row filled with an accent bar. A row in countdown shows "Messaged in N s" and a thin progress line.
- The card shows the focused Connection: name (link) in `headlineSmall`, "position · company", then one tile per Message Template with the template name and 40 dp EN/FR buttons. The card always has room, so there is no compact mode here.
- During a countdown on the focused Connection, the card replaces the tiles with a large countdown (8 dp bar, "Messaged in N s", outlined **Cancel**, filled **Validate now**).
- TBL-2 to TBL-6, TBL-13 to TBL-18 apply. TBL-7, TBL-9, TBL-10 and TBL-12's column highlight have no meaning without template columns. The card replaces them. The Messaged view uses the shared table.

### Send counter

"Sent: 4 in 24 h · 12 in 7 days", with the existing advice tooltip. Placement depends on the version (see [Versions](#versions)).

## Message Template screen

- **Left list (248 dp, scrolls on its own).** Each entry shows the name (`titleSmall`, at most 2 lines), EN and FR badges (filled = written, outlined = missing, each with a tooltip), and a warning dot with a tooltip when the template has no version ("No EN or FR version yet") or an unknown placeholder ("Unknown placeholder: {fistName}"). The selected entry uses `secondaryContainer`.
- **+ Add** (tonal, full width) is pinned under the list. At 10 Message Templates it is disabled, and the hint "You can have at most 10 Message Templates" shows below it as visible text, not only a tooltip.
- **Right editor.** Name field (outlined) with its error below it, the **Delete** text button (`error` colour), "EN version | FR version" tabs, the text editor (fills the height), error lines with icon ("Unknown placeholder: …", "Write an EN or FR version to save this Message Template."), and the preview card "Preview for Ada Lovelace" with the filled Message. The preview hides while the current version is empty or has an unknown placeholder.
- **Delete** opens a confirmation dialog: "Delete Clients?" with Cancel and a filled `error` **Delete**.

## State patterns

| State | Surface | Treatment |
|---|---|---|
| No Connections yet | Connections | Centered dashed drop zone: upload icon, filled **Import Connections Export…**, "or drop Connections.csv on this window" |
| Pending, ~10 Message Templates | Connections | Compact mode: markers on rows, stacked buttons on the focused row, one countdown row, a disabled FR button with its tooltip |
| Pending, 1–3 Message Templates | Connections | EN \| FR side by side on every row |
| Messaged | Connections | Checkbox (click → Pending), name · company, "Messaged <date>" |
| Notice: info | Under navigation | `secondaryContainer` bar, info icon, text, Dismiss |
| Notice: error | Under navigation | `errorContainer` bar, error icon, text, Dismiss (`role=alert`) |
| Reset dialog | Over Connections | Title, text, actions: Cancel · Clear Messaged marks · Choose new export… (buttons wrap right-aligned if FR is too long) |
| Dropped-file Reset dialog | Over any screen | Title, text with the file name, actions: Cancel · Replace |
| Message Template: normal | Templates | List + editor + preview |
| Message Template: errors | Templates | Name field in `error`, with "A Message Template named clients already exists"; unknown-placeholder line; warning dots in the list |
| Message Template: no version | Templates | Empty editor; "Write an EN or FR version to save this Message Template." |
| Message Template: 10-template limit | Templates | **+ Add** disabled, hint visible |
| Message Template: delete confirmation | Templates | Dialog |
| No Message Template yet | Templates | Empty list with **+ Add**; editor area: "No Message Template yet" / "Add one, then write its EN or FR version." |

## Interaction primitives

- `↑` / `↓` move the focused Connection when the table (or the Free queue) holds keyboard focus.
- `Tab` moves keyboard focus through controls, showing the focus ring. Rows are not tab stops; the table is one stop.
- `Esc` closes the open dialog (Cancel).
- `Enter` on a focused button activates it (M3 default).

## Accessibility floor

- WCAG AA contrast in both themes (ratios in [DESIGN.md](DESIGN.md#colors)).
- The focus ring (outline) never looks like the focused Connection (fill + bar).
- No colour-only signals: version badges change shape, markers strike through unavailable languages, notices carry an icon, the warning dot and disabled buttons have tooltips.
- Copy buttons have an accessible name "<template> EN/FR". The warning dot has an accessible label equal to its tooltip. The Messaged checkbox is a real checkbox.

## Key flow

**Adrien, the morning of 31 December, at 1000×650 with 10 Message Templates.**

1. Adrien opens Connections. Grace Hopper, the top row, is focused: a taller row with stacked EN/FR buttons under each template.
2. He clicks her name; her profile opens in the browser.
3. He presses **EN** under "Former colleagues". The Message is copied. Grace's template cells become the countdown ("Messaged in 3 s"), and at the same moment Alan Turing, the next row, becomes the focused Connection.
4. He pastes and sends on LinkedIn. The countdown ends and Grace leaves the list. Alan is already focused, so nothing moves. The counter reads "Sent: 5 in 24 h · 13 in 7 days".
5. **Climax:** he works down the list with ↓ only when he wants to skip someone. The focused row always shows exactly what to do next.

Failure: Adrien copied the wrong template. He presses **Cancel** on Grace's row. Her copy buttons come back, she stays Pending, and she becomes the focused Connection again.

## New strings

Hardcoded English Messages in the code today (`data/Message.kt`, `data/MessageTemplateName.kt`, `HelperViewModel`) move to resources so FR can be shown. New keys, marked NEW:

| Key | EN | FR |
|---|---|---|
| `copy_blocked_no_version` | No %1$s version | Pas de version %1$s |
| `copy_blocked_missing` | Missing %1$s | Manquant : %1$s |
| `placeholder_first_name` | first name | prénom |
| `placeholder_last_name` | last name | nom |
| `placeholder_company` | company | entreprise |
| `copy_select_row_hint` | Select this row to copy its Message | Sélectionnez cette ligne pour copier son message |
| `countdown_seconds` | Messaged in %1$d s | Contactée dans %1$d s |
| `connection_no_url` | No profile URL in the Connections Export | Pas d'URL de profil dans l'export des relations |
| `templates_warning_no_version` | No EN or FR version yet | Aucune version EN ou FR pour l'instant |
| `templates_badge_written` | %1$s version written | Version %1$s écrite |
| `templates_badge_missing` | %1$s version missing | Version %1$s manquante |
| `templates_empty_title` | No Message Template yet | Aucun modèle de message |
| `templates_empty_text` | Add one, then write its EN or FR version. | Ajoutez-en un, puis écrivez sa version EN ou FR. |
| `notice_imported` | Imported %1$d Connections from %2$s | %1$d relations importées depuis %2$s |
| `notice_all_pending` | All Connections are Pending again | Toutes les relations sont de nouveau à contacter |
| `notice_not_export` | %1$s is not a Connections Export: missing %2$s | %1$s n'est pas un export des relations : il manque %2$s |
| `name_required` | Name is required | Le nom est obligatoire |
| `name_too_long` | Name is longer than %1$d characters | Le nom dépasse %1$d caractères |
| `name_invalid_chars` | Use only letters, digits, spaces, - and _ | Utilisez uniquement des lettres, chiffres, espaces, - et _ |
| `name_duplicate` | A Message Template named %1$s already exists | Un modèle de message nommé %1$s existe déjà |

The warning-dot tooltip for an unknown placeholder reuses `templates_unknown_placeholder`. The limit hint reuses `templates_max`.
