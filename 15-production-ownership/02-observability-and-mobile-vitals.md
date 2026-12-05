# Mobile Observability & Production Signals

## 1. Define useful signals

Pair technical indicators with user journey outcomes. Examples include:
- Crash-free sessions and users.
- ANR rate and input responsiveness.
- Cold-start and fully-drawn latency.
- Critical API success/latency.
- Login, checkout, upload, and sync completion.
- Battery/network cost for background workflows.

## 2. Segment before averaging

Aggregate metrics can hide cohort-specific regressions. Segment by app version, Android API, device model/class, network type, rollout cohort, and geography where appropriate. Apply privacy and data-minimization rules.

## 3. Correlation

Use request/trace identifiers to connect client events with backend spans. Avoid high-cardinality labels that make metrics expensive. Logs should be structured and redacted; traces should preserve useful causality across asynchronous boundaries.

## 4. Alert quality

Alert on user impact and actionable symptoms, not every noisy metric. Define thresholds, evaluation windows, ownership, runbook, and escalation. Review false positives and missed incidents after each event.

## 5. Interview scenario

**Crash rate looks normal but support tickets are rising.** Investigate non-crash failures such as stuck loading, auth loops, failed sync, degraded latency, and accessibility regressions. Correlate support taxonomy with telemetry and add a journey-level success indicator rather than relying on crash-free rate alone.
