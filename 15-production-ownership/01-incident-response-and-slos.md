# Incident Response, SLOs & Reliability

## 1. Define user-centric indicators

An SLI measures a user journey or service property. An SLO is a target for that indicator over a time window. An error budget represents tolerated unreliability implied by the target. For mobile, choose user outcomes such as successful login, checkout completion, sync freshness, startup latency, or crash/ANR rate.

Define numerator, denominator, eligible population, exclusions, cohort, aggregation window, and data source. A metric that excludes offline users or old app versions may look healthy while users still experience failure.

## 2. Incident roles and severity

For significant incidents, assign incident lead, technical investigation, communications, and customer/support liaison. In a small incident one person may cover multiple roles, but responsibilities must be explicit. Severity should reflect customer impact, data/security exposure, scope, and duration—not organizational visibility.

## 3. Mitigation before root cause

```mermaid
flowchart TD
 A[Signal detected] --> B[Confirm impact and scope]
 B --> C[Declare severity and assign roles]
 C --> D[Choose safest mitigation]
 D --> E[Verify user recovery]
 E --> F[Investigate causes]
 F --> G[Prioritized prevention actions]
```

Mitigation may be halting rollout, rolling back, disabling a feature, routing traffic, or restoring a dependency. Choose the lowest-risk action that reduces customer impact. Do not delay mitigation while seeking a perfect root-cause explanation.

## 4. Mobile-specific dimensions

Segment by app version, OS/API, device class, network, geography, account cohort, and rollout percentage where privacy permits. A release may harm a narrow device cohort while aggregate crash-free metrics remain green. Correlate client and backend signals with request IDs and release metadata.

## 5. Error budgets

Use error-budget burn to decide whether release velocity or risky changes should pause. Define policy before the incident: who can halt releases, what constitutes budget exhaustion, and what work takes priority. Avoid treating the budget as a punitive score; it is a decision mechanism for balancing reliability and feature work.

## 6. Communication

Provide concise updates: known impact, affected cohorts, mitigation in progress, next update time, and what users should do. Separate confirmed facts from hypotheses. After mitigation, communicate recovery evidence and remaining risk.

## 7. Post-incident learning

Record impact, timeline, detection gaps, contributing conditions, mitigation, what worked, what failed, and prioritized actions with owners/dates. Focus on system conditions rather than individual blame. Track action completion and effectiveness; a postmortem that produces only documentation is not prevention.

## 8. Interview questions and answer signals

- **What is an SLO?** A target for an SLI over a defined population/window.
- **How choose severity?** Customer impact, scope, duration, data/security risk.
- **Why mitigate before root cause?** Restore customer outcomes while preserving evidence for investigation.
- **What makes a useful postmortem?** Contributing factors, detection gaps, owned systemic actions.
- **How use error budgets?** Explicit release/priority policy based on reliability burn.

## 9. Staff scenario

A release causes elevated ANRs on one Android version/device family, while aggregate crash metrics remain normal. Segment, halt rollout expansion, identify affected path, mitigate via rollback/flag, and verify recovery. Then add cohort-aware alerts and release gates for responsiveness. Explain how you coordinate app, backend, QA, and support teams.

## 10. Practice lab

Run a tabletop incident: a staged release causes login loops for a subset of users. Write severity, roles, first 15-minute actions, customer update, rollback criteria, verification metrics, and postmortem actions. Include a privacy-safe way to correlate affected sessions.

## References
- [Android vitals](https://developer.android.com/topic/performance/vitals)
- [Google SRE Workbook: SLOs](https://sre.google/workbook/implementing-slos/)
