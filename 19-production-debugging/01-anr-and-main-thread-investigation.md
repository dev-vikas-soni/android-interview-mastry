# ANR & Main-Thread Production Debugging

An Application Not Responding (ANR) means Android detected that the app did not respond within a required time window. It is a symptom, not a root cause. The main thread may be doing slow work, waiting for another thread, blocked in Binder, or starved by CPU contention.

## 1. Establish scope before debugging

Record app version, Android version, device model/class, affected journey, rollout cohort, frequency, and whether the issue is new. Compare affected and healthy cohorts. A single ANR trace rarely explains every occurrence.

Separate input-dispatch ANRs, broadcast/service execution timeouts, and other ANR categories. Their triggering conditions and useful traces differ. Use Android vitals and Play Console reports alongside internal telemetry.

## 2. Read the main-thread stack

Start at the main thread and ask:
- Is it running application code?
- Is it blocked on a monitor/lock?
- Is it waiting on Future, CountDownLatch, runBlocking, or synchronous I/O?
- Is it inside Binder/IPC?
- Is it performing class loading, dependency injection, parsing, or database work?
- Is the main thread runnable but not scheduled because the process is CPU saturated?

Then inspect the thread it waits for. A main thread waiting on a worker can still be an ANR even if the worker is technically off Main.

## 3. Common causes

### Blocking I/O

Disk, network, database, or content-provider access can take unpredictable time. Move blocking operations to an appropriate dispatcher or asynchronous API. Keep UI state updates on Main.

### Lock contention and deadlock

A background thread may hold a lock while doing slow work. The main thread then waits for that lock. Keep critical sections small; never hold a UI-shared lock while doing I/O. Draw the wait-for graph when multiple locks are involved.

### Binder calls

A Binder call may wait on another process. Avoid synchronous IPC on the main thread for operations with unpredictable latency. Handle remote process failure and timeouts.

### Startup work

Application initialization, SDK setup, reflection scanning, disk reads, and large dependency graphs can delay first interaction. Measure startup phases and defer non-critical work without moving the stall to the first user action.

### CPU starvation

Moving work to background threads does not guarantee responsiveness. Too many CPU-bound jobs, large parallel maps, or repeated retries can saturate cores and starve the main thread. Bound concurrency and profile scheduling.

## 4. Investigation workflow

1. Confirm the ANR category and affected cohort.
2. Compare app version and rollout exposure.
3. Read main-thread and related worker stacks.
4. Identify the blocking dependency or expensive work.
5. Reproduce on representative hardware/API where possible.
6. Mitigate through rollback, flag, or safe reduction of work.
7. Fix the ownership/threading/locking issue.
8. Add a deterministic regression test or benchmark.
9. Monitor ANR rate by cohort after rollout.

Do not hide the problem by catching an exception or adding a timeout without understanding what the caller should do when the timeout fires.

## 5. Prevention rules

- Never block Main waiting for coroutine completion.
- Do not use runBlocking in ordinary UI code.
- Keep locks away from I/O and callbacks.
- Avoid synchronous disk/network/binder work on Main.
- Bound CPU concurrency and queues.
- Keep Application startup small.
- Use StrictMode in development to catch accidental disk/network access.
- Trace critical user journeys in release-like builds.

## 6. Interview scenario

**A new release increases ANRs only on older devices.**

A strong answer segments by device/API/app version, checks ANR traces, and looks for CPU saturation, memory pressure, lock waits, startup work, and slower storage. It mitigates rollout first if customer impact is material. It then proves the root cause with traces and adds a regression gate for the same journey.

## 7. Practice exercise

Create a sample screen that performs a blocking operation while holding a shared lock. Reproduce the UI stall, capture thread stacks, and draw the wait-for graph. Fix it by moving I/O outside the lock and publishing a result asynchronously. Add a test that verifies cancellation and a benchmark/trace that proves the UI thread no longer waits.

## References
- [Android ANR guidance](https://developer.android.com/topic/performance/vitals/anr)
- [Android threading](https://developer.android.com/topic/performance/threads)
- [Perfetto](https://perfetto.dev/docs/)

## Senior-level ANR follow-ups

### “The main thread is waiting on a background thread. Is the fix just to add more threads?”
No. Identify why the main thread waits and why the worker is delayed. It may be lock contention, synchronous join/get, Binder, CPU starvation or a dependency doing blocking I/O. Remove the synchronous dependency from the UI path and bound background concurrency; adding threads can worsen contention.

### “How do you prove the fix?”
Reproduce the same journey and cohort conditions, compare traces and ANR rate after staged rollout, and add a regression test or startup/frame benchmark for the identified path. A local run without an ANR is not enough evidence.
