# Android Internals — Production Investigation Lab

This lab ties process lifecycle, background scheduling, rendering, runtime packaging, Binder and memory behavior into one investigation. The goal is to reason from evidence and platform contracts rather than memorize API names.

## Scenario

A commerce app has four production symptoms after a release:

1. Some users return to an order screen and find the draft missing.
2. Uploads occasionally appear twice or remain queued for hours.
3. Scrolling the order history stutters on mid-range devices.
4. A small percentage of devices crash only in the minified release build.

Treat these as separate hypotheses until evidence connects them. Do not assume one root cause explains every symptom.

## 1. Establish the environment and timeline

Collect:
- App version, variant, target SDK, Android version, device model/ABI and install source.
- Whether the app was upgraded, force-stopped, backgrounded, task-removed or process-killed.
- Account/tenant ID in a privacy-safe pseudonymous form, operation ID and request correlation ID.
- Timestamped lifecycle, worker state, network outcome and crash events.
- Whether the issue reproduces in debug, minified release, Play-generated APK splits, or only a specific device class.

Do not log credentials, payment data, raw personal content or full user-authored drafts.

## 2. Draft disappears: trace durability

Draw the ownership chain:

~~~text
Editor UI -> ViewModel -> repository -> local durable write -> optional server sync
                    |
                    +-> SavedStateHandle: small restoration inputs only
~~~

Questions:
- Is the draft only in a ViewModel or saved state?
- Does the local write complete before the UI reports "saved"?
- Are writes debounced, and can process termination happen before the debounce flush?
- Is the draft associated with a stable account and order ID?
- What happens on logout, account switch, schema migration and storage-full errors?

A strong fix persists user-important edits to durable storage with an explicit acknowledgement policy. Saved state stores a small stable ID or navigation input. On restore, validate ownership and load the latest draft from the repository.

**Verification:** write a draft, background the app, kill its process through a controlled test, relaunch, and verify content and account isolation. Also inject a crash between edit and persistence to understand the actual loss window.

## 3. Duplicate or delayed uploads: trace WorkManager and server semantics

Inspect WorkInfo state and history, constraints, initial delay, unique-work policy, predecessor chain, retry/backoff, app standby and force-stop state. Separate "not yet eligible" from "eligible but delayed" and "running but blocked."

Model the remote operation:

~~~text
Persist operation ID + account owner + file reference
                 |
                 v
        enqueue unique work
                 |
                 v
       worker reads durable state
                 |
                 v
  upload with stable idempotency key
                 |
        +--------+---------+
        |                  |
     confirmed          ambiguous
        |                  |
 persist success     reconcile by operation ID
~~~

The server must deduplicate the stable operation ID. WorkManager unique work prevents certain duplicate schedules; it does not provide exactly-once remote side effects. Never silently use the currently active account's credentials for an operation created under another account.

**Verification:** simulate server commit followed by client process death before local success is recorded. Retry with the same operation ID and prove the server returns the original outcome rather than creating a duplicate.

## 4. Scroll stutter: classify the frame bottleneck

Capture a reproducible Macrobenchmark scenario and a Perfetto trace on representative hardware. Inspect:
- Main thread: composition, measure/layout, draw recording, allocations, locks, synchronous Binder or disk work.
- RenderThread/GPU: command submission, rasterization, texture upload, overdraw and GPU saturation.
- Runtime/system: GC, CPU scheduling, thermal throttling, memory pressure and competing processes.

Classify the issue as main-thread-bound, render/GPU-bound, allocation/GC-bound or scheduler/thermal-bound before changing code. Compare frame-time distributions and slow-frame clusters, not only average FPS.

**Verification:** record baseline and post-fix traces with the same device, build, data set and gesture. Check memory and startup regressions as well as frame timing.

## 5. Release-only crash: validate the delivered artifact

Reproduce using the minified release variant. Retain the exact R8 mapping file and native debug symbols for that build. De-obfuscate the stack trace, inspect reflection/JNI/serialization/dynamic registration paths, and add the narrowest justified keep rule.

