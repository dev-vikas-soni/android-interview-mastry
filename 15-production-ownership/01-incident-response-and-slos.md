# Incident Response, SLOs & Reliability

## 1. Define user-centric indicators

An SLI measures a service or user journey. An SLO is a target for that indicator over a time window. An error budget represents tolerated unreliability under that target. For mobile, choose indicators that reflect user outcomes: successful login, payment completion, feed availability, startup latency, or crash-free sessions.

Do not choose a metric only because it is easy to collect. Define numerator, denominator, exclusions, cohort, and aggregation window.

## 2. Incident roles

For a significant incident, make roles explicit: incident lead, technical investigation, communications, and customer/support liaison. One person may cover multiple roles in a small incident, but the responsibilities still need an owner.

## 3. Mitigation before root cause

~~~mermaid
flowchart TD
    A[Signal detected] --> B[Confirm impact and scope]
    B --> C[Declare severity and assign roles]
    C --> D[Choose safest mitigation]
    D --> E[Verify user recovery]
    E --> F[Continue investigation]
    F --> G[Root cause and contributing factors]
    G --> H[Prioritized prevention actions]
~~~

Mitigation may be disabling a feature, halting rollout, rolling back, routing traffic, or restoring a dependency. Choose the lowest-risk action that reduces customer impact.

## 4. Mobile-specific incident dimensions

Segment by app version, OS/API, device class, network, geography, account cohort, and rollout percentage where privacy permits. A release may harm only a subset of devices. Compare crash, ANR, startup, API error, and business completion signals.

## 5. Post-incident actions

Prioritize actions that reduce recurrence or improve detection: safer rollout, stronger contract tests, better dashboards, automated rollback, schema compatibility, or improved runbooks. Every action needs an owner, priority, and due date. Track completion and verify effectiveness.

## Interview prompt

**A staged release shows a crash spike for one device cohort.** Confirm whether the signal is statistically meaningful, identify affected versions/devices, halt expansion, assess rollback or remote mitigation, communicate impact, and preserve crash artifacts. After recovery, reproduce the device/API condition, add regression coverage, and improve cohort-specific release gates.
