# Run the offline-first Compose feed app

## Toolchain

- Android Studio with Android Gradle Plugin 8.9.1 support
- JDK 17
- Android SDK Platform 35 and Build Tools 35.0.0
- Gradle 8.13 (or use Android Studio's Gradle integration)

The project intentionally does not commit a wrapper JAR. Generate a wrapper only after reviewing and approving the Gradle distribution and checksum policy used by your team.

## Open and run

1. Open this directory (`labs/02-compose-state`) as a project in Android Studio.
2. Allow Gradle sync to resolve the pinned plugin and library versions.
3. Select the `app` configuration and run on an API 24+ emulator/device.
4. The app uses JSONPlaceholder sample posts. The first successful request populates the Room cache. After that, cached posts remain visible when the network is unavailable.

Command line from this directory:

~~~bash
gradle testDebugUnitTest assembleDebug --no-daemon
~~~

## What is implemented

- Jetpack Compose screen with search, refresh, stable LazyColumn keys, empty/loading/error states, and explicit load-more control.
- ViewModel-owned StateFlow and debounced query changes.
- Room as the observable local source of truth.
- Retrofit remote data source with offset pagination.
- Query-scoped local cache; refresh replaces only that query's rows transactionally.
- Failed refresh does not clear cached rows.
- Serialized append/refresh actions and query-generation checks to prevent stale results being published.

## Deliberate production caveats

This is an interview lab, not a deployable consumer application. JSONPlaceholder is a public demo API and does not provide a production pagination or search SLA. The sample has no authentication, account partitioning, encrypted sensitive storage, schema migration strategy, remote rate-limit contract, or backend idempotency protocol. Add those based on the real service contract.

The current manual pagination is intentionally small enough to discuss in an interview. For a large production feed, evaluate Paging 3 with RemoteMediator, request deduplication, cursor pagination, refresh keys, and bounded prefetch. Do not claim that an offset API is safe under concurrent inserts/deletes.

## Test scope

The included JVM tests verify debounce and append serialization with a fake repository. GitHub Actions runs those tests and assembles the debug APK. Add Room in-memory instrumentation tests, Compose UI tests, accessibility checks, and Macrobenchmark before treating the application as production validated.
