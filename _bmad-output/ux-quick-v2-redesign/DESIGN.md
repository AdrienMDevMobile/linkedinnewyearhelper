---
name: New Year Helper v2
description: Neutral, professional Material 3 theme (slate neutrals, teal primary, amber tertiary) for a dense macOS desktop work list.
status: draft
updated: 2026-12-31
colors:
  # Light ColorScheme (lightColorScheme(...))
  primary: '#00696B'
  on-primary: '#FFFFFF'
  primary-container: '#9CF1F0'
  on-primary-container: '#004F51'
  secondary: '#4A6363'
  on-secondary: '#FFFFFF'
  secondary-container: '#CCE8E7'
  on-secondary-container: '#2F4A4A'
  tertiary: '#7C5800'
  on-tertiary: '#FFFFFF'
  tertiary-container: '#FFDEA6'
  on-tertiary-container: '#5E4200'
  error: '#BA1A1A'
  on-error: '#FFFFFF'
  error-container: '#FFDAD6'
  on-error-container: '#93000A'
  surface: '#F8FAFB'
  on-surface: '#191C1E'
  on-surface-variant: '#41484D'
  outline: '#71787E'
  outline-variant: '#C1C7CE'
  surface-container-lowest: '#FFFFFF'
  surface-container-low: '#F2F4F6'
  surface-container: '#ECEEF1'
  surface-container-high: '#E6E8EB'
  surface-container-highest: '#E0E3E6'
  inverse-surface: '#2E3133'
  inverse-on-surface: '#EFF1F3'
  inverse-primary: '#80D5D4'
  scrim: '#000000'
  # Dark ColorScheme (darkColorScheme(...))
  primary-dark: '#80D5D4'
  on-primary-dark: '#003737'
  primary-container-dark: '#004F51'
  on-primary-container-dark: '#9CF1F0'
  secondary-dark: '#B0CCCB'
  on-secondary-dark: '#1B3534'
  secondary-container-dark: '#324B4B'
  on-secondary-container-dark: '#CCE8E7'
  tertiary-dark: '#F0BF5C'
  on-tertiary-dark: '#412D00'
  tertiary-container-dark: '#5E4200'
  on-tertiary-container-dark: '#FFDEA6'
  error-dark: '#FFB4AB'
  on-error-dark: '#690005'
  error-container-dark: '#93000A'
  on-error-container-dark: '#FFDAD6'
  surface-dark: '#101416'
  on-surface-dark: '#E0E3E6'
  on-surface-variant-dark: '#C1C7CE'
  outline-dark: '#8B9198'
  outline-variant-dark: '#41484D'
  surface-container-lowest-dark: '#0B0F11'
  surface-container-low-dark: '#191C1E'
  surface-container-dark: '#1D2022'
  surface-container-high-dark: '#272A2D'
  surface-container-highest-dark: '#323538'
  inverse-surface-dark: '#E0E3E6'
  inverse-on-surface-dark: '#2E3133'
  inverse-primary-dark: '#00696B'
  scrim-dark: '#000000'
typography:
  family: { note: 'FontFamily.Default (system font). Optional: bundle Inter in composeResources/font. See open questions.' }
  headlineSmall: { note: 'M3 headlineSmall 24/32' }
  titleLarge: { note: 'M3 titleLarge 22/28' }
  titleMedium: { note: 'M3 titleMedium 16/24 w500' }
  titleSmall: { note: 'M3 titleSmall 14/20 w500' }
  bodyLarge: { note: 'M3 bodyLarge 16/24' }
  bodyMedium: { note: 'M3 bodyMedium 14/20' }
  bodySmall: { note: 'M3 bodySmall 12/16' }
  labelLarge: { note: 'M3 labelLarge 14/20 w500' }
  labelMedium: { note: 'M3 labelMedium 12/16 w500' }
  labelSmall: { note: 'M3 labelSmall 11/16 w500' }
rounded:
  extraSmall: 4px
  small: 8px
  medium: 12px
  large: 16px
  extraLarge: 28px
  full: 9999px
spacing:
  '1': 4px
  '2': 8px
  '3': 12px
  '4': 16px
  '6': 24px
  window-padding: 24px
  row-height: 40px
  row-height-focused: 76px
  row-height-messaged: 52px
  connection-column-min: 280px
  template-column-max: 180px
  template-column-min: 56px
  template-column-fits: 112px
  template-list-width: 248px
  sidebar-width: 220px
  rail-width: 80px
  queue-width: 320px
