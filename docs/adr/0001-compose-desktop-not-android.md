# Compose Multiplatform desktop app, not an Android app

The project lives in Android Studio, but the app is a Compose Multiplatform **desktop (JVM)** app, not an Android app. Messaging hundreds of LinkedIn Connections one by one (open profile in the browser, paste a Message, repeat) is far faster on a computer with a keyboard and a real browser. Every required capability (file picker and drag-and-drop for the Connections Export, CSV parsing, opening links in the default browser, clipboard) maps to stable JDK/AWT APIs, which a throwaway spike verified, including building a `.dmg`.

## Consequences

- Storage is plain files in the OS user data folder (`~/Library/Application Support/LinkedInNewYearHelper/` on macOS), because an installed `.dmg` app cannot write inside its own bundle.
- The `.dmg` must declare the `java.sql` JDK module, which Apache Commons CSV needs; without it, packaging succeeds but parsing crashes at runtime.
- Adding an Android target later is possible but would need an Android replacement for the AWT file picker, clipboard and drag-and-drop.
