# Release Rollout and Incident Command

Production ownership means making a change safe to release, noticing when it harms users, limiting the impact, and learning from the incident. A successful CI build is only one part of that work.

## 1. Define what safe to ship means

Before release, agree on the user problem, expected benefit, exact code and configuration changes, supported app versions, backend compatibility, data migrations, privacy impact, critical journeys, metrics that must not regress, and the person who can stop rollout.

A release checklist should be risk-based. A copy change does not need the same gate as an authentication migration or database schema change.

## 2. Separate app rollout from backend rollout

Mobile clients remain installed for months. Backend services must support several app versions at once.

Use an expand-and-contract migration:
1. Add a backward-compatible server capability.
2. Release an app that can use it while older apps still work.
3. Observe adoption and errors.
4. Move traffic or data to the new path.
5. Remove the old contract only after supported clients have migrated.

Do not release a backend that immediately requires a field absent from older clients unless the minimum supported version is enforced and user impact is understood. Prefer additive database migrations first. Destructive migrations need a recovery plan for users who skip multiple app versions.

## 3. Use staged rollout with explicit gates

A rollout may move through internal, beta, small production cohort, wider cohort, and full release. At each stage, check crash-free users and sessions, ANR rate, startup performance, critical journey success, API errors and latency, battery/network/background regressions, and affected versions or device cohorts.

Do not advance only because no alert fired. A quiet dashboard may mean the event is not instrumented.

## 4. Treat feature flags as safety controls

A remote flag can disable a risky feature without waiting for a new APK. Flags need a safe default when the service is unreachable, an owner and review date, a documented kill-switch action, tests for both paths, compatibility with partially completed operations, and a plan for stale cached values.

A flag cannot repair corrupted local data or make an unsafe database migration reversible.

## 5. Define indicators that reflect users

Useful mobile indicators include crash-free users and sessions, ANR rate, startup latency, frame jank, login and checkout success, request success and latency, offline mutation age, push delivery-to-open latency, and battery/data use for background features.

For each service-level indicator, document the event definition, eligible population, exclusions, aggregation window, target, alert threshold, owner, and response action. A global average can hide a severe regression on one OS version or device class.

## 6. Assign incident roles

For a significant incident, assign:
- Incident lead: coordinates decisions and timeline.
- Technical lead: investigates and proposes mitigations.
- Communications owner: sends stakeholder updates.
- Recorder: captures timestamps, decisions, and evidence.

One person can cover several roles in a small team, but responsibilities should remain clear.

A useful update says what users experience, which versions or cohorts are affected, what is known and unknown, what mitigation is in progress, and when the next update will arrive. Do not present speculation as fact or wait for a perfect root cause before communicating material impact.

## 7. Mitigate before perfecting the root cause

1. Confirm the signal and affected cohort.
2. Stop rollout or disable the feature if that reduces impact.
3. Decide whether server mitigation is safer than app rollback.
4. Preserve traces, logs, and affected version details.
5. Form a hypothesis and test it against the timeline.
6. Apply the smallest safe mitigation.
7. Verify recovery using the same user-facing indicators.
8. Continue root-cause analysis after impact is controlled.

An app rollback is not always possible. Users may not downgrade, and database migrations may be irreversible. A remote config change, backend compatibility fix, or server-side traffic shift may be safer.

## 8. Build a useful incident timeline

Record the first affected release or configuration change, first user impact, first alert and acknowledgement, rollout stop or mitigation, recovery, and confirmation that metrics returned to baseline.

Correlate app version, OS version, device model, backend release, flag state, and request IDs. Avoid collecting personal content unless essential and approved. A timeline helps distinguish correlation from cause.

## 9. Run a blameless review with owned actions

A useful review explains what users experienced, how the system behaved, why tests and alerts did not catch it, which conditions made it possible, how the team mitigated it, and what changes in code, tests, tooling, rollout, or ownership.

Actions need an owner, due date, and measurable completion condition. "Be more careful" is not an action. "Add a migration test that opens a database from the previous two supported schema versions" is.

Do not turn every incident into a demand for more alerts. Sometimes the right fix is a safer state model, compatibility contract, or rollout design.

## 10. Interview scenario

**Interviewer:** A new release causes checkout failures for a small but growing group of users. Crash rate is unchanged. What do you do?

**Strong answer:**

"I would treat checkout success as the primary user-facing signal, not wait for crash metrics. I would confirm affected app versions, regions, and rollout cohort, then stop the rollout. I would check whether the failure is in the app, API contract, payment provider, or configuration using request correlation and the release timeline. If a flag or backend mitigation can safely restore checkout, I would use it while preserving evidence. I would communicate impact and the next update time. After mitigation, I would verify checkout success returns to baseline, then run a blameless review and add a test or compatibility gate that covers the failure."

Follow-ups: When is rollback unsafe? What if only one OEM is affected? What if telemetry is missing? Who decides whether to disable a revenue-critical feature? How do you handle an incident caused by a third-party SDK?

## 11. Release readiness scorecard

| Area | Evidence |
|---|---|
| Compatibility | Supported old clients work with the new backend |
| Data | Migration, recovery, and sign-out behavior are tested |
| Quality | Critical journeys pass on representative devices |
| Performance | Startup, jank, memory, and battery have no unacceptable regression |
| Observability | Success and failure events have clear definitions |
| Rollout | Cohorts, gates, and stop conditions are documented |
| Recovery | Kill switch, mitigation, and rollback limits are known |
| Ownership | Release and incident roles are assigned |

A release is not safe because the team feels confident. It is safe when likely failure modes are understood, impact can be limited, and recovery can be verified.

## Senior-level rollout and incident-command answers

### “What are rollout guardrails?”
Predefined user-impact metrics and thresholds that determine whether to expand, pause or roll back. Include client and backend signals, cohort segmentation, minimum observation time and an explicit decision owner. A rollout percentage alone is not a safety strategy.

### “When do you roll back versus use a feature flag?”
For mobile clients, distinguish stopping a staged rollout from reverting binaries already installed: app stores generally do not provide an immediate forced downgrade path. Halt expansion, disable a server-controlled feature when safe, roll back backend/configuration independently, or ship a forward fix. Consider persisted-schema compatibility and already-committed data; a flag cannot undo either. For backend services, a binary rollback may be available if schema and protocol compatibility permit it.

### “What should incident command do?”
Maintain a shared timeline, assign investigation/mitigation/communications roles, state confirmed impact and hypotheses separately, make decisions explicit, and verify recovery against user outcomes. The incident lead coordinates; they should not become the only person debugging.
