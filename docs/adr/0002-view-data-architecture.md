# Two layers, View and Data, with one ViewModel per area

The single `AppModel` mixed UI state, business rules and file IO. It is split into two packages of `shared`:

- **`data/`**: the models (`Connection`, `MessageTemplate`, `Language`), the business rules as pure functions (`Rules.kt`: placeholders, copy blocking, name rules, Pending/Messaged order, send counter, Connections Export parsing), and the repositories: an interface plus its file implementation (`ConnectionRepository` / `FileConnectionRepository`, `TemplateRepository` / `FileTemplateRepository`).
- **`view/`**: the composables and three `androidx.lifecycle.ViewModel`s: `HelperViewModel` (everything outside the tabs: tab choice, notice banner, Import, Reset), `ConnectionsViewModel`, `TemplatesViewModel`.

## Rules

- Repositories are the single source of truth and are observable: they expose `StateFlow`s and `suspend` writes running on an injected dispatcher (`Dispatchers.IO` in the app). Both tabs share the one `TemplateRepository`, so a template edit shows at once in the Connections copy columns.
- Each ViewModel exposes one `StateFlow<XxxUiState>` built with `combine(...).stateIn(...)`; composables read it with `collectAsState()` and call ViewModel functions, never a repository.
- All screen state lives in its ViewModel, except purely visual details: text field buffers and cursor (a `TextField` must be updated synchronously), focus, and the per-frame progress bar animation.
- The Messaged countdown is an interaction timer, so it lives in `ConnectionsViewModel`; it stops on `ConnectionRepository.resets`, emitted before every Import and Reset.
- No DI library: `main.kt` builds the repositories, `App` gets the ViewModels with `viewModel { }`. ViewModels take their `CoroutineScope` as a constructor parameter so tests can pass the test scope.
- No fake repositories in tests: repositories and ViewModels are tested on the real file implementations in a temp folder; pure rules are tested directly.

## Considered

- One `AppViewModel`: less code, but the issue asked for per-screen ViewModels, and observable repositories make the split cheap.
- A third, read-only template repository for the Connections tab: rejected, two sources of the same templates would need syncing.
- Compose `mutableStateOf` in ViewModels: rejected once repositories emit flows, since every ViewModel would have to copy them into state by hand.
