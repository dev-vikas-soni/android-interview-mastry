# Lab 02 — Offline-first Compose feed application

This lab is a complete Android application project rather than only a checklist. It demonstrates a practical vertical slice: Compose UI, lifecycle-aware state collection, ViewModel ownership, repository boundary, Room as the local source of truth, Retrofit remote paging, search, refresh, append, and offline fallback.

## Project

See [RUNNABLE-APP.md](RUNNABLE-APP.md) for requirements and commands. The project lives in this folder and is independently importable in Android Studio.

## User-visible behavior

- Initial feed is read from Room immediately.
- Remote refresh fetches page one and persists it before the UI observes the updated cache.
- Search is debounced and uses a distinct cache query.
- Pagination appends pages without replacing existing content.
- Network failures retain cached content and expose a non-blocking stale/offline message.
- Empty, loading, refresh, append, and error states are represented explicitly.
- Stable post IDs are used as LazyColumn keys.

## Architecture and invariants

- Room is the UI's source of truth; the UI never renders a raw Retrofit response.
- Remote responses are committed transactionally before success is reported.
- Page requests are serialized by the ViewModel; append cannot overlap itself.
- A new search query invalidates the previous query's paging generation.
- A refresh replaces only the matching query's cached result set.
- A failed refresh does not erase previously cached data.
- The demo API is public sample data, not a production backend. Replace the base URL, auth, pagination contract, and error model for a real product.

## Validation

The project includes local unit tests for pagination state transitions and repository behavior where deterministic fakes are sufficient. Android build and unit tests are wired into GitHub Actions. Instrumentation/UI tests and Macrobenchmark are explicitly separate follow-up work; a successful JVM test does not prove device rendering or performance.

## Run

Open this folder in Android Studio with JDK 17 and Android SDK Platform 35 installed, or use the commands in RUNNABLE-APP.md.
