# Pourquoi un import par ressource (`Res.string.cancel`) ?

Question : avec Compose Multiplatform Resources, chaque chaîne demande sa propre ligne `import linkedinnewyearhelper.shared.generated.resources.cancel`, en plus de `...resources.Res`. Sur Android, `import ...R` suffit pour `R.string.cancel`. Pourquoi, et quelles alternatives ?

Recherche du 2026-12-30, sur le plugin Compose Multiplatform **1.13.0** (même commit et même abréviation `SRC` que [compose-resources-generateresclass.md](compose-resources-generateresclass.md), qui couvre déjà `generateResClass`, `publicResClass` et `packageOfResClass`).

## 1. Pourquoi : les accesseurs sont des propriétés d'extension, pas des membres de `Res`

- **Ce qui est généré ici** (`shared/build/generated/compose/resourceGenerator/kotlin/`, lu le 2026-12-30) :
  - `commonResClass/.../Res.kt` : `internal object Res { ... public object string ... }`. L'objet `Res.string` est **vide**.
  - `jvmMainResourceAccessors/.../String0.jvmMain.kt` : les 34 chaînes, chacune en propriété d'extension de premier niveau du paquet :

    ```kotlin
    internal val Res.string.cancel: StringResource by lazy { StringResource("string:cancel", "cancel", setOf(...)) }
    ```
- **Conséquence Kotlin** : une propriété d'extension de premier niveau est une déclaration du paquet, pas un membre de `Res`. Importer `Res` ne l'importe pas, il faut l'importer elle-même, par son nom ou par `*`. Sur Android, `R.string.cancel` est un champ statique de la classe `R.string`, donc `import R` suffit.
- **Le code du générateur** : `PropertySpec.builder(resName, ...).receiver(ClassName(packageName, resClassName, type.accessorName))`, écrit dans des fichiers de 100 accesseurs au plus (`ITEMS_PER_FILE_LIMIT = 100`, fichiers `String0`, `String1`, ...) ([`SRC/resources/GeneratedResClassSpec.kt#L259-L363`](https://github.com/JetBrains/compose-multiplatform/blob/194f46f6e01532c2508ac4c48ce15ea421997dee/gradle-plugins/compose/src/main/kotlin/org/jetbrains/compose/resources/GeneratedResClassSpec.kt#L259-L363)).
- **La raison, écrite dans ce même fichier** (L259-L266) : « if all accessors are generated in a single object then a build may fail with: `MethodTooLargeException: Method too large: Res$drawable.<clinit>` [...] if accessor initializers are extracted from the single object but located in the same file then a build may fail with: `ClassTooLargeException: Class too large: Res$drawable` ». Un gros objet unique dépasse les limites de taille de méthode/classe du bytecode JVM.
- **Historique** : bug [#4285](https://github.com/JetBrains/compose-multiplatform/issues/4285) « MethodTooLargeException with huge icon pack », corrigé par la PR [#4294](https://github.com/JetBrains/compose-multiplatform/pull/4294) : « Instead of object properties there are being generated extension properties in different files ». Elle annonce le breaking change de la **1.6.0-rc02** (février 2024, [CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md)) : « When the resource library is used, resources should be imported explicitly », avec comme migration rapide `import <modulePackage>.generated.resources.*`.
- **Doc officielle** : elle montre l'import par nom, `import project.shared.generated.resources.Res` puis `import project.shared.generated.resources.example_image` ([Access and usage](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-usage.html)). Elle n'explique pas pourquoi et ne parle pas de l'import `*` (non documenté sur cette page).
- **Non confirmé par une source primaire** : un gain de temps de compilation ou d'incrémentalité. Ni la PR ni le code ne le mentionnent, seule la limite de taille JVM est citée.

## 2. Alternatives

- **Import `*` : `import linkedinnewyearhelper.shared.generated.resources.*`.** C'est la migration proposée par JetBrains (PR #4294 et CHANGELOG ci-dessus). Une ligne par fichier, couvre `Res` et tous les accesseurs. Inconvénients :
  - l'IDE ne peut plus signaler un accesseur importé mais inutilisé ;
  - tout le paquet est en portée (chaînes, maps `allStringResources`, etc.). Risque de collision faible, les accesseurs n'existent que sur le récepteur `Res.string` (déduction du code généré).
- **Option Gradle `compose.resources { }` : aucune.** Le DSL 1.13.0 n'expose que `publicResClass`, `packageOfResClass`, `nameOfResClass`, `generateResClass` et `customDirectory` ([`SRC/resources/ResourcesDSL.kt`](https://github.com/JetBrains/compose-multiplatform/blob/194f46f6e01532c2508ac4c48ce15ea421997dee/gradle-plugins/compose/src/main/kotlin/org/jetbrains/compose/resources/ResourcesDSL.kt)). Aucune ne régénère des membres de `Res` à la place des extensions. Changer `packageOfResClass` ne raccourcit que le chemin des imports.
- **Laisser faire l'IDE.** Les imports par nom sont ajoutés à l'écriture (auto-import / Alt+Entrée) : c'est ce qui produit les longues listes actuelles. Le réglage Kotlin *Settings > Editor > Code Style > Kotlin > Imports* propose « Use import with '\*' if at least <n> names used » et une liste « Packages to Use Import with '\*' » ([IntelliJ IDEA, Code style Kotlin](https://www.jetbrains.com/help/idea/code-style-kotlin.html)). Ajouter `linkedinnewyearhelper.shared.generated.resources` à cette liste fait passer *Optimize Imports* au `*` pour ce seul paquet. Ce réglage se trouve dans `.idea/codeStyles/`, absent du dépôt aujourd'hui : il faudrait le versionner pour qu'il vaille pour tous. La valeur par défaut de <n> n'est pas donnée par cette page (non confirmé).

## Verdict

- **Pourquoi** : depuis la 1.6.0-rc02, chaque ressource est une propriété d'extension de premier niveau (`val Res.string.cancel`), répartie en fichiers de 100, pour éviter `MethodTooLargeException`/`ClassTooLargeException` sur les gros projets. Une extension s'importe à part, d'où une ligne par ressource.
- **Recommandation pour ce projet** : `import linkedinnewyearhelper.shared.generated.resources.*` dans les fichiers qui utilisent des ressources (12 fichiers de `view/`, jusqu'à 14 imports dans `AppScreen.kt`). C'est la forme officielle de migration, et avec 34 chaînes dans un seul paquet généré, perdre le signalement des imports inutilisés ne coûte presque rien. Pour que l'IDE ne revienne pas aux imports par nom, ajouter le paquet à « Packages to Use Import with '\*' » et versionner `.idea/codeStyles/`. Sinon, garder les imports par nom : ils marchent aussi, ce n'est que du bruit.
