# Staff Case — Standardize the Mobile Platform Without Blocking Teams

## Situation
Several product teams maintain different networking, persistence, navigation, analytics, and release conventions. Leadership asks for a single platform. A blanket rewrite would stop feature delivery and centralize decisions in a platform team.

## Frame the outcome
Clarify the observed costs: duplicated defects, inconsistent security controls, slow onboarding, integration failures, build time, or operational blind spots. Define customer and engineering measures. Do not equate uniformity with quality.

## Segment capabilities by risk and reuse
Classify capabilities:
- **Mandatory guardrails:** authentication policy, secret redaction, dependency verification, minimum security controls.
- **Shared paved road:** networking, observability, build conventions, test infrastructure where adoption demonstrably reduces cost.
- **Team-owned choices:** feature state management, UI composition, local optimizations where no cross-team contract is needed.
- **Legacy exceptions:** documented owner, reason, risk, and migration/review date.

## Execution model
Create a small platform council with explicit decision rights, but keep implementation ownership close to consumers. Publish RFCs with alternatives and migration cost. Build one reference implementation and pilot with a willing team. Offer adapters and compatibility windows. Track adoption, escape hatches, defect rates, lead time, upgrade burden, and platform-team queue time.

## Funding and governance
A platform capability needs a product owner, roadmap, support expectations, versioning policy, deprecation path, and operational SLO. Avoid a central team that becomes a ticket queue for every feature. Prefer self-service documentation, examples, automated checks, and office hours.

## Decision triggers
Standardize when consistency materially reduces risk or repeated cost. Permit divergence when platform constraints differ or the shared abstraction would erase important platform capabilities. Revisit decisions when adoption cost exceeds benefit or the platform becomes a bottleneck.

## Interview answer
"I would not mandate a rewrite. I'd classify non-negotiable safety controls separately from optional paved roads, pilot the highest-value shared capability, and measure adoption and outcomes. Governance needs clear decision rights and a deprecation path, while teams retain autonomy where divergence is justified."

## Exercise
Write a one-page RFC with problem, non-goals, options, migration stages, success measures, decision owner, and revisit triggers.

**Validation:** organizational strategy exercise; no organization-specific facts are assumed.