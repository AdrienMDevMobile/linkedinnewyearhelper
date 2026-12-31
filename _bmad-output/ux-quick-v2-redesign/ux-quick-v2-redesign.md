---
title: "New Year Helper v2 redesign"
template: ux-quick
label: "Quick UX Spec"
version: 1.0.0
status: draft
created: 2026-12-31
updated: 2026-12-31
companions: [EXPERIENCE.md, DESIGN.md]
sources:
  - ../../docs/design-brief-v2.md
  - ../../GLOSSARY.md
  - ../../shared/src/jvmMain/composeResources/values/strings.xml
  - ../../shared/src/jvmMain/composeResources/values-fr/strings.xml
---

# New Year Helper v2 redesign

## Table of Contents

- [Goal and surfaces](#goal-and-surfaces): versions, screens, files
- [Key flow](#key-flow): focus, copy, countdown, next
- [States and microcopy](#states-and-microcopy): state list, new strings
- [Visual direction and mockups](#visual-direction-and-mockups): slate + teal, mockup link
- [Open questions](#open-questions)

## Goal and surfaces

Portfolio polish plus usability fixes for the macOS app (Compose Multiplatform, Material 3), following [the v2 design brief](../../docs/design-brief-v2.md). There are two screens, Connections and Message Template, in three versions: **Tabs** (baseline), **Sidebar** (sidebar, which becomes a rail under 1200 dp) and **Free** (focus mode: queue plus a focused Connection card). Each comes in light/dark and EN/FR.

- Behaviour and copy: [EXPERIENCE.md](EXPERIENCE.md). It wins on conflict.
- Tokens (M3 colour roles, type scale, shapes): [DESIGN.md](DESIGN.md)
- Interactive mockup: [mockups/new-year-helper-v2.html](mockups/new-year-helper-v2.html)

## Key flow

The focused Connection (top row by default; click or ↑/↓ to change it) shows its copy buttons. Copying replaces that row's template cells with a 3-second countdown (Cancel / Validate now). At the same moment the focus moves to the next row (or the one above if it was last; it stays put if it was the only one). When the countdown ends, the Connection is marked Messaged. Cancel puts the focus back on the cancelled row. Full flow: [EXPERIENCE.md#key-flow](EXPERIENCE.md#key-flow).

## States and microcopy

Every state in the brief is in the mockup's State menu, for each version, theme and language. The state table is at [EXPERIENCE.md#state-patterns](EXPERIENCE.md#state-patterns). Existing wording is kept. 20 new EN/FR strings (copy-blocked reasons, tooltips, countdown label, empty template state, and notices and name errors that are hardcoded in English today) are listed in [EXPERIENCE.md#new-strings](EXPERIENCE.md#new-strings).

## Visual direction and mockups

Slate neutrals, teal `primary`, `secondaryContainer` for selection and focus, and a single translucent `primary` overlay for hover. Stock M3 components and type scale. Copy buttons use `shapes.small`, which looks calmer than pills across 10 columns. AA contrast was checked on the key pairs in both themes ([DESIGN.md#colors](DESIGN.md#colors)).

The mockup is one HTML file. Every window is live: rows focus, hover highlights the row and column, copy runs the countdown, and the dialogs and editor work.

## Open questions

| # | Question | Default in the mockup | Owner |
|---|---|---|---|
| 1 | Messaged view with 10 Message Templates: with no focused row, no copy buttons show (markers only). Is that OK, or should a click focus a row there too? | Markers only | Adrien |
| 2 | ~~Should copying from a non-focused row also focus it?~~ Decided 2026-12-31: focus moves past the copied row when the copy is clicked; Cancel brings it back (EXPERIENCE.md TBL-5, TBL-6, TBL-15) | — | Adrien |
| 3 | Font: system default, or bundle Inter (about 300 KB)? | System default | Adrien |
| 4 | Sidebar becomes an 80 dp rail under 1200 dp. Otherwise, 10 template columns don't fit at 1000 dp. (Sidebar chosen 2026-12-31.) | Rail | Adrien |
| 5 | Free version: the card replaces the "taller focused row" and the column hover. Acceptable for a layout of my choice? | Yes | Adrien |
| 6 | New strings need `data/` to return codes or values instead of English text (`Message.kt`, `MessageTemplateName.kt`, `HelperViewModel`). Is that in the v2 scope? | Listed as new copy | Adrien |
