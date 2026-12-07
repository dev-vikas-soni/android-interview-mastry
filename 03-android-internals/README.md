# Android Platform Internals

This section explains how Android manages app processes, Activities, background work, rendering, storage, threads and IPC. The key skill is understanding which work and state belong to the app, which belong to the system, and what happens when either process disappears.

## Learning path

1. [Process, task, and Activity lifecycle](01-process-task-lifecycle.md) — tasks, Activity recreation, saved state and process lifecycle.
2. [Background work and Android limits](02-background-work.md) — WorkManager, services, scheduling constraints and background execution.
3. [Rendering, storage, and threads](04-rendering-storage-and-threading.md) — main thread, rendering pipeline, storage and concurrency.
4. [Runtime, DEX, APK and AAB](05-runtime-dex-apk-aab.md) — build-to-runtime path, DEX, ART, packaging, shrinking and release behavior.
5. [Binder, process death and memory pressure](06-binder-process-death-and-memory-pressure.md) — IPC boundaries, remote process failure, transaction payloads, durable state and recovery.
6. [Interview questions and scenarios](03-interview-scenarios.md) — production symptoms, evidence-driven diagnosis and senior answers.
7. [Production investigation lab](07-production-investigation-lab.md) — draft loss, duplicate/delayed uploads, frame jank, release-only crashes and Binder recovery.
8. [Views and Compose interoperability](08-views-compose-interoperability.md) — custom measurement, ComposeView, AndroidView, lifecycle, nested scrolling and migration.
9. [Networking and HTTP](09-networking-and-http.md) — OkHttp ownership, retries, cancellation, auth refresh, cache semantics and ambiguous writes.
10. [Storage engineering](10-storage-room-files-and-backup.md) — Room/SQLite, WAL, migrations, DataStore, files, URIs, backup and account isolation.
11. [Permissions and app security](11-permissions-and-app-security.md) — runtime permissions, exported components, deep links, WebView, TLS, Keystore and privacy.
12. [Startup and app components](12-startup-components-and-app-initialization.md) — process startup, ContentProviders, App Startup, components, Baseline Profiles and traces.
13. [Platform compatibility and testing](13-platform-compatibility-and-testing-matrix.md) — target-SDK behavior, device matrix, upgrades and test evidence.
14. [Components, Intents and manifest](14-components-intents-and-manifest.md) — Activities, Services, receivers, providers, task routing, PendingIntent identity and manifest merging.
15. [Official resources](resources.md).

## Senior/Staff expectations

Be able to draw process boundaries, explain Binder failure and threading, distinguish Activity recreation from process death, and show how durable state is restored. Design IPC as an unreliable boundary. Keep payloads small, writes idempotent where retries are possible, and cleanup independent of a guaranteed `onDestroy()`.

Use traces, thread dumps, lifecycle tests and process-kill experiments to support your explanations. For mixed UI stacks, test View/Compose ownership; for data paths, test transport ambiguity, storage durability, permission revocation and account changes; for startup, measure the first-frame critical path.
## How to study and validate

Read the chapters in order, then use the investigation lab as a capstone. Keep these boundaries clear:

- Process/task/Activity lifetime explains what can disappear; background-work APIs explain how eligible work is scheduled. Neither replaces durable domain storage.
- Rendering/threading explains frame production and shared-state safety; runtime/packaging explains how code is transformed and delivered. Use traces and artifact inspection to connect them to real failures.
- Binder is an IPC boundary even when its API looks local. Account for concurrency, remote death, payload limits, ambiguous completion and reconnection.
- Interview scenarios are symptom-driven practice. The investigation lab combines the concepts into one multi-symptom incident without assuming a shared root cause.

For every answer, state the product contract, owner/lifetime, evidence, failure semantics, fix invariant and regression test. Avoid unsupported claims such as "onDestroy always runs", "WorkManager runs immediately", "a foreground service keeps the process alive", or "moving code to IO makes it thread-safe".

**Validation note:** the chapters contain explanatory excerpts and exercises, not a unified Gradle project. Chapters 08–15 are D0/D1 documentation with illustrative snippets; they have not been compiled as a unified app. No Android builds, device tests, Macrobenchmarks, Perfetto captures or WorkManager integration tests were run as part of this documentation pass.
