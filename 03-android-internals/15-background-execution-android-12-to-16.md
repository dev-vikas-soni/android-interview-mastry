# Background Execution on Android 12–16 — Platform Contracts and Migration

**Validation:** D0/D1 documentation. The API-level matrix is based on current Android platform documentation as reviewed on 2026-12-07. The scheduling example is illustrative; it is not part of a compiled Android fixture. Re-check requirements against the app's actual target SDK, AndroidX WorkManager version, service type, and distribution policy before release.

## Why this chapter exists

“Use WorkManager” is not a complete answer to a background-work question. Senior engineers must distinguish process lifetime, scheduler eligibility, user-initiated transfer, foreground-service eligibility, exact-time alarms, and the server-side operation contract.

A task can be:
- in-memory and owner-bound;
- persistent but deferrable;
- user-initiated and expected to make visible progress;
- ongoing and user-noticeable;
- an exact alarm whose timing is itself the product feature.

Those are different contracts. Pick the API only after clarifying the contract.

## 1. Decision matrix

| User/product requirement | Starting point | Why / important limit |
|---|---|---|
| Work while a screen or process-owned feature is active | Coroutine / executor with explicit owner | No persistence guarantee when the owner/process disappears |
| Deferrable sync, retryable upload, periodic maintenance | WorkManager | Persistent scheduling; execution time is inexact and system-constrained |
| Short, important user action that should be prioritized | Expedited WorkManager request | Quota-limited; define out-of-quota fallback |
| Longer data transfer explicitly started by the user, with visible progress, API 34+ | JobScheduler user-initiated data transfer (UIDT) job | Requires foreground scheduling eligibility, notification and JobService contract |
| Qualifying ongoing user-noticeable activity | Foreground service (FGS) | Start restrictions, type permissions, notification, time limits and policy |
| User-visible event at a precise clock time | AlarmManager exact alarm, only when eligible | Special access/policy and battery cost; not a general work scheduler |
| Specialized platform operation | Purpose-built API (for example downloads, media, companion device) | Usually better platform integration than a generic FGS |

Do not use a foreground service merely because a request is important to the business. Importance does not automatically make it an eligible FGS use case.

## 2. Version matrix: OS behavior versus target-SDK gates

The distinction matters: some restrictions are gated by the app's target SDK; others apply to apps running on a newer OS regardless of target.

| Platform | Relevant change | Applicability / interview implication |
|---|---|---|
| Android 12 / API 31 | Background FGS starts are restricted, with defined exemptions | Applies to apps targeting API 31+. A background start can throw ForegroundServiceStartNotAllowedException. A task in Recents is not a general exemption. |
| Android 13 / API 33 | POST_NOTIFICATIONS runtime permission | Apps need to handle denial. The permission is not a blanket prerequisite for starting an FGS, but the FGS must still provide its notification; when permission is denied, the FGS notice remains visible in system Task Manager but is not shown in the notification drawer in the usual way. |
| Android 14 / API 34 | FGS types and type-specific permissions; UIDT jobs available | Apps targeting API 34+ must declare the correct FGS type and associated permission(s), and satisfy runtime prerequisites. UIDT is a JobScheduler contract for explicit user-started transfers. |
| Android 15 / API 35 | dataSync and mediaProcessing FGS time limits; more BOOT_COMPLETED restrictions | For apps targeting API 35+, each type has a shared six-hour allowance in a 24-hour period while the app is backgrounded; implement onTimeout and stop promptly. Certain FGS types cannot be launched from BOOT_COMPLETED. |
| Android 16 / API 36 | Jobs running alongside an FGS still consume job runtime quota | Applies on Android 16 regardless of target SDK. WorkManager/JobScheduler/DownloadManager jobs are not quota-exempt just because an FGS is active. Evaluate UIDT for qualifying user-started transfers. |

This is a decision aid, not a complete change log. Check the official behavior-change and FGS-type pages before changing targetSdk.

## 3. User-initiated data transfer jobs (UIDT)

UIDT jobs were introduced in Android 14 (API 34). They are for longer data transfers explicitly started by the user, where the user needs progress visibility and interruption would be harmful to the experience. They are not intended for automatic periodic sync.

