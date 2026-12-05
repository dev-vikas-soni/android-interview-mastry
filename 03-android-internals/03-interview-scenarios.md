# Android Internals — Interview Scenarios

## 1. Draft disappears after returning from another app

Clarify whether Activity recreation, process death, task removal, or explicit data deletion occurred. Separate transient UI state from durable user-authored content. Keep orchestration in ViewModel, reconstruction inputs in saved state, and important drafts in persistent storage. Test backgrounding under memory pressure and cold restoration.

## 2. Notification opens wrong screen on Back

Inspect PendingIntent identity/request code, flags, task-stack construction, deep-link destination, and launch mode. Test from launcher, an existing task, and cold process. Avoid arbitrary launch flags without defining expected back-stack behavior.

## 3. Upload stops when user navigates away

Clarify required lifetime. ViewModel coroutine is screen-owned and should cancel when its owner is cleared. If upload must persist, store operation state and use durable work with idempotency, retry, constraints, and user-visible status.

## 4. State disappears without crash

Check process death and restoration before assuming a framework bug. Correlate lifecycle/process events, saved-state payload, durable writes, and launch source. A missing onDestroy callback is not proof of platform failure.

## 5. ANR only on low-end devices

Capture ANR traces and segment by device/API/app version. Look for synchronous I/O, lock contention, binder calls, main-thread initialization, CPU contention, and excessive startup work. Reproduce on representative hardware; don't rely only on emulator. Add a regression benchmark or watchdog metric for the actual journey.

## 6. Broadcast receiver occasionally misses work

Clarify delivery guarantee and execution window. A receiver is a short callback, not a place for long-running work. Persist intent and schedule durable work when needed. Handle duplicate delivery idempotently and respect modern background restrictions.

## 7. Interview evaluation rubric

Strong answers distinguish Activity lifecycle from process lifetime, saved state from durable data, screen work from persistent work, and callback execution windows from background scheduling. They clarify requirements before selecting APIs and include process-death/cold-start tests.
