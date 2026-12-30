# New Year Helper

![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF) ![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.13-4285F4) ![Platform](https://img.shields.io/badge/platform-macOS_desktop-lightgrey)

🇫🇷 [French version below](#version-française)

## Why I built it

Every New Year I send a personal message to each of my connections. I don't want to send a boring generic one: I want it personalized with their name and the context in which we know each other. Doing it by hand for hundreds of people was not only slow, it was also messy to track who I already sent it to. So I built this tool to help me prepare the message for each connection!

> **⚠️ This tool does not send messages for you.**

## What it does

A desktop app that turns your connections into a to-do list of personalized messages:

- One **Message Template** per circle (clients, ex-colleagues, friends…), up to ten.
- Each template is personalized with `{firstName}`, `{lastName}` and `{company}`, in English and/or French.
- It tracks who is still **Pending** and who is already **Messaged**.

## How it works

1. Import your Connections Export (for instance `Connections.csv`).
2. Write your Message Templates.
3. For each Pending connection: open their profile, select the message that suits them best, then paste and send it yourself on the website.
4. The connection is marked Messaged automatically, and a counter shows your progress.
5. Reset when next year comes around.

**Privacy:** everything runs locally and is stored in plain files on your machine. The app never logs anything and automates nothing on it.

## Run it

```bash
./gradlew :desktopApp:run   # run the app
./gradlew :shared:jvmTest   # run the tests
```

A `.dmg` package is planned. Data lives in `~/Library/Application Support/LinkedInNewYearHelper/`.

## Skills used

- **Kotlin & Compose Multiplatform (desktop):** coroutines, `StateFlow`, Material 3, file.
- **Architecture:** View and Data layers, one ViewModel per area exposing a single UiState, observable repositories as the single source of truth, main-safe data sources, no DI library by choice. See [ADR 0002](docs/adr/0002-view-data-architecture.md).
- **Technical decisions:** a throwaway spike de-risked every capability before committing (including `.dmg` packaging, which needs the `java.sql` JDK module). See [ADR 0001](docs/adr/0001-compose-desktop-not-android.md) and [technology choice](docs/technology-choice.md).
- **Domain-driven vocabulary:** a shared [glossary](GLOSSARY.md); business rules are pure functions, one file per domain concept.
- **Testing:** pure rules tested directly; repositories and ViewModels tested on real files in a temp folder, no fakes; Compose previews for each UI state.

## How I work with AI agents

I use Claude Code as a pair programmer, with structured skills:

- A design interview before implementing (*grilling*): every decision is challenged until the plan is clear.
- A smallest-complete-change coding discipline (*ponytail*): concise code, no speculative abstraction.
- Domain modeling (glossary, ADRs), TDD, code review, and research notes in [`docs/research/`](docs/research/).
- GitHub Issues with triage labels, so an agent can pick up `ready-for-agent` tickets.

AI speeds me up; I own the design decisions, as the ADRs show.

## Contact

[Adrien Michel on LinkedIn](https://www.linkedin.com/in/adrien-michel-mobile/)

---

# Version française

## Pourquoi je l'ai créé

Chaque Nouvel An, j'envoie un message personnel à chacune de mes relations. Je ne veux pas envoyer un message générique et ennuyeux : je veux qu'il soit personnalisé avec son nom et le contexte dans lequel on se connaît. Je l'ai fait à la main pour des centaines de personnes ce qui était non seulement long, mais aussi compliqué de suivre à qui je l'ai déjà envoyé. J'ai donc créé cet outil pour m'aider à préparer le message de chaque relation !

> **⚠️ Cet outil n'envoie pas les messages à votre place.**

## Ce qu'il fait

Une application desktop qui transforme vos exports relations en liste de messages personnalisés à envoyer :

- Un **modèle de message** par cercle (clients, anciens collègues, amis…), jusqu'à dix.
- Chaque modèle est personnalisé avec `{firstName}`, `{lastName}` et `{company}`, en anglais et/ou en français.
- Elle suit qui est encore **en attente** et qui a déjà reçu son message.

## Comment ça marche

1. Importez l'export de vos relations (par exemple `Connections.csv`).
2. Rédigez vos modèles de message.
3. Pour chaque relation en attente : ouvrez son profil, choisissez le message qui lui convient le mieux, puis collez-le et envoyez-le vous-même.
4. La relation est automatiquement marquée comme contactée, et un compteur affiche votre progression.
5. Réinitialisez l'année suivante.

**Confidentialité :** tout fonctionne en local et est stocké dans de simples fichiers sur votre machine. L'application ne se connecte jamais à internet et n'y automatise rien.

## Lancer l'application

```bash
./gradlew :desktopApp:run   # lancer l'application
./gradlew :shared:jvmTest   # lancer les tests
```

Un paquet `.dmg` est prévu. Les données sont stockées dans `~/Library/Application Support/LinkedInNewYearHelper/`.

## Compétences utilisées

- **Kotlin & Compose Multiplatform (desktop) :** coroutines, `StateFlow`, Material 3.
- **Architecture :** couches View et Data, un ViewModel par zone exposant un seul UiState, repositories observables comme source unique de vérité, data sources main-safe, pas de bibliothèque d'injection de dépendances par choix. Voir l'[ADR 0002](docs/adr/0002-view-data-architecture.md).
- **Décisions techniques :** un spike jetable a validé chaque capacité avant de s'engager (y compris le packaging `.dmg`, qui nécessite le module JDK `java.sql`). Voir l'[ADR 0001](docs/adr/0001-compose-desktop-not-android.md) et le [choix technologique](docs/technology-choice.md).
- **Vocabulaire métier :** un [glossaire](GLOSSARY.md) partagé ; les règles métier sont des fonctions pures, un fichier par concept métier.
- **Tests :** règles pures testées directement ; repositories et ViewModels testés sur de vrais fichiers dans un dossier temporaire, sans fakes ; previews Compose pour chaque état de l'interface.

## Comment je travaille avec les agents IA

J'utilise Claude Code comme binôme de programmation, avec des skills structurés :

- Un entretien de conception avant d'implémenter (*grilling*) : chaque décision est challengée jusqu'à ce que le plan soit clair.
- Une discipline du plus petit changement complet (*ponytail*) : code concis, pas d'abstraction spéculative.
- Modélisation du domaine (glossaire, ADR), TDD, revue de code et notes de recherche dans [`docs/research/`](docs/research/).
- GitHub Issues avec des labels de tri, pour qu'un agent puisse prendre les tickets `ready-for-agent`.

L'IA m'accélère ; c'est moi qui prends les décisions de conception, comme le montrent les ADR.

## Contact

[Adrien Michel sur LinkedIn](https://www.linkedin.com/in/adrien-michel-mobile/)
