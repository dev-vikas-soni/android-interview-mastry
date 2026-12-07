# Binder, Process Death & Memory Pressure

Android apps do not run as one permanent process. The system can stop a process, remote services can die, Binder calls can fail, and memory pressure can reclaim resources. Senior engineers must design around these normal platform behaviors.

## 1. Binder in plain English

Binder is Android's main inter-process communication (IPC) mechanism. A client calls an interface that looks local, but the call crosses a process boundary. The Binder driver and framework route the transaction to the remote process, where the service handles it.

The local-looking API hides distributed-system problems:
- The remote process may be slow or dead.
- Data must be marshalled and unmarshalled.
- Calls can block depending on the API and calling thread.
- Transactions have finite resource limits.
- Concurrent calls and callbacks need clear threading rules.

Treat a remote Binder call as an unreliable boundary, not as an ordinary in-memory function call.

## 2. AIDL and generated interfaces

AIDL describes an IPC interface and generates code to marshal arguments, send transactions, and dispatch calls. Binder also underpins many framework services. You do not need AIDL for every IPC use case, but you should recognize the model when integrating services, bound services, or system APIs.

Keep interfaces small. Pass identifiers or compact data instead of large object graphs. Define versioning/compatibility expectations when independent components may update separately.

## 3. Threading and reentrancy

A Binder service can receive calls on Binder-managed threads. Do not assume all incoming calls arrive serially on one thread. Protect shared mutable state or confine it to a single owner. Avoid holding locks while calling back into another process: the callback may re-enter your service and create lock-order problems.

Do not perform long CPU or I/O work on a Binder thread if it can exhaust the service's thread pool. Move expensive work to a bounded executor/coroutine scope and define cancellation and client-disconnect behavior.

## 4. Remote process death

A bound service can disappear because its process crashes or is killed. Clients should handle binder death/disconnection and reconnect only when appropriate. Reconnection must be idempotent; do not accidentally register duplicate listeners or start duplicate operations.

A remote call may fail after the server completed the operation but before the client received the response. This is the same ambiguity seen in network systems. Use operation IDs/idempotency for writes when duplicate execution would be harmful.

## 5. Transaction size and payload design

Binder transactions have finite buffer capacity shared by in-flight transactions. Large Bundles, bitmaps, lists, or serialized graphs can trigger transaction failures. The exact practical limit depends on platform details and concurrent usage; do not design around a hard-coded folklore number.

Pass a URI, file descriptor, database key, or content identifier for large data. Let the receiver load the content through an appropriate permission-controlled mechanism. Keep Intent extras small and versioned.

## 6. Process death is not configuration change

Configuration change usually recreates an Activity while the process remains. Process death removes the process and all in-memory objects. Saved state can help restore small UI state, but it is not a durable database.

Design restoration as:
1. Persist important user changes before acknowledging them.
2. Save small navigation/selection inputs where appropriate.
3. Recreate repositories and dependencies on process start.
4. Reload from durable storage or backend.
5. Reconcile pending work and stale authentication.
6. Restore UI from the current source of truth.

Do not expect a ViewModel, singleton, coroutine, or in-memory cache to survive process death.

## 7. Memory pressure and process importance

Android manages processes according to importance and system resource pressure. Foreground user-visible work is generally more important than cached/background processes, but exact process lifecycle decisions are system-controlled. A background process can be killed without receiving a final callback.

The correct response is not to try to keep every process alive. Persist important state, release reclaimable resources, use supported background work APIs, and make startup/recovery repeatable.

## 8. onTrimMemory and cache behavior

Memory callbacks can provide signals that the app should reduce caches or release resources. Their exact availability and levels vary by Android version and component lifecycle. Treat them as an opportunity to reduce reclaimable memory, not as the only mechanism that makes the app safe.

Caches must already have budgets and eviction policies. A memory callback is a pressure signal, not a substitute for bounded memory use.

## 9. Common failure patterns

- Passing a large Parcelable list in an Intent.
- Assuming a bound service remains alive forever.
- Calling a synchronous remote API on the main thread.
- Holding a lock while making a Binder call.
- Registering callbacks again after reconnect without unregistering old ones.
- Storing important state only in a singleton.
- Starting unbounded background work after process recreation.
- Treating a process-kill callback as guaranteed cleanup.

## 10. Investigation checklist

When an IPC or process-death bug occurs:
1. Identify client and server process boundaries.
2. Capture the exception and both process logs/traces.
3. Check service connection and binder death events.
4. Inspect transaction payload size and marshalling cost.
5. Determine whether the operation may have completed remotely.
6. Verify idempotency and callback registration cleanup.
7. Reproduce process kill/restart and remote service death.
8. Confirm durable state recovery and bounded reconnection.

## 11. Practice lab