Core requirements:
1. The user initiates the operation.
2. Schedule while the app is visible or another documented condition permits it. Do not assume the FGS background-start exemptions are identical to UIDT scheduling eligibility.
3. Declare RUN_USER_INITIATED_JOBS and a JobService protected by BIND_JOB_SERVICE.
4. Build JobInfo with setUserInitiated(true) and a required network constraint.
5. Provide an estimated network payload when possible.
6. Publish/update the required notification while the job runs.
7. Persist progress and resume/reconcile from durable state; the process can still disappear.

Illustrative scheduling shape (API 34+):

~~~kotlin
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
fun scheduleUserTransfer(
    context: Context,
    jobId: Int,
    estimatedUploadBytes: Long
): Int {
    val network = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .build()

    val info = JobInfo.Builder(
        jobId,
        ComponentName(context, UserTransferJobService::class.java)
    )
        .setUserInitiated(true)
        .setRequiredNetwork(network)
        .setEstimatedNetworkBytes(0L, estimatedUploadBytes)
        .build()

    val scheduler = context.getSystemService(JobScheduler::class.java)
    return scheduler.schedule(info)
}
~~~

The manifest also needs the permission and service declaration:

~~~xml
<uses-permission android:name="android.permission.RUN_USER_INITIATED_JOBS" />

<service
    android:name=".UserTransferJobService"
    android:permission="android.permission.BIND_JOB_SERVICE"
    android:exported="false" />
~~~

The service must call setNotification while running and jobFinished when finished. onStartJob must not perform blocking transfer work on the main thread. onStopJob must stop/cancel the in-flight operation and persist enough state for a later attempt. The exact callback and notification APIs should be implemented against the minSdk/compileSdk matrix.

Important stop behavior: if the user stops a UIDT job from the system Task Manager, Android can terminate the app process immediately and does not guarantee onStopJob is called. Do not rely on callback cleanup for correctness. Persist checkpoints as the transfer proceeds, make remote writes idempotent, and provide an explicit user-controlled resume path where product policy allows it.

UIDT jobs are not “unlimited background execution.” They remain subject to system health, constraints, and user stop. Their exemption is from ordinary job quotas, not from every platform limit. There is currently no Jetpack library that abstracts UIDT; use JobScheduler directly behind an API-level boundary. For older Android versions, choose a compatible fallback (often WorkManager with an eligible foreground execution path) based on the product contract rather than pretending UIDT exists.

## 4. Android 15 foreground-service timeouts

For apps targeting API 35+, dataSync and mediaProcessing FGS types have a shared per-type six-hour allowance in a 24-hour period while the app is in the background. The allowance is shared across all services of the same type in the app; it is not six hours per Service instance. Bringing the app to the foreground resets the timer.

When the limit is reached, the system calls Service.onTimeout(startId, fgsType). The service has only a few seconds to stop itself. If it does not, the system reports a fatal service exception. Implement the timeout callback and stop promptly; do not start another instance expecting a fresh allowance.

The mediaProcessing type was introduced in Android 15. The shortService type has its own shorter limit and different rules; do not conflate it with the six-hour dataSync/mediaProcessing limit.

## 5. Android 16: an FGS no longer hides job quota consumption

Before Android 16, engineers sometimes assumed a job running alongside an FGS had effectively unlimited runtime. That assumption is no longer valid. On Android 16, background jobs started while an FGS is running must still obey their respective runtime quotas. This includes jobs scheduled through WorkManager, JobScheduler and DownloadManager.

For a user-started data transfer, evaluate UIDT rather than wrapping a long-running worker in an FGS solely to escape job quotas. For automatic or deferrable sync, WorkManager remains the appropriate default. Use the stop-reason APIs and pending-job-reason history to diagnose why work was stopped or delayed; do not infer the reason from elapsed time alone.

## 6. Exact alarms are not a retry mechanism

Use exact alarms only when the user-facing contract genuinely requires a precise clock-time event, such as an alarm-clock or calendar reminder, and the app qualifies for the relevant access. Prefer inexact alarms when timing tolerance exists. An alarm receiver should do bounded work and hand longer work to an appropriate scheduler. Do not use exact alarms to poll a server, keep a process alive, or bypass WorkManager constraints.

## 7. Durable operation design: upload case study

A user selects a 3 GB video and taps Upload. The app must survive rotation, process death, connectivity loss, app update, account switch and a server commit whose response is lost.

