# Android Production Debugging Practice

Use these exercises as 20–30 minute interview questions. Start by understanding how many users are affected. Look at evidence before choosing a fix. Explain how you will reduce the impact, find the cause, and check that the problem is gone.

## 1. ANR increase after a release

**What you see:** Android vitals shows more apps freezing, mainly on one app version or device group.

**What to check:** Compare the affected version with the previous one. Read ANR traces. Look for disk or network work on the main thread, lock waits, slow startup work, or a busy callback. Check whether a feature flag can safely reduce the impact.

**How to fix and verify:** Move blocking work away from the main thread, limit parallel work, and avoid holding locks while waiting. Add a test or trace for the slow path. Check ANR rate, startup time, and whether the feature still works.

## 2. Slow scrolling in Compose

Reproduce the issue in a release-like build on a representative mid-range or low-end phone. Use Macrobenchmark and a system trace. Find out whether the UI thread, GPU, image loading, layout, memory allocation, or disk work is causing the delay.

A high recomposition count does not prove that recomposition is the cause. Fix the part that the trace shows is slow. For example, load images at the size they are shown, avoid expensive work while drawing the screen, and give list items stable keys. Measure again on the same device.

## 3. Memory keeps growing

Check managed memory, native memory, images, and graphics memory separately. Take heap dumps and compare them after repeating the same navigation steps. Look for old Activity references, listeners that were not removed, long-lived coroutines, large image caches, and lists that keep growing.

Fix the owner or cleanup rule, set cache limits, cancel work, or reduce image sizes. Repeat the same steps and compare memory use. Decide whether the memory is a real leak or a cache with a safe limit.

## 4. Too many requests or retries

Group requests by ID, app version, API, and retry count. Check whether more than one layer is retrying, whether a screen starts the same request more than once, or whether too many requests run at the same time.

Use one owner for each operation. Add a retry limit, wait longer between retries, and add random variation so all clients do not retry together. Important write requests need a stable ID so the server can ignore duplicates. Check request volume, server load, user wait time, and duplicate writes after the fix.

## 5. Old results appear after account or search changes

Follow the request from start to result display. Check cancellation, cache keys, and whether an older request can update the screen after a newer request finishes. Make sure cached data is separated by account.

Cancel work that is no longer needed and check the request generation before showing a result. Test by making an older request finish after a newer one.

## Incident answer template

1. **Impact:** Which users, app versions, and regions are affected?
2. **Evidence:** Which dashboards, traces, logs, or test steps show the problem?
3. **Possible causes:** What are the most likely explanations, and what would prove each one wrong?
4. **Mitigation:** What safe, reversible step reduces the impact now?
5. **Root cause:** What actually happened inside the system?
6. **Prevention:** What code, test, alert, or process should change?
7. **Verification:** Which numbers show that the issue is fixed?
8. **Learning:** What should the team change to avoid a repeat?

Do not call a guess a root cause. Say what evidence you still need.