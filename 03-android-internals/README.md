# Android Platform Internals

Senior and Staff interviews expect lifecycle reasoning beyond memorizing callbacks. Be prepared to explain process ownership, state restoration, component contracts, background execution limits, rendering, storage, and failure recovery.

## Topic map
- [Process, task, and lifecycle](01-process-task-lifecycle.md)
- [Background work and execution limits](02-background-work.md)
- [Rendering, storage, and threading](04-rendering-storage-and-threading.md)
- [Interview scenarios](03-interview-scenarios.md)
- [Resources](resources.md)

## Core mental models
- An Activity lifecycle is not the same thing as process lifetime.
- A process can be killed without onDestroy being called.
- ViewModel survives configuration changes, not process death.
- Saved state is for small restorable UI state; durable application data belongs in persistent storage.
- Background work must match the user-visible requirement and platform execution contract.

## Interview questions
1. What happens when Android kills an app process in the background?
2. Which state belongs in a ViewModel, saved state, database, or server?
3. When do you choose WorkManager, a foreground service, or an in-process coroutine?
4. Why is a started service not a guarantee of indefinite execution?
5. How would you reproduce and debug a process-death-only bug?
