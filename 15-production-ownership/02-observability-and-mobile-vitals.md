# Mobile Observability & Production Signals

## 1. Instrument journeys, not just crashes

Pair technical health with user outcomes. Examples: successful login, checkout completion, upload completion, sync freshness, startup to interactive, and recovery after network loss. Crash-free sessions are necessary but cannot detect stuck loading, auth loops, silent data loss, or inaccessible controls.

## 2. Metrics and dimensions

Track crash-free users/sessions, ANR rate, startup distributions, frame/jank metrics, memory pressure, API latency/error rate, sync lag, background work completion, and critical journey success. Segment by app version, OS/API, device class, network type, rollout cohort, and geography where appropriate.

Choose dimensions that explain differences without exploding cardinality. Do not put user IDs, raw URLs, tokens, or sensitive payloads into metric labels.

## 3. Logs and traces

Use structured logs with event names, correlation IDs, operation IDs, and bounded metadata. Redact secrets and PII. Trace across asynchronous boundaries by propagating correlation context through repositories, workers, and network calls. Be deliberate about sampling and retention.

For offline operations, a stable operation ID lets support connect enqueue, retries, server acknowledgement, and UI state without exposing payload content.

## 4. Alert design

Alert on user-impacting and actionable symptoms. Every alert needs threshold/window, owner, runbook, and escalation. Review false positives and missed incidents. A dashboard is not an alert, and an alert without an owner is noise.

Use multi-window burn-rate alerts for SLOs where appropriate. Separate telemetry pipeline failures from actual product failures so missing data is not misread as healthy behavior.

## 5. Production debugging workflow

1. Confirm the user-visible symptom and affected time window.
2. Segment by version, OS, device, network, and rollout.
3. Compare healthy and affected cohorts.
4. Correlate client traces with backend/request IDs.
5. Identify whether failure is crash, ANR, timeout, state inconsistency, or UX stall.
6. Mitigate and verify recovery.
7. Add regression instrumentation/test at the missing boundary.

## 6. Privacy and governance

Collect the minimum necessary. Define consent, retention, access, deletion, and regional handling. Avoid recording prompts, message content, credentials, or precise location unless the product has a justified lawful basis and explicit controls. Use sampling and aggregation for diagnostics.

## 7. Interview questions and answer signals

- **Why crash-free is insufficient?** Non-crash failures can break journeys.
- **How find cohort regressions?** Segment before averaging by app/device/OS/network/release.
- **What makes logs useful?** Structured, correlated, redacted, and actionable.
- **How trace offline work?** Stable operation IDs and lifecycle events.
- **How reduce alert noise?** User-impact thresholds, ownership, runbooks, and review.

## 8. Staff scenario

Support tickets rise while crash rate remains flat. Build a taxonomy of reported failures, instrument journey completion and stuck-state duration, correlate with version/cohort, and prioritize the highest-impact silent failure. Establish a metric owner and an alert/runbook. Explain privacy boundaries.

## 9. Practice lab

Instrument a sample sync journey with enqueue/start/retry/ack/failure events and operation IDs. Create dashboard slices by app version/network/device. Simulate stuck work and a backend outage, then write an actionable alert and runbook.

## References
- [Android vitals](https://developer.android.com/topic/performance/vitals)
- [Firebase Crashlytics](https://firebase.google.com/docs/crashlytics)
- [OpenTelemetry](https://opentelemetry.io/docs/)

## Senior-level observability answers

### “What should mobile observability measure?”
Measure user journeys and platform health: startup, crash/ANR, frame performance, network outcomes, sync freshness, battery/data cost and feature success. Segment by app version, OS, device class and rollout cohort where privacy permits. Server uptime alone cannot show whether a mobile user completed the task.

### “How do you avoid high-cardinality telemetry?”
Use bounded dimensions and stable categories. Do not attach arbitrary user IDs, raw URLs, search text or payloads as metric labels. Use sampled traces or privacy-reviewed correlation IDs for investigation, with explicit retention and access policy.

### “What is the difference between logs, metrics and traces?”
Metrics aggregate numeric signals and support alerting/trends; logs record discrete events with context; traces connect spans across a request journey. They complement each other. Use a correlation/trace ID to connect client and backend evidence without logging secrets.