A strong design:
1. Create an operation ID and bind it to account, file URI, content metadata and destination.
2. Persist the pending operation before scheduling or starting transfer.
3. Choose UIDT on supported Android versions when the transfer is user-initiated, long-running and requires visible progress; use a compatible fallback strategy for older versions.
4. Ensure URI permission and source file availability remain valid for deferred execution. Copy to app-owned storage only if product policy and storage budget require it.
5. Upload resumable chunks using a server-issued session and stable chunk/operation identities.
6. Persist acknowledged offsets/checkpoints; never trust only in-memory progress.
7. On timeout or process death, query/reconcile the server session before resending ambiguous chunks.
8. On logout/account switch, stop or quarantine the operation; never execute account A's payload using account B's credentials.
9. Treat user/system stop as a state transition with an honest UI (paused, needs resume, failed, or complete), not as proof that the remote object was deleted.
10. Record queue delay, transfer duration, stop reason, bytes, retries and terminal outcome without logging private file contents or credentials.

## 8. Test matrix

| Scenario | Expected assertion |
|---|---|
| Android 12+, target 31+, background FGS start | Rejected unless a documented exemption applies |
| Android 14+, target 34+, missing FGS type permission | Start/promotion fails; manifest and runtime prerequisites are corrected |
| Android 15, target 35+, dataSync timeout | onTimeout stops service promptly and checkpoints work |
| Android 16, job while FGS active | Job quota is still respected; stop reason is captured |
| UIDT scheduled while app is not eligible | Scheduling failure is handled; operation remains durable |
| UIDT stopped by user in Task Manager | Correctness does not depend on onStopJob; resume is explicit |
| User denies POST_NOTIFICATIONS | App handles permission state; FGS notification contract remains understood |
| Process killed after remote commit | Reconciliation prevents duplicate remote side effect |
| Force-stop then relaunch | No promise of execution while package remains stopped; pending state reconciles after relaunch |
| App update during transfer | Persisted schema/session remains compatible or migration is explicit |
| Account switch during queued transfer | No cross-account credential or data use |

WorkManager TestDriver is useful for deterministic worker constraints and retry tests. It does not reproduce every JobScheduler quota, FGS launch restriction, Task Manager stop, OEM power policy or Android 15/16 behavior. Retain emulator/device tests on the relevant OS versions.

## Senior interview answer

“I separate persistence from execution eligibility. WorkManager is my default for deferrable, retryable work. Expedited work is quota-limited and for short user-important tasks. For a long transfer explicitly started by the user, Android 14+ provides UIDT jobs with notification and JobService requirements. I use an FGS only for a qualifying ongoing user-visible operation, and I account for Android 12 start restrictions, Android 14 type permissions, Android 15 timeouts and Android 16 job quotas. Regardless of scheduler, I persist operation identity/checkpoints and use server idempotency because process death or a lost response can make the remote outcome ambiguous.”

## Staff-level follow-ups

- How would you standardize background-work API selection across dozens of feature teams without hiding platform constraints behind a misleading wrapper?
- How do you migrate long-running dataSync FGS workloads to UIDT or another purpose-built API while supporting older Android versions?
- Which metrics reveal scheduler starvation, quota exhaustion, user cancellation, or backend ambiguity?
- How do you coordinate target-SDK rollout, Play policy declarations, service-type permissions and server compatibility?
- What is your rollback plan if a target-SDK upgrade changes background execution and causes upload completion to regress?

## Official references

- [Background tasks overview](https://developer.android.com/develop/background-work/background-tasks)
- [Data transfer background task options](https://developer.android.com/develop/background-work/background-tasks/data-transfer-options)
- [User-initiated data transfer jobs](https://developer.android.com/develop/background-work/background-tasks/uidt)
- [Foreground-service behavior changes](https://developer.android.com/develop/background-work/services/fgs/changes)
- [Foreground-service types](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Foreground-service timeout behavior](https://developer.android.com/develop/background-work/services/fgs/timeout)
- [Service API reference — onTimeout(startId, fgsType)](https://developer.android.com/reference/android/app/Service#onTimeout(int,int))
- [Android 16 behavior changes](https://developer.android.com/about/versions/16/behavior-changes-all)
- [Schedule alarms](https://developer.android.com/develop/background-work/services/alarms)
