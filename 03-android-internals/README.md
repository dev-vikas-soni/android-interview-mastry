# Android Platform Internals

This section explains how Android manages app processes, Activities, background work, rendering, storage, threads and IPC. The key skill is understanding which work and state belong to the app, which belong to the system, and what happens when either process disappears.

## Learning path

1. [Process, task, and Activity lifecycle](01-process-task-lifecycle.md) — tasks, Activity recreation, saved state and process lifecycle.
2. [Background work and Android limits](02-background-work.md) — WorkManager, services, scheduling constraints and background execution.
3. [Rendering, storage, and threads](04-rendering-storage-and-threading.md) — main thread, rendering pipeline, storage and concurrency.
4. [Runtime, DEX, APK and AAB](05-runtime-dex-apk-aab.md) — build-to-runtime path, DEX, ART, packaging, shrinking and release behavior.
5. [Binder, process death and memory pressure](06-binder-process-death-and-memory-pressure.md) — IPC boundaries, remote process failure, transaction payloads, durable state and recovery.
6. [Interview questions and scenarios](03-interview-scenarios.md).
7. [Official resources](resources.md).

## Senior/Staff expectations

Be able to draw process boundaries, explain Binder failure and threading, distinguish Activity recreation from process death, and show how durable state is restored. Design IPC as an unreliable boundary. Keep payloads small, writes idempotent where retries are possible, and cleanup independent of a guaranteed `onDestroy()`.

Use traces, thread dumps, lifecycle tests and process-kill experiments to support your explanations.
