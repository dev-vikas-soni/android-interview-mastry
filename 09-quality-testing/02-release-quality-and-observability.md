# Release Quality & Observability

## 1. Observability model

- **Metrics** reveal rates, distributions, and trends.
- **Logs** explain discrete events with structured context.
- **Traces** connect work across asynchronous boundaries.
- **Crash/ANR reports** expose fatal and responsiveness failures.
- **Business signals** reveal whether technical health translates to successful user journeys.

Instrument user journeys with correlation IDs where useful, but avoid tokens, credentials, payment data, and unnecessary personal information. Define sampling, retention, access controls, and privacy review.

## 2. Mobile-specific signals

Track crash-free users/sessions, ANR rate, startup time, frame/jank metrics, memory pressure, battery/network cost, API latency/error rate, sync lag, and critical journey success. Segment by app version, OS/API, device class, network, and rollout cohort where privacy permits. Avoid alerting on raw event volume without denominator or user impact.

## 3. Release stages and gates

Define entry/exit criteria for internal, beta, staged production, and full rollout. Monitor by version/cohort. Set halt/rollback thresholds and name the decision owner before shipping. A percentage rollout is not itself a safety mechanism if no one watches the signals.

Use feature flags for controlled exposure and kill switches, with owner, expiry/review date, safe default, and telemetry. A remote flag must not be the only guard for a critical security invariant. Ensure the app behaves safely when config fetch fails or is stale.

## 4. Incident response

```mermaid
flowchart TD
 A[Alert or customer report] --> B[Assess impact and severity]
 B --> C[Incident lead and communication]
 C --> D[Mitigate customer impact]
 D --> E[Verify recovery]
 E --> F[Investigate contributing factors]
 F --> G[Owned corrective actions]
 G --> H[Track prevention]
```

During an incident, establish severity, user impact, scope, and update cadence. Assign incident lead, technical lead, and communications owner as needed. Prefer mitigation over prolonged root-cause debate. Preserve evidence, record decisions, and verify recovery with customer-facing metrics.

## 5. SLOs and error budgets

An SLI is a measured indicator (for example, successful critical journey rate or startup latency percentile). An SLO is a target over a defined window. An error budget is the tolerated unreliability implied by that target. Define numerator/denominator, eligible population, exclusions, window, and data source carefully.

Do not set arbitrary 99.99% mobile SLOs without accounting for app versions, offline use, device state, and backend dependencies. Use error-budget burn to decide whether release velocity should change, and distinguish user-impacting failure from telemetry gaps.

## 6. Postmortems

A useful postmortem records impact, timeline, detection gaps, contributing conditions, mitigation, what worked, what failed, and prioritized actions with owners/dates. Avoid blame. Look for systemic causes: unsafe rollout, missing observability, brittle dependency, untested migration, or unclear ownership.

## 7. Interview questions and answer signals

- **What is an SLO?** A target for an SLI over a defined window/population.
- **What makes a good alert?** Actionable, user-impacting, owned, and tied to a response procedure.
- **How do you roll out safely?** Cohorts, health gates, monitoring, halt/rollback owner, and tested rollback path.
- **Why are feature flags risky?** Stale config, forgotten flags, unsafe defaults, and hidden code paths; govern lifecycle.
- **How do you lead an incident?** Establish roles/impact, mitigate, communicate, verify recovery, then investigate and prevent recurrence.

## 8. Senior/Staff scenario

A release causes elevated ANRs on a specific OS/device cohort but aggregate crash-free metrics remain green. Segment by cohort and app version, correlate traces and rollout exposure, halt expansion, and mitigate via rollback/flag. Improve cohort-aware alerts and add a release gate for responsiveness, not just crashes.

## 9. Practice lab

Define SLIs/SLOs for startup, critical checkout, sync freshness, and crash/ANR health. Simulate a staged rollout regression. Write the incident timeline, communication updates, rollback decision, and blameless postmortem with measurable corrective actions.

## References
- [Android vitals](https://developer.android.com/topic/performance/vitals)
- [App quality](https://developer.android.com/quality)
- [Firebase Crashlytics](https://firebase.google.com/docs/crashlytics)
- [SRE workbook: SLOs](https://sre.google/workbook/implementing-slos/)

## Senior-level release quality answers

### “What makes a release gate useful?”
It catches a meaningful class of customer-impacting regressions with acceptable signal/noise and feedback time. I combine static checks, unit/integration/device tests, artifact validation, staged rollout and production telemetry. A gate that is flaky or unrelated to user risk gets ignored or bypassed.

### “Why do you need observability if tests are good?”
Tests cover known scenarios; production includes device, network, account and usage combinations that are hard to reproduce. I instrument user journeys with privacy-safe dimensions, correlate client/backend events, and monitor crash, ANR, latency, freshness and business success. Observability closes the gap between test assumptions and real usage.

### “How do you avoid logging sensitive data?”
Define a data classification/redaction policy, use allowlisted structured fields, avoid tokens/PII in URLs and breadcrumbs, and test logging paths. Sampling and retention should be explicit. Debug logging that is safe locally can become a production disclosure when build flags or remote configuration change.
