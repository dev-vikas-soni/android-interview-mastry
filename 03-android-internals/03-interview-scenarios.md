# Android Internals — Interview Scenarios

## Scenario 1: Draft disappears after returning from another app

Clarify whether the Activity was recreated, the process killed, the task removed, or user data intentionally discarded. Separate transient UI state from durable draft content. Keep orchestration in ViewModel, reconstruction inputs in saved state, and user-authored draft in persistent storage. Test backgrounding under memory pressure and cold restoration.

## Scenario 2: Notification opens the wrong screen on Back

Inspect notification PendingIntent identity, flags, task stack construction, deep-link destination, and launch mode. Test from launcher, an existing task, and a cold process. Avoid patching with arbitrary launch flags without understanding desired navigation history.

## Scenario 3: Upload stops when user navigates away

Clarify required lifetime. A ViewModel coroutine is screen-owned and should cancel when the ViewModel is cleared. If work must persist, model it as durable work with persisted inputs, idempotency, retry, constraints, and visible status.

## Scenario 4: App occasionally loses state with no crash

Check process death and restoration before assuming a memory leak or framework bug. Correlate lifecycle/process events, saved-state payload, persistent writes, and launch source. A missing onDestroy callback is not proof of a platform defect.

## Evaluation rubric

Strong answers distinguish Activity lifecycle from process lifetime, state durability from in-memory retention, and persistent work from a long-lived coroutine. They clarify requirements before selecting APIs and include cold-start/process-death tests.
