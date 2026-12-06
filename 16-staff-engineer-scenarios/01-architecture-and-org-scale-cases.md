# Staff Engineer Cases — Architecture, Migration & Organization

These cases test judgement under incomplete information. There is rarely one correct architecture. The interviewer wants to see how you frame the problem, expose trade-offs, protect delivery, and make the decision measurable.

## Case 1: A monolithic Android app must be modularized

**Clarify first:** Is the pain build time, team ownership, release coupling, testability, or code reuse? What is the current dependency graph and where are the cycles? Which teams change the same areas?

**Approach:**
1. Measure configuration time, compile fan-out, incremental build time, and change coupling.
2. Identify a vertical slice with a stable boundary and a team willing to own it.
3. Add dependency rules and API contracts before moving code.
4. Move code without changing behavior.
5. Migrate callers incrementally and preserve rollback.
6. Measure build feedback time, defect rate, and team lead time.

**Trade-off:** More modules can increase configuration and dependency management cost. Module count is not the success metric.

## Case 2: Adopt Kotlin Multiplatform for a mature app

Clarify product goals: shared business logic, shared UI, faster feature delivery, consistent behavior, or SDK reuse. Map platform-specific requirements, native UX, team capability, build/release ownership, and target support.

Run a bounded pilot with a domain that has meaningful shared logic but limited platform coupling. Define success metrics such as defect parity, build time, release friction, API ergonomics, and maintenance cost. Keep platform-specific adapters and UI native where that is the better product choice.

Stop or narrow the effort if the pilot creates more interop/build cost than it removes. Do not propose a big-bang rewrite.

## Case 3: A shared SDK is blocking five product teams

Find the bottleneck: release cadence, API instability, unclear ownership, slow reviews, compatibility policy, or support load. Separate urgent consumer needs from the long-term API problem.

Create a public API contract, release train, deprecation policy, compatibility CI, consumer samples, and an escalation/support model. Delegate domain ownership to maintainers. Measure consumer upgrade time, breaking incidents, and support response.

Do not solve a coordination problem by adding another abstraction layer without an owner.

## Case 4: CI takes 45 minutes and teams bypass checks

Break the duration into queue time, configuration, compilation, unit tests, integration tests, packaging, and artifact upload. Identify the slowest critical path and flaky suites. Keep high-value correctness and security gates.

Use parallel execution and safe caching after measuring. Split fast PR feedback from full scheduled/release validation only when risk is understood. Protect remote caches and publishing credentials from untrusted code. Track time-to-feedback and escaped defects together.

## Case 5: A release causes a silent data-loss bug

First contain the impact: halt rollout, disable the affected path, or roll back. Establish affected cohorts and whether data can be recovered. Preserve evidence. Coordinate product, backend, support, and privacy/security owners.

Then reconstruct the state transition and failure boundary. Add tests for crash between local write and network acknowledgement, duplicate retry, migration, and process death. Add reconciliation/repair tooling if data may already be inconsistent. A crash-free metric is not sufficient evidence of recovery.

## Case 6: Two teams disagree on a platform API

Write down the user problem and non-negotiable constraints. Compare options for ergonomics, compatibility, operational burden, and migration cost. Identify the decision owner. Use a prototype or compatibility fixture if the disagreement is about actual behavior. Record the decision and revisit trigger.

A Staff engineer should not centralize every decision. Define principles and contracts so teams can make local choices safely.

## Case 7: Performance regresses only on low-end devices

Segment by device class, OS, app version, memory, and thermal state. Capture traces on representative hardware. Identify CPU, memory pressure, I/O, scheduling, GPU, or network cause. Mitigate quickly through staged rollback/flag where appropriate, then add a benchmark and production metric for the affected journey.

Avoid optimizing a proxy such as recomposition count without proving it explains the user-visible regression.

## Case 8: Build a decision memo

Use this structure:
- Customer/team problem and evidence.
- Goals and non-goals.
- Constraints and assumptions.
- Options, including status quo.
- Recommendation and trade-offs.
- Migration stages and accountable owners.
- Success metrics and guardrails.
- Risks, mitigations, rollback.
- Decision date and revisit triggers.

## How to answer any Staff case

1. Ask clarifying questions before drawing architecture.
2. State assumptions and separate facts from guesses.
3. Identify users, teams, and operational owners.
4. Compare at least two viable options.
5. Explain what you are deliberately not solving.
6. Propose a staged plan with rollback.
7. Define technical and business measures.
8. Explain how the team can continue delivering during the change.

## Interviewer follow-ups

- What evidence would make you change your recommendation?
- What is the smallest useful first step?
- Who owns the system after you move on?
- What happens if adoption stalls?
- Which risk cannot be mitigated by a feature flag?
- How will you prove the migration improved anything?

## Staff-level answer framework for organization-scale cases

For each scenario, make the decision legible:
- Customer/business outcome and current failure evidence.
- System/team boundaries and decision owners.
- Constraints, non-goals and reversible/irreversible choices.
- Options considered with operational and migration cost.
- Smallest experiment that reduces uncertainty.
- Rollout, rollback and compatibility strategy.
- Success metrics and leading indicators.
- Ownership transfer and mechanisms that keep working without you.

A Staff answer is not simply a technically elegant target architecture. It explains how multiple teams move from current state to target state without losing customer outcomes or creating an unowned platform.
