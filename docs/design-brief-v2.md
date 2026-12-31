# Design brief: redesign of New Year Helper

You are a designer. Produce mockups for a redesign of this desktop app. Do not touch the code: a developer will implement your mockups in Compose Multiplatform (desktop, Material 3).

Read `GLOSSARY.md` first and use its terms (Connection, Message Template, Language Version, Message, Pending, Messaged, Reset).

## The app in one paragraph

A macOS desktop app that turns a user's LinkedIn connections into a to-do list of personalized New Year messages. The user imports the Connections Export (`Connections.csv`), writes up to 10 Message Templates (each with an EN and/or FR version, using `{firstName}`, `{lastName}`, `{company}`), then works down the Pending list: open the profile, copy the right Message, paste and send it on LinkedIn by hand. Copying starts a 3-second countdown, after which the Connection is marked Messaged unless cancelled. The app never sends anything itself.

Goal of the redesign: portfolio polish plus the usability fixes below.

## What you deliver

Three versions, each in **light and dark** theme (the app follows the macOS setting):

1. **Tabs** (baseline): the current structure (two tabs: Message Template / Connections) with every fix below and your new visual style.
2. **Sidebar**: same as Tabs, but a left sidebar replaces the tabs.
3. **Free**: a layout of your choice.

For each version, show every state listed in [States to show](#states-to-show).

Format and tool are your choice, with one constraint: name every colour by its **Material 3 colour role** (`primary`, `onPrimary`, `surface`, `surfaceContainer`, `outline`, `error`…) so it maps directly onto a Compose `ColorScheme`. Also give typography and shapes as M3 type scale and shape tokens.

## Fixed constraints

- **Flows and business rules do not change.** Same screens, same actions, same rules (Pending/Messaged, auto-mark after copy unless cancelled, at most 10 Message Templates, EN/FR versions).
- **Material 3 with a custom theme.** No custom design system.
- **Mood: neutral and professional.** Colours are your choice. No LinkedIn branding or LinkedIn blue.
- **Accessibility:** WCAG AA contrast in both themes. A visible keyboard focus ring, distinct from the focused Connection style. Never rely on colour alone (warning dots have a tooltip, disabled copy buttons keep their tooltip giving the reason).
- **Minimum window size:** about 1000×650.
- **Keep every existing element.** You may restyle or move them within a version, never remove them: Open data folder button, notice bar (info or error, with Dismiss), empty import state, Reset dialogs, send counter, Pending/Messaged switch, sort toggle.

## Connections screen

Today: a header row (Pending/Messaged switch, sort toggle, Reset), then a table. One "Connection" column (name · company, clickable to open the profile, plus "Messaged <date>" in the Messaged view with a checkbox to set it back to Pending), then one column per Message Template, each with an EN and an FR copy button. A send counter floats bottom-right.

Required changes:

1. **Alternating rows.** Rows alternate between two background colours, in both the Pending and Messaged views.
2. **Focused Connection.** One row in the Pending view is the focused Connection:
   - By default, the top row.
   - A click on a row focuses it. ↑ / ↓ move the focus.
   - When the focused Connection becomes Messaged it leaves the list, and the next row takes the focus.
   - The focused row is **taller** than the others: larger name, position and company on a second line, copy buttons taller (not wider).
   - The Messaged view has no focused row.
3. **Copy buttons with up to 10 Message Templates.** Today the columns shrink and only one language button stays visible. New rule:
   - If `EN | FR` fits side by side in a template column, every row shows both buttons.
   - If not, only the focused row shows the buttons, **stacked vertically** (it is tall enough). The other rows show only a compact template marker (no button); the user focuses a row to copy.
4. **Hover highlight.** When the mouse is over a row, that row is highlighted, and the template column under the mouse (header included) is highlighted **with the same colour as the hovered row**. It must stay visible on both alternating colours and on the focused row.
5. **Inline countdown.** After a copy, the 3-second countdown takes the place of that row's template columns: a progress bar over the same width, the seconds left, and the **Cancel** and **Validate now** buttons. The row keeps its height (today the countdown adds a line below the row).

Elements to keep: disabled copy button with a tooltip giving the reason (e.g. "Missing company"); Connection without a profile URL is not clickable; "(no name in the Connections Export)" label; send counter "Sent: 4 in 24 h · 12 in 7 days" with its tooltip advising against more than 20–30 messages/day and 100–150/week.

## Message Template screen

Today: the template list sits above the editor and grows without limit until it eats the screen; each entry takes a full line.

New layout, split in two:

- **Left: a narrow vertical list**, scrolling on its own, plus the **+ Add** button. At 10 Message Templates, + Add is disabled with the hint "You can have at most 10 Message Templates". Each entry shows:
  - the name, at most 2 lines;
  - two small EN / FR badges: filled when that Language Version is written, outlined when missing;
  - a warning dot (with a tooltip) when the template has a problem: no version, or an unknown placeholder such as `{fistName}`.
  - The selected entry is highlighted.
- **Right: everything else**, for the selected template: Name field (with its error, e.g. a duplicate name), Delete button, EN / FR tabs, text editor, error messages ("Unknown placeholder: {fistName}", "Write an EN or FR version to save this Message Template."), and the live preview ("Preview for Ada Lovelace" + the filled Message).

## States to show

For each version, in light and dark:

- No Connections yet: "Import Connections Export…" button and "or drop Connections.csv on this window".
- Pending list with ~10 Message Templates: alternating rows, focused row, hover highlight, one row in countdown, one disabled copy button.
- Pending list with 1–3 Message Templates (EN and FR side by side on every row).
- Messaged list.
- Notice bar: one info, one error.
- Reset dialog (choose new export / clear Messaged marks / cancel) and the dropped-file Reset dialog (replace / cancel).
- Message Template screen: normal, with errors, at the 10-template limit, delete confirmation dialog, and with no template yet.

## UI copy

The app is in English and French; keep the existing wording. Full text: `shared/src/jvmMain/composeResources/values/strings.xml` (EN) and `values-fr/strings.xml` (FR). Check that your layout fits the longer French strings.