Then inspect the actual AAB and generated APK set with bundletool. Verify ABI/resource splits, dynamic features, manifest and signing. A local debug APK does not validate the artifact delivered by Play.

**Verification:** install the generated APK set on representative API levels and run smoke tests through the failing path with minification enabled.

## 6. Binder and process recovery extension

If the order screen talks to a remote service, identify the process boundary and whether calls are synchronous, asynchronous or callback-based. Check for:
- Binder death during in-flight work.
- Duplicate listener registration after reconnect.
- Concurrent service calls mutating shared state.
- Large request or reply payloads.
- Lock held across IPC or callback.
- Ambiguous remote completion when the response is lost.

Use small IPC contracts and stable operation IDs. Treat remote completion as unknown until reconciled when the response path fails.

## 7. Evidence-to-fix table

| Symptom | Evidence to collect | Likely design area | Regression test |
|---|---|---|---|
| Draft lost | Persistence timeline, process/session IDs, DB state | Durable state and acknowledgement | Process kill after edit |
| Duplicate upload | WorkInfo history, operation IDs, server dedupe records | Retry/idempotency and account binding | Commit then kill client |
| Delayed upload | Constraints, chain state, quota, standby/force-stop | Scheduling contract | Constraint and scheduler integration |
| Scroll jank | Perfetto frame timeline, allocations, GPU slices | Rendering/runtime bottleneck | Macrobenchmark on mid-range device |
| Release-only crash | Mapping file, minified artifact, device split | R8 rules/dynamic access | Minified release smoke test |
| IPC failure | Binder death, payload size, thread/lock traces | IPC contract and recovery | Kill remote process mid-call |

## 8. Interview response framework

For each incident, structure the answer as:

1. **User contract:** what must the user observe or what data must never be lost?
2. **Lifetime/ownership:** which component, process, scheduler or remote service owns the operation?
3. **Evidence:** which trace, log, database record or platform state distinguishes hypotheses?
4. **Failure semantics:** can it be retried, duplicated, cancelled, delayed or partially committed?
5. **Fix:** what invariant does the design enforce?
6. **Verification:** which deterministic test and production metric prove the fix?

A senior engineer should explain not only the chosen API, but also what that API does not guarantee.

## 9. Exercises

- Create a draft persistence test with process termination at multiple points around the write.
- Build a WorkManager upload fake that commits remotely and then simulates client death.
- Capture a frame trace and label main-thread, RenderThread, GPU and scheduler bottlenecks.
- Create a reflection-based release-only failure and fix it with a narrow keep rule.
- Implement a bound service client that reconnects without duplicate listener registration.
- Write a one-page incident review separating confirmed evidence, hypotheses, mitigation and prevention.

## 10. Acceptance criteria

The solution is complete when:
- important draft data is durable before the UI claims it is saved;
- restoration validates account ownership and reloads canonical data;
- upload retries use a stable server-enforced idempotency key;
- WorkManager delay is explained through actual state/constraints, not guesswork;
- jank is classified with frame traces before optimization;
- release crash diagnosis uses the matching mapping/symbol files and delivered artifact;
- Binder reconnect and process-death paths are idempotent;
- each invariant has a regression test and an observable production signal.

**Validation status:** This is an interview and investigation exercise with illustrative architecture, not a runnable Android sample. The folder was statically reviewed and edited; no Android build, device test, Macrobenchmark, Perfetto capture or WorkManager integration test was run as part of this repository pass.


## Related platform-depth chapters

Use [networking and HTTP](09-networking-and-http.md) for retry budgets and ambiguous writes; [storage engineering](10-storage-room-files-and-backup.md) for schema and account isolation; [permissions and app security](11-permissions-and-app-security.md) for caller and URI boundaries; [startup and initialization](12-startup-components-and-app-initialization.md) for launch traces; [platform compatibility](13-platform-compatibility-and-testing-matrix.md) and [Android 12–16 background execution](15-background-execution-android-12-to-16.md) for target-SDK and scheduler behavior.
