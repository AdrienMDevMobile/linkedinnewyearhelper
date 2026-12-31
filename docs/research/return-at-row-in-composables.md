# Is `return@Row` inside `TemplatesScreenUi` good practice?

Question: `TemplatesScreenUi` (`shared/src/jvmMain/kotlin/com/example/linkedinnewyearhelper/view/view/templates/TemplatesScreen.kt`) exits the `Row` content early with `return@Row` when no template is selected. Is that correct and idiomatic?

Researched 2026-12-31, against Kotlin 2.5.0 and Compose Multiplatform 1.13.0 (from `gradle/libs.versions.toml`).

## The code

```kotlin
Row(...) {
    TemplateList(...)
    if (template == null) {
        Column(...) { /* empty-state title + text */ }
        return@Row
    }
    Column(...) { /* editor, uses the smart-cast non-null `template` */ }
}

if (state.confirmDelete) TemplateDeleteAlertDialog(...)
```

`return@Row` ends only the `Row` content lambda. The code after the `Row` (the delete dialog) still runs. After the guard, `template` is smart-cast to non-null.

## 1. Kotlin semantics

- `return@label` returns from the lambda only, and the implicit label is "the same name as the function to which the lambda is passed" ([Returns and jumps](https://kotlinlang.org/docs/returns.html)). So `return@Row` is valid, standard Kotlin.
- A bare `return` in a lambda is allowed only if the lambda is passed to an inline function, and then it exits the *enclosing* function ("non-local return") ([Inline functions, Returns](https://kotlinlang.org/docs/inline-functions.html#returns)).

## 2. `Row` is inline

- `Row` is declared `@Composable public inline fun Row(..., content: @Composable RowScope.() -> Unit)`, and its body passes `{ RowScopeInstance.content() }` to `Layout` ([Row.kt](https://github.com/androidx/androidx/blob/androidx-main/compose/foundation/foundation-layout/src/commonMain/kotlin/androidx/compose/foundation/layout/Row.kt)).
- That `Layout` overload is also `inline`, with a plain (not `noinline`/`crossinline`) `content` parameter, forwarded to `ReusableComposeNode` ([Layout.kt](https://github.com/androidx/androidx/blob/androidx-main/compose/ui/ui/src/commonMain/kotlin/androidx/compose/ui/layout/Layout.kt)).
- Consequence: a bare `return` would compile here and would exit `TemplatesScreenUi` itself, silently skipping the `confirmDelete` dialog. `return@Row` is the right form if an early exit is used at all. The label is required for correctness, not just style.

## 3. Compose compiler and runtime

- Composable identity is the call site, and conditional calls are normal: "Each call has a unique call site and source position, which the compiler will use to uniquely identify it" ([Lifecycle of composables](https://developer.android.com/develop/ui/compose/lifecycle)). An early return and an `if/else` both produce two distinct call sites for the two `Column`s, so identity and recomposition behave the same.
- Early returns from inline composable lambdas needed dedicated compiler support and had bugs in older versions: "Fix ability to return early from inline composable functions" (1.4.0-alpha01, [b/255350755](https://issuetracker.google.com/issues/255350755)), "Fix Composable inline lambda returns" (1.4.4, [commit](https://android.googlesource.com/platform/frameworks/support/+/dea72172bafc5dd895caced9545a05f99f04ff19)), "Fix Compose runtime crash when `return@` is used" (1.5.6, [b/315821171](https://issuetracker.google.com/issues/315821171)) ([Compose Compiler release notes](https://developer.android.com/jetpack/androidx/releases/compose-compiler)). All are long fixed in the Kotlin 2.x compiler plugin this project uses.
- The current compiler handles it explicitly: `visitReturn` calls `encounteredReturn`, which walks up the scopes, sets `hasInlineEarlyReturn` on inlined composable lambdas and emits the group ends (or `irEndToMarker`) before the return. `asSourceOrEarlyExitGroup` adds a group around an inlined lambda when `scope.hasInlineEarlyReturn`. Comment: "we want to push an end call for any early returns/jumps" ([ComposableFunctionBodyTransformer.kt](https://github.com/JetBrains/kotlin/blob/master/plugins/compose/compiler-hosted/src/main/java/androidx/compose/compiler/plugins/kotlin/lower/ComposableFunctionBodyTransformer.kt)).
- Performance: the only cost is that extra group around the inlined `Row` content, plus a few group-end calls. On a screen with a handful of nodes this is negligible. No skipping concern: skipping applies to restartable composable functions ([Lifecycle, Skipping](https://developer.android.com/develop/ui/compose/lifecycle#skipping)), and the inlined `Row` lambda is not one either way.

## 4. Style guidance

- The Compose API guidelines ([compose-api-guidelines.md](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-api-guidelines.md)) and component guidelines ([compose-component-api-guidelines.md](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-component-api-guidelines.md)) say nothing about early returns or `return@` in composables. The component guidelines' own examples switch layouts with plain `if (checked) { ... } else { ... }`.
- Kotlin coding conventions: "Avoid using multiple labeled returns in a lambda. Consider restructuring the lambda so that it will have a single exit point." and "Do not use a labeled return for the last statement in a lambda." Also "Prefer using `if` for binary conditions" ([Coding conventions, Idiomatic use of language features](https://kotlinlang.org/docs/coding-conventions.html)). This code has a single labeled return that is not the last statement, so it does not break the rule, but it is the pattern the rule nudges away from.

## Verdict

It is correct and safe: valid Kotlin, the label is needed (a bare `return` would skip the delete dialog), and the current Compose compiler handles early returns from inline composable lambdas with no measurable cost. It is not wrong style either. But it is a guard clause in declarative UI code: the screen has exactly two states (empty / editing), and an `if/else` shows both siblings at the same level, needs no label, keeps a single exit point (as the Kotlin conventions suggest), and still smart-casts `template`. The change is small and optional:

```kotlin
// before
if (template == null) {
    Column(...) { /* empty state */ }
    return@Row
}
Column(...) { /* editor */ }

// after
if (template == null) {
    Column(...) { /* empty state */ }
} else {
    Column(...) { /* editor */ }
}
```

The early return reads better only when the editor branch is long and deeply nested. If that is the worry, moving the editor `Column` into a private `TemplateEditor(template, ...)` composable fixes it better than a guard clause does.