Create a bound service with a small request/response contract. Add a client that can disconnect, reconnect, and retry. Simulate server process death during a request. Add operation IDs and ensure reconnect does not duplicate listeners or writes. Add a separate test that attempts to pass an oversized payload, then replace it with a URI/file-based handoff.

## 12. Interview questions

- Why should Binder calls be treated like remote calls?
- What happens if the remote process dies during a request?
- Why is retrying a write potentially unsafe?
- Why should large payloads not be placed in Bundles?
- What survives Activity recreation? What survives process death?
- How should an app respond to memory pressure?
- Why is onDestroy not a reliable persistence point?

## References

- [Android processes and app lifecycle](https://developer.android.com/guide/components/activities/process-lifecycle)
- [Bound services](https://developer.android.com/develop/background-work/services/bound-services)
- [AIDL](https://developer.android.com/develop/background-work/services/aidl)

## Senior-level IPC and process answers

### “Why avoid sending large objects through Binder?”
Binder transactions have a bounded transaction buffer shared by in-flight transactions in a process; large parcel payloads can fail with TransactionTooLargeException and can create memory/latency pressure. I pass stable identifiers or content URIs and let the receiver load data through an authorized provider/repository. I do not treat the nominal buffer size as a safe payload budget.

### “Does a foreground service keep the process immortal?”
No. It raises process importance while performing qualifying user-visible work, but the process can still be killed and service starts are restricted by platform version and target SDK. Durable work must persist its state and recover independently of process lifetime.

### “How do you debug memory pressure?”
I correlate heap/native allocations, retained object paths, bitmap/large-object usage, lifecycle leaks, process PSS and system kill signals. A memory leak is retained memory that should have been released; high memory use may instead be legitimate cache growth or transient allocation pressure. I use heap dumps and allocation profiling to distinguish them.
## 13. Binder threading details that change design

Incoming Binder transactions are dispatched on Binder-managed threads in the service process. A service can receive concurrent calls; do not assume a single-threaded callback model. A local in-process Binder call may execute directly on the caller's thread, while a remote call crosses the process boundary—this distinction can expose bugs that appear only after a service moves to another process.

AIDL `oneway` calls are asynchronous from the caller's perspective and do not return a result. They still consume remote resources and need ordering, backpressure and failure semantics designed explicitly. Do not use one-way calls as an unbounded fire-and-forget queue.

Never hold a shared lock while making a remote Binder call or invoking a client callback. The remote side may call back reentrantly or block on another lock. Copy the required state under lock, release it, then perform IPC/callback work.

## 14. Death recipients and reconnection discipline

For a raw Binder interface, link a death recipient when the remote binder's lifetime matters. On binder death, invalidate the cached proxy, fail or mark in-flight operations as unknown, and reconnect through the owning service mechanism. Unlink recipients when no longer needed. Bound reconnection attempts and prevent duplicate listener registration.

A death notification tells you the remote binder died; it does not tell you whether an in-flight write committed before death. Use operation IDs and query/reconcile remote state before retrying a non-idempotent action.

## 15. Binder payload and transaction diagnostics

TransactionTooLargeException is not a reliable byte-count meter for one specific argument: transaction buffers are finite and shared by in-flight transactions. Inspect the full request/reply, saved-state and concurrent IPC pattern. A large reply can fail just as a large request can. Prefer content URIs, file descriptors, paging or stable identifiers, with explicit access control and lifecycle for the referenced data.

## 16. Memory diagnosis: leak, cache or transient peak?

Use multiple signals rather than treating one heap number as proof:
- Java/Kotlin heap dump and dominator/retained-size analysis for object retention.
- Native allocation profiling for JNI, graphics and native libraries.
- Process PSS/RSS and system traces for total process footprint.
- Allocation/GC traces for churn and pauses.
- Bitmap dimensions, decoded pixel formats and cache budgets for image-heavy screens.

A leak is an object retained beyond its intended lifetime. A large but bounded cache may be intentional; a transient peak may come from duplicate decoded images or concurrent parsing. Fix the owner/budget, not just the symptom by clearing every cache on every callback.


## Related platform deep dives

- [Components, Intents and manifest](14-components-intents-and-manifest.md) — service/provider contracts and manifest exposure.
- [Permissions and app security](11-permissions-and-app-security.md) — caller authorization, URI grants and exported IPC surfaces.
- [Networking and HTTP](09-networking-and-http.md) — remote-operation ambiguity, idempotency and retry semantics.


## Related platform-depth chapters

[Components, Intents and manifest](14-components-intents-and-manifest.md) covers exported IPC entry points; [networking and HTTP](09-networking-and-http.md) applies the same ambiguous-completion reasoning to remote calls; [storage engineering](10-storage-room-files-and-backup.md) covers durable recovery.