components:
  row-even: { background: '{colors.surface-container-lowest}' }
  row-odd: { background: '{colors.surface-container}' }
  row-focused: { background: '{colors.secondary-container}', content: '{colors.on-secondary-container}', accent-bar: '4px {colors.primary} at start edge', height: '{spacing.row-height-focused}' }
  row-hover: { overlay: '{colors.primary} at 12% (light) / 16% (dark)', applies-to: 'hovered row + hovered template column incl. header, same overlay' }
  table-header: { background: '{colors.surface-container-high}', content: '{colors.on-surface-variant}', type: '{typography.labelMedium}' }
  copy-button: { shape: '{rounded.small}', height: '28px', min-width: '44px', style: 'OutlinedButton', type: '{typography.labelMedium}' }
  copy-button-focused-row: { height: '36px', style: 'Button (filled, {colors.primary})' }
  copy-button-disabled: { style: 'M3 disabled (on-surface 12% container, 38% content)', tooltip: 'reason, always' }
  template-marker: { border: '1px {colors.outline-variant}', shape: '{rounded.extraSmall}', content: '{colors.on-surface-variant}', type: '{typography.labelSmall}', unavailable: 'line-through' }
  countdown-track: { track: '{colors.outline-variant}', indicator: '{colors.primary}', height: '4px' }
  focus-ring: { stroke: '3px {colors.primary}', offset: '2px' }
  notice-info: { background: '{colors.secondary-container}', content: '{colors.on-secondary-container}', icon: info, shape: '{rounded.medium}' }
  notice-error: { background: '{colors.error-container}', content: '{colors.on-error-container}', icon: error, shape: '{rounded.medium}' }
  send-counter: { background: '{colors.surface-container-high}', shape: '{rounded.medium}', elevation: '3dp shadow', type: '{typography.bodyMedium}' }
  template-list: { background: '{colors.surface-container-low}', shape: '{rounded.large}', width: '{spacing.template-list-width}' }
  template-item-selected: { background: '{colors.secondary-container}', content: '{colors.on-secondary-container}', shape: '{rounded.medium}' }
  version-badge-written: { background: '{colors.primary}', content: '{colors.on-primary}', shape: '{rounded.extraSmall}', type: '{typography.labelSmall}' }
  version-badge-missing: { border: '1px {colors.outline}', content: '{colors.on-surface-variant}', shape: '{rounded.extraSmall}' }
  warning-dot: { size: '8px', color: '{colors.error}', tooltip: required }
  dialog: { background: '{colors.surface-container-high}', shape: '{rounded.extraLarge}', scrim: '{colors.scrim} at 32%' }
  nav-selected: { background: '{colors.secondary-container}', content: '{colors.on-secondary-container}', shape: '{rounded.full}' }
---

# New Year Helper v2 — DESIGN.md

Interactive reference: [mockups/new-year-helper-v2.html](mockups/new-year-helper-v2.html). Behaviour lives in [EXPERIENCE.md](EXPERIENCE.md).

## Brand & Style

A quiet work tool. Slate neutrals carry the screen, teal marks the one thing to act on, and amber is reserved. No LinkedIn blue, no festive decoration: the New Year is in the words of the Messages, not in the chrome. Stock Material 3 components with a custom `ColorScheme`. No custom design system.

## Colors

Every colour is a Material 3 role. Frontmatter keys map 1:1 to `ColorScheme` fields (kebab-case → camelCase, `-dark` → `darkColorScheme`). The theme follows macOS through `isSystemInDarkTheme()`.

- `primary` is used only for actions and current position: copy buttons on the focused row, links to profiles, the focused row's accent bar, the progress indicator and the focus ring.
- `secondaryContainer` marks a selection: the focused Connection, the selected Message Template, the selected nav item and segment, and the info notice.
- `surfaceContainerLowest` / `surfaceContainer` are the two alternating row colours. They stay distinct in both themes.
- Hover is one translucent `primary` overlay (12% light, 16% dark), drawn on top of whatever is under it. That keeps it visible on both row colours and on the focused row. Row and column use the same overlay, and the cell where they cross is not painted twice.
- `error` is used for name errors, editor errors, the warning dot and the destructive Delete button. `tertiary` is defined for completeness and not used in v2.
- Contrast (WCAG AA) was checked for: `primary`/`surface` 6.2:1 (dark 10.9), `onSecondaryContainer`/`secondaryContainer` 7.4 (7.3), `primary`/`secondaryContainer` (link on focused row) 5.0 (5.5), `onSurfaceVariant`/`surfaceContainerLow` 8.4 (10.1), `error`/`surface` 6.2 (10.9), `onErrorContainer`/`errorContainer` 7.2 (7.2), `outline`/`surface` 4.3 (5.8, UI ≥ 3:1).

