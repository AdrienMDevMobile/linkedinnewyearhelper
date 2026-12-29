## Project

Desktop app to message LinkedIn Connections for the new year: import the Connections Export, fill a Message Template, open each profile and copy the Message.

- **Desktop (JVM) only**, despite living in Android Studio: no Android target, APIs or skills. Why: `docs/adr/0001-compose-desktop-not-android.md`.
- Modules: `shared` (UI + logic, Compose Multiplatform) and `desktopApp` (entry point).
- In `shared`: `data/` (models, pure business rules, observable repositories) and `view/` (composables + one ViewModel per area exposing a `StateFlow` UiState). Composables never call a repository. Rules: `docs/adr/0002-view-data-architecture.md`.
- Run: `./gradlew :desktopApp:run`. Test: `./gradlew :shared:jvmTest`.
- Before adding a library, storage, CSV parsing or packaging: read `docs/technology-choice.md` (decisions already made, e.g. `.dmg` needs the `java.sql` module).

## Agent skills

### Issue tracker

Issues are tracked in GitHub Issues (AdrienMDevMobile/linkedinnewyearhelper) via the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.
