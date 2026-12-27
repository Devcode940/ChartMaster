# Beyond the Candles (ChartMaster)

An offline-first **Forex technical-analysis learning app** for Android: a structured
textbook built from verified chart examples, with hand-drawn technical illustrations,
OCR label breakdowns, interactive pattern deep-dives, a chart laboratory, quizzes,
a trade journal, strategy builder, and a multimodal AI chart tutor.

> **Educational only.** The app does not generate trading signals, buy/sell alerts,
> or financial advice. The AI tutor is instructed never to fabricate invisible
> prices, indicator readings, or profit guarantees.

## Features

- **Offline textbook** — 21 verified chart lessons (BTC-001 … BTC-021) stored in a
  local Room database; no network needed for the library.
- **Verified chart lessons** — each lesson pairs a source chart image with OCR-extracted
  text, structured analysis (structure, interpretation, bull/bear scenarios,
  confirmation/invalidation), common mistakes, and key learning points.
- **Interactive learning** — market-structure gallery, pattern deep-dives with
  animated canvases, liquidity-sweep puzzles, chart identification & pattern quizzes.
- **Chart Laboratory** — replayable candlestick exercises with trendlines, fib levels,
  horizontal levels, rectangles, and text notes saved per scenario.
- **AI Chart Tutor** — pick a chart screenshot and get a structured,
  honest educational breakdown from Gemini via Firebase AI Logic (App Check protected),
  with automatic primary → fallback model routing.
- **Study tooling** — search, bookmarks, reading progress, quizzes, trade journal
  with R-multiple statistics, and a personal strategy builder.

## Architecture

```
app/src/main/java/com/aistudio/chartmaster/
├── ai/                  Firebase AI + App Check wiring (ChartTutorViewModel, AppCheckInit)
├── data/
│   ├── db/              Room entities, DAOs, repository, database + migrations
│   ├── TextbookSeed*.kt Seed catalog (one entity per source chart image)
│   ├── StrategyLibrary* Static strategy library + linked lesson IDs
│   ├── PatternDeepDive* Pattern deep-dive content and models
│   └── …                Quiz, puzzle, academy expansion, categories, preferences
├── ui/
│   ├── screens/         Compose screens (home, library, lab, academy, tutor, journal, …)
│   ├── components/      Reusable canvases, galleries, zoom/pan container
│   └── theme/           Material 3 color scheme, typography, shapes
└── MainActivity.kt      Navigation host (bottom nav + NavHost)
```

- **Storage:** Room (SQLite) — `beyond_the_candles.db` — with versioned migrations.
  **`fallbackToDestructiveMigration` is intentionally disabled:** a missed migration
  fails loudly instead of silently deleting user data.
- **AI:** Firebase AI Logic with Firebase App Check (reCAPTCHA in release, debug
  provider in debug builds). Model IDs are build-config fields
  (`PRIMARY_AI_MODEL`, `FALLBACK_AI_MODEL` in `app/build.gradle.kts`).
- **Seed pipeline:** source images are processed offline and described in
  `app/src/main/assets/source_manifest.json` (image id, format, dimensions, sha256).
  The manifest is the pipeline's record of truth — a unit test
  (`SeedDataIntegrityTest`) asserts the manifest's image ids match the seed catalog.

## Building

Prerequisites:

- Android SDK with platform 37, build tools, and platform-tools
- JDK 17+
- `google-services.json` (Firebase project config) placed at `app/google-services.json`

The Gradle wrapper is included — use `./gradlew`, no local Gradle install needed.

### Release builds

Release signing reads a keystore from the environment (see `.env.example`):

```bash
cp .env.example .env   # then set KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD
KEYSTORE_PATH=... STORE_PASSWORD=... KEY_PASSWORD=... ./gradlew assembleRelease
```

Debug builds use the standard Android debug keystore and need no configuration.

For the full release process — Firebase setup, keystore management, building and
publishing release artifacts — see **[DEPLOYMENT.md](DEPLOYMENT.md)**.

## Testing

```bash
./gradlew testDebugUnitTest   # unit + Robolectric tests
./gradlew lint               # lint checks
```

Unit tests cover the Room DAOs and repository (search escaping, atomic progress
updates) and the integrity of the seed content (resource references, strategy links,
quiz/puzzle indices, manifest ↔ seed agreement). Instrumented tests run on a device/
emulator via `connectedAndroidTest`.

## Release notes

- Release builds enable R8 minification.
- `org.gradle.configuration-cache` is intentionally disabled in `gradle.properties`
  (incompatible with the pinned in-process Kotlin compiler strategy).