## Typography

Stock M3 type scale, no overrides.

| Use | Token |
|---|---|
| Connection name, normal row | `bodyMedium` |
| Connection name, focused row | `titleMedium` |
| Position · company (focused row) | `bodyMedium`, `onSecondaryContainer` |
| "Messaged <date>" | `bodySmall`, `onSurfaceVariant` |
| Table header, template column names | `labelMedium`, 2 lines max, words broken (`Hyphens.Auto`) rather than clipped, tooltip with the full name |
| Copy buttons | `labelMedium` (`labelLarge` in the Free card) |
| Template marker, EN/FR badges | `labelSmall` |
| Template list entry name | `titleSmall`, 2 lines max |
| Dialog title | `headlineSmall` |
| Free card name | `headlineSmall` |
| Empty states | `titleLarge` + `bodyMedium` |

## Layout & Spacing

- Minimum window 1000×650 dp. Window padding is 24 dp.
- Connections table: the Connection column is at least 280 dp. Each template column gets `(available − 280) / n`, clamped between 56 and 180 dp, where `available` already excludes the vertical scrollbar. When the column is **112 dp or wider**, EN | FR sit side by side on every row. Below that, the table switches to compact mode (see EXPERIENCE.md).
- Rows are 40 dp; the focused row is 76 dp; Messaged rows are 52 dp (two lines).
- Message Template screen: a 248 dp list, a 24 dp gap, then the editor takes the rest.
- Sidebar version: a 220 dp sidebar at a window width of 1200 dp or more, an 80 dp rail below that.
- Free version: a 320 dp queue, a 16 dp gap, then the card.

## Elevation & Depth

The layout is flat and tonal. Only the floating send counter (3 dp shadow) and dialogs (M3 default) cast shadows. The table, template list and Free card are separated by tonal surfaces and a 1 dp `outlineVariant` border.

## Shapes

| Element | Token |
|---|---|
| Copy buttons | `small` (8 dp): denser than pills, so 10 columns stay calm |
| Other buttons, segmented buttons, nav items | `full` (M3 default) |
| Table frame, notice, send counter, template entries, preview | `medium` (12 dp) |
| Template list, Free card, empty drop zone | `large` (16 dp) |
| Dialogs | `extraLarge` (28 dp) |
| Badges, markers, tooltips | `extraSmall` (4 dp) |

## Components

- **Focused row.** `secondaryContainer` background, 4 dp `primary` bar on the start edge, 76 dp tall, filled copy buttons 36 dp tall.
- **Keyboard focus ring.** 3 dp `primary` outline with a 2 dp offset around the single control that holds keyboard focus. The focused Connection is a filled row with a bar, never an outline, so the two cannot be confused.
- **Template marker** (compact mode, non-focused rows). The text "EN FR" in a 1 dp `outlineVariant` box. A language that can't be copied is struck through, a cue that doesn't rely on colour. Tooltip: "Select this row to copy its Message".
- **Countdown.** It replaces the template cells of its row: a 4 dp linear indicator, "Messaged in 2 s", then text buttons **Cancel** and **Validate now**, at the row's own height.
- **EN/FR badges.** Filled `primary` when the Language Version is written, outlined when missing (shape plus colour), with a tooltip.
- **Warning dot.** 8 dp `error` dot at the end of a template entry, with a tooltip giving the reason.
- **Notice bar.** Full-width tonal bar under the navigation, with an icon (info or error), the text, and Dismiss.
- **Send counter.** A floating pill bottom-right (Tabs, Free, collapsed Sidebar). In the expanded Sidebar it becomes a card above Open data folder. The advice tooltip is always kept.

## Do's and Don'ts

- Do keep `primary` for "act here". Don't use it for decoration.
- Do keep tooltips on disabled copy buttons (wrap them, as `Hint.kt` does).
- Don't widen copy buttons to fill columns. Make them taller on the focused row.
- Don't add a second hover colour. The column and row overlays must be identical.
- Don't use colour alone: badges change shape, markers strike through, notices carry an icon.
