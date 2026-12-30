# Que faire de `Rules.kt` ? (Single Responsibility)

Question : `shared/src/jvmMain/kotlin/com/example/linkedinnewyearhelper/data/Rules.kt` regroupe toutes les règles métier. Est-ce que cela viole le Single Responsibility Principle, et que faire ?

Recherche du 2026-12-30, sur la branche `refactor/view-data-architecture`.

## 1. Ce que contient `Rules.kt` (83 lignes)

| Fonction | Lignes | Concept du `GLOSSARY.md` | Appelants |
|---|---|---|---|
| `placeholders` (privée) | `Rules.kt:13` | Message Template (placeholders) | `fillMessage`, `copyBlockedReason` |
| `fillMessage` | `Rules.kt:16` | Message | `ConnectionsViewModel.kt:97`, `TemplatesViewModel.kt:67` |
| `unknownPlaceholders` | `Rules.kt:19` | Message Template (placeholders) | `TemplatesViewModel.kt:66` |
| `copyBlockedReason` + `label` (privée) | `Rules.kt:24-31` | Message / Language Version | `ConnectionsViewModel.kt:92` |
| `pending` | `Rules.kt:34` | Pending | `ConnectionsViewModel.kt:72` |
| `messaged` | `Rules.kt:42` | Messaged | `ConnectionsViewModel.kt:72` |
| `messagedWithin` | `Rules.kt:46` | Messaged (compteur d'envois) | `ConnectionsViewModel.kt:77-78` |
| `nameError` + `MAX_NAME`, `NAME` | `Rules.kt:51-62` | Message Template (nom) | `TemplateRepository.kt:22,29`, `TemplatesViewModel.kt:64,82` |
| `parseExport` + `REQUIRED`, `HEADER_LINE` | `Rules.kt:64-83` | Connections Export | `ConnectionRepository.kt:37` |

Aucun appelant dans `desktopApp/`. Toutes les fonctions sont au niveau du package `com.example.linkedinnewyearhelper.data` ; les appelants les importent par package (`ConnectionsViewModel.kt:11-15`, `TemplatesViewModel.kt:11-13`), pas par fichier.

Le test `shared/src/jvmTest/kotlin/com/example/linkedinnewyearhelper/data/RulesTest.kt` (102 lignes) a déjà un test par groupe : parsing de l'Export (`RulesTest.kt:18-40`), Message (`:43-50`), blocage de copie (`:52-60`), noms de Message Template (`:62-74`), ordre Pending/Messaged (`:76-91`), compteur d'envois (`:93-101`). Le fixture `EXPORT` est dans `Fixtures.kt:5`.

## 2. Ce que disent les docs du repo

- L'ADR 0002 prescrit explicitement ce fichier : « the business rules as pure functions (`Rules.kt`: placeholders, copy blocking, name rules, Pending/Messaged order, send counter, Connections Export parsing) » (`docs/adr/0002-view-data-architecture.md:5`). Découper `Rules.kt` demande donc de mettre à jour cette ligne. La décision de fond (règles = fonctions pures dans `data/`, testées directement, `docs/adr/0002-view-data-architecture.md:16`) reste valable : seul le nom de fichier change.
- L'ADR dit aussi que la data source fait « the disk IO (file format, atomic writes, unreadable files kept aside) » (`docs/adr/0002-view-data-architecture.md:11`). Le format de fichier y est donc rangé côté data source, ce qui rend défendable un déplacement de `parseExport` dans `FileConnectionDataSource` (voir option C).
- Les modèles viennent d'être découpés un type par fichier (`Models.kt` supprimé au profit de `data/models/Connection.kt`, `MessageTemplate.kt`, `Language.kt`, `Placeholders.kt`, `MaxTemplates.kt`, commit `3ab2e5e`). `Rules.kt` est le seul fichier « fourre-tout » restant.
- Commons CSV et le module `java.sql` : `docs/technology-choice.md:12,24`, `docs/adr/0001-compose-desktop-not-android.md:8`. `parseExport` est la seule fonction de `Rules.kt` qui dépend d'une librairie (`Rules.kt:8`).

## 3. Sources primaires

**Kotlin, conventions de code** (https://kotlinlang.org/docs/coding-conventions.html, section « Source code organization ») :

- « Placing multiple declarations (classes, top-level functions or properties) in the same Kotlin source file is encouraged as long as these declarations are closely related to each other semantically, and the file size remains reasonable (not exceeding a few hundred lines). »
- « If a file contains multiple classes, or only top-level declarations, choose a name describing what the file contains, and name the file accordingly. »
- « The name of the file should describe what the code in the file does. Therefore, you should avoid using meaningless words such as `Util` in file names. »
- Extensions : « when defining extension functions for a class which are relevant for all clients of this class, put them in the same file with the class itself. [...] Avoid creating files just to hold all extensions of some class. »

**Robert C. Martin, « The Single Responsibility Principle »** (https://blog.cleancoder.com/uncle-bob/2014/05/08/SingleReponsibilityPrinciple.html) :

- « The Single Responsibility Principle (SRP) states that each software module should have one and only one reason to change. »
- « This principle is about people. » et « the reasons for change are _people_. It is _people_ who request changes. »
- « Gather together the things that change for the same reasons. Separate those things that change for different reasons. »

Note : la formulation « responsible to one, and only one, actor » vient du livre *Clean Architecture* (2017), pas de ce billet ; le billet dit la même chose avec « people ».

## 4. Application au code

**Taille** : 83 lignes, bien en dessous des « few hundred lines » de Kotlin. Ce n'est pas un problème de taille.

**Raisons de changer** : il y en a au moins trois, indépendantes.

1. **Le format de LinkedIn** (`parseExport`) : change quand LinkedIn modifie son `Connections.csv` (lignes de notes, noms de colonnes). La « personne » qui impose le changement est extérieure à l'app. C'est aussi la seule fonction liée à Commons CSV. C'est la violation la plus nette.
2. **Le Message Template et son Message** (`fillMessage`, `unknownPlaceholders`, `copyBlockedReason`, `nameError`) : changent quand on ajoute un placeholder (`{position}` figure déjà dans la définition de Connection, `GLOSSARY.md`), ou quand les règles de nommage changent.
3. **Le suivi Pending / Messaged** (`pending`, `messaged`, `messagedWithin`) : changent quand l'ordre de la liste ou le compteur d'envois changent.

Ces groupes ne partagent rien : aucune fonction d'un groupe n'appelle une fonction d'un autre (seul `placeholders` est partagé, et uniquement dans le groupe 2).

**Verdict** : au sens strict de Martin, l'app a un seul utilisateur et un seul développeur, donc la violation est faible en pratique. Le vrai défaut est celui que pointe la convention Kotlin : « Rules » ne décrit pas ce que fait le fichier, c'est l'équivalent de `Util`. Le contenu n'est pas « closely related semantically ». Découper par concept du glossaire règle les deux points à la fois.

## 5. Options

| Option | Ce que c'est | Pour | Contre |
|---|---|---|---|
| **A. Garder `Rules.kt`** | Rien | Zéro diff, prescrit par l'ADR 0002 | Nom « fourre-tout » contraire à la convention Kotlin ; trois raisons de changer dans un fichier |
| **B. Découper par concept du glossaire** (recommandé) | Déplacer les fonctions telles quelles dans 4 fichiers du même package `data` | Pur déplacement : signatures, package et imports des appelants inchangés (imports par package) ; chaque fichier porte un nom du glossaire | 4 fichiers au lieu d'un ; une ligne d'ADR à modifier |
| **C. Comme B, mais `parseExport` dans `FileConnectionDataSource`** | `readExport(file)` renverrait `List<Connection>` | Le format de fichier est rangé côté data source par l'ADR (`0002:11`) ; Commons CSV au même endroit que l'écriture de `connections.csv` | Les tests de parsing passeraient par des fichiers ; `ConnectionRepository.import` change ; la data source cesse d'être « IO seulement » |
| **D. Extensions / membres sur les modèles** | `Connection.fill(...)`, `List<Connection>.pending(...)`, etc. dans `data/models/` | Découvrable par autocomplétion | Change tous les appelants ; les modèles, qui viennent d'être réduits à des données, porteraient les règles et Commons CSV ; Kotlin déconseille de créer des fichiers « just to hold all extensions » |

## Recommandation

**Option B**, pur déplacement, sans changer une seule signature.

Fichiers cibles dans `shared/src/jvmMain/kotlin/com/example/linkedinnewyearhelper/data/` :

| Nouveau fichier | Contenu déplacé depuis `Rules.kt` |
|---|---|
| `Message.kt` | `placeholders` (privée), `fillMessage`, `unknownPlaceholders`, `copyBlockedReason`, `label` (privée) |
| `MessageTemplateName.kt` | `MAX_NAME`, `NAME`, `nameError` |
| `PendingAndMessaged.kt` | `pending`, `messaged`, `messagedWithin` |
| `ConnectionsExport.kt` | `REQUIRED`, `HEADER_LINE`, `parseExport` |

Puis supprimer `Rules.kt`. Les `private` restent `private` à leur nouveau fichier : `placeholders` et `label` ne servent que dans `Message.kt`, `MAX_NAME`/`NAME` que dans `MessageTemplateName.kt`, `REQUIRED`/`HEADER_LINE` que dans `ConnectionsExport.kt`.

Tests dans `shared/src/jvmTest/kotlin/com/example/linkedinnewyearhelper/data/`, en déplaçant les tests existants sans les réécrire :

| Nouveau test | Tests déplacés depuis `RulesTest.kt` |
|---|---|
| `MessageTest.kt` | `RulesTest.kt:43-60` (Message, blocage de copie) |
| `MessageTemplateNameTest.kt` | `RulesTest.kt:62-74` |
| `PendingAndMessagedTest.kt` | `RulesTest.kt:76-101` (ordre, compteur) |
| `ConnectionsExportTest.kt` | `RulesTest.kt:18-40` |

Le helper `person(...)` et `now` (`RulesTest.kt:14-16`) servent à trois de ces fichiers : les mettre dans `Fixtures.kt`, à côté d'`EXPORT`.

Docs :

- `docs/adr/0002-view-data-architecture.md:5` : remplacer « (`Rules.kt`: placeholders, ...) » par « one file per glossary concept: `Message.kt` (placeholders, copy blocking), `MessageTemplateName.kt` (name rules), `PendingAndMessaged.kt` (order, send counter), `ConnectionsExport.kt` (parsing) ». Pas besoin d'un nouvel ADR : la décision (règles pures dans `data/`) ne change pas.
- `GLOSSARY.md` : rien à ajouter, tous les noms de fichiers reprennent des termes existants.

Vérification : `./gradlew :shared:jvmTest` doit rester vert sans toucher aux ViewModels ni aux repositories.

Si l'on veut encore plus petit : ne sortir que `parseExport` dans `ConnectionsExport.kt` (la seule raison de changer vraiment extérieure, et la seule dépendance à Commons CSV), et renommer le reste. Mais garder un fichier « Rules » pour le reste conserve le nom que la convention Kotlin déconseille.
