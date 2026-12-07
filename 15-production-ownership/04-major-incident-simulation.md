# Major Incident Simulation — Checkout Success Drops After Release

## Scenario
Within an hour of a staged mobile rollout, checkout completion drops for one app version and a subset of Android devices. Crash-free sessions remain stable. Support reports users stuck after payment confirmation. The dashboard is not sufficient to establish whether orders were charged, created, or merely displayed incorrectly.

## First 15 minutes
- Declare incident severity based on customer and financial impact.
- Assign incident lead, technical investigation, communications, and support liaison.
- Freeze rollout expansion; preserve the last known-good app/configuration and backend compatibility.
- Define the affected cohort by app version, OS, device, region, payment method, and backend release.
- Check payment authorization/capture and order creation separately; avoid inferring one from the other.
- Communicate known facts, unknowns, and next update time.

## Mitigation decision
If the issue is isolated to a feature flag, disable the path. If the client release is responsible, halt rollout and evaluate server-side compatibility, rollback options, and already-installed clients. Do not assume app-store rollback instantly removes a mobile binary. If duplicate submissions are possible, pause retries or writes only with a safe reconciliation plan.

## Evidence and timeline
Correlate operation IDs across client event, backend request, payment provider, order record, and client acknowledgement. Compare successful and failing cohorts. Inspect response schema changes, timeout distributions, idempotency behavior, lifecycle/process death, and app version skew.

## Recovery and verification
Reconcile payment and order records before telling users to retry. Confirm the fix with synthetic and real cohort signals. Resume rollout gradually with explicit guardrails: checkout success, duplicate order/charge indicators, latency, and support contacts. Keep a named rollback owner.

## Post-incident actions
Write a blameless timeline, impact statement, contributing conditions, detection gaps, and owned actions with deadlines. Add contract tests for ambiguous timeout after commit, telemetry for client/server reconciliation, and a release gate for the affected schema path. Avoid action items such as "be more careful."

## Interview answer
"I would stop rollout growth, establish incident roles, and separate payment state from order state. I would use stable operation IDs to reconcile client, backend and payment records, choose a mitigation that avoids duplicate effects, and communicate uncertainty clearly. I would resume only after cohort-level guardrails recover."

## Exercise
Create an incident timeline with facts versus hypotheses, define rollback triggers, and identify the exact evidence needed before declaring customer data or payment state safe.

**Validation:** tabletop scenario; no production incident or telemetry was accessed.