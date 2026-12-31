## Choice of technology :

if KMP can do all this, we choose it for conviniency

### Can Compose Multiplatform (desktop / JVM) do it?

Yes. A desktop target runs on the JVM, so every requirement maps to a long-stable JDK API.

| Requirement | How | Certainty |
|---|---|---|
| Receive a CSV file | `java.awt.FileDialog` (native macOS picker) + drag-and-drop on the window (`Modifier.dragAndDropTarget` reading `awtTransferable` / `javaFileListFlavor`). | Certain (picker); drag-and-drop API is `@Experimental` (opt-in) but compiles in the spike |
| Parse the CSV correctly | Real CSV library (Apache Commons CSV). No hand-rolled comma split: LinkedIn positions contain commas (`"CTO, Founder"`). | Certain |
| Show it nicely | `LazyColumn`, one row/card per Connection; smooth with thousands of rows. | Certain |
| Open links in the web browser | `LocalUriHandler.current.openUri(url)` → `java.awt.Desktop.browse()` → default browser. | Certain on macOS / Windows (may be unsupported on bare Linux) |
| Copy text to clipboard | `Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)` (or Compose clipboard API). | Certain |

Proven by the throwaway spike on branch `spike/desktop-capabilities` (commit `d9edfb1`), kept out of `main`.

### Decisions so far

- **Platform**: Compose Multiplatform, desktop (JVM) target only.
- **Distribution**: `./gradlew run` for now; a `.dmg` (Compose `nativeDistributions`) later.
- **Input**: LinkedIn Connections Export (`Connections.csv`) only for the MVP; skip the note lines, find columns by header name. Confirmed headers: `First Name,Last Name,URL,Email Address,Company,Position,Connected On`.
- **CSV parsing**: Apache Commons CSV. Compatible with `.dmg` packaging (verified: spike `packageDmg` builds), but it needs the `java.sql` JDK module, so `nativeDistributions` must declare `modules("java.instrument", "java.sql", "jdk.unsupported")` (output of `./gradlew suggestRuntimeModules`).
- **Placeholders**: `{firstName}`, `{lastName}`, `{company}`.
- **Storage**: plain files, no database, no kotlinx.serialization. Data folder `~/Library/Application Support/LinkedInNewYearHelper/` (a `.dmg`-installed app cannot write inside its own `.app`):
  - `connections.csv`, written with Commons CSV: `firstName,lastName,url,company,messagedAt,position` (empty `messagedAt` = Pending). Files saved before v2 have no `position` column and still load, with an empty position.
  - `templates/<name>/EN.txt` and `templates/<name>/FR.txt`, one folder per Message Template (max 10; name = letters, digits, space, `-`, `_`, ≤ 30 chars).
  - "Open data folder" button reveals it in Finder, which is how templates are exported.
- **Drag-and-drop**: Compose `Modifier.dragAndDropTarget` (experimental API); fallback is AWT `DropTarget` if it changes.
- **Tooltips**: Compose Material 3 tooltips on hover (not yet tested in the spike).
