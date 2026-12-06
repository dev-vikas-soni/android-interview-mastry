# Android Platform Internals

This section explains what Android does when screens open, close, move to the background, or get recreated. It also covers background work, rendering, storage, and threading.

## Read these chapters
- [Process, task, and Activity lifecycle](01-process-task-lifecycle.md)
- [Background work and Android limits](02-background-work.md)
- [Rendering, storage, and threads](04-rendering-storage-and-threading.md)
- [Runtime, DEX, APK and AAB](05-runtime-dex-apk-aab.md)
- [Interview questions and scenarios](03-interview-scenarios.md)
- [Official resources](resources.md)

## Important ideas
- An Activity can be recreated while the app process stays alive.
- Android can kill the app process without calling `onDestroy()`.
- A ViewModel can survive a configuration change, but not process death.
- Small screen details can be saved for restoration. Important app data needs durable storage.
- Choose a background-work API based on what the user needs and how long the work must continue.

## Questions to practise
What happens when Android kills an app? Where should each kind of state live? When should you use WorkManager or a foreground service? How would you test a bug that happens only after process death?