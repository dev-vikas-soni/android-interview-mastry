# Staff Technical Strategy & Decision-Making

## 1. Frame the decision

Separate the desired outcome from the proposed solution. Clarify who experiences the problem, what metric should change, what constraints are fixed, what uncertainty remains, and what evidence would change the decision. Include the option to do nothing or run a smaller experiment.

A useful opening is: "Before choosing a technology, I want to understand the cost we are trying to reduce and the constraints we cannot violate." This prevents a strategy discussion from becoming a debate about tool preference.

## 2. Compare options explicitly

Evaluate customer impact, engineering cost, migration risk, reversibility, operational burden, security/privacy, hiring/team capability, and ownership. Do not compare only feature lists or benchmark numbers without the workload and constraints.

| Dimension | Questions to ask |
|---|---|
| Customer outcome | Which defect, delay, or capability improves? |
| Technical fit | Does it support required platform behavior and scale? |
| Migration | Can adoption be incremental and coexist with old clients? |
| Operations | Who builds, releases, monitors, supports, and upgrades it? |
| Organization | Which teams gain/lose autonomy? Who owns shared contracts? |
| Reversibility | Can we stop or roll back without data loss or a rewrite? |
| Evidence | What measurement would confirm or disprove the hypothesis? |

Include the status quo as a real option. A new platform is not automatically better than improving the current architecture.

## 3. Reversibility and staged commitment

Prefer reversible decisions when uncertainty is high. For hard-to-reverse decisions, invest in prototypes, architecture reviews, compatibility seams, and staged adoption. Define stop conditions and rollback before the first production migration.

Separate decisions into:
- **Easy to reverse:** local implementation choices, small library adoption, isolated experiments.
- **Costly to reverse:** public SDK contracts, persistent data formats, cross-team module boundaries, platform migration.
- **Hard to reverse:** user data migration, external API commitments, signing/distribution model, large-scale rewrite.

Spend more validation effort on decisions with high reversal cost and high uncertainty.

## 4. Technical strategy memo

- Context, customer problem, and evidence.
- Goals and non-goals.
- Constraints and assumptions.
- Options considered, including status quo.
- Recommendation and explicit trade-offs.
- Migration phases, ownership, and dependencies.
- Success metrics and guardrails.
- Risks, mitigations, and rollback.
- Revisit triggers and decision date.

The memo should make a decision easier, not hide uncertainty behind a long document. State which facts are measured, which are assumptions, and what experiment will resolve the largest uncertainty.

## 5. Strategy execution

Translate direction into a roadmap with accountable owners, milestones, decision checkpoints, and cross-team dependencies. Make the smallest useful platform capability available early. Avoid a strategy that produces only architecture diagrams and no adoption path.

Track leading indicators (pilot adoption, migration friction, build time, API stability) and lagging indicators (defect rate, lead time, customer outcomes). Revisit the strategy when evidence changes. A migration can be technically successful but organizationally unsuccessful if teams cannot adopt or support it.

## 6. Cross-team alignment

Identify teams affected, their incentives, and decision rights. Establish shared principles and contracts, create forums for unresolved trade-offs, and document decisions. A Staff engineer should make teams more autonomous rather than centralize every technical decision.

Define:
- Who owns the final decision.
- Which interfaces are mandatory.
- Which implementation choices remain local.
- How exceptions are requested and reviewed.
- Who supports consumers after the initial project ends.

## 7. Worked interview case: adopt a cross-platform stack

**Prompt:** Leadership wants to move a mature Android and iOS product to a shared cross-platform stack to reduce duplicated work.

**Clarify first:**
- Is the goal fewer parity bugs, faster feature delivery, smaller teams, shared UI, or SDK reuse?
- Which parts are duplicated today: domain rules, networking, persistence, UI, or release logic?
- Which native capabilities and UX requirements are non-negotiable?
- How many teams own the apps and shared modules?
- What are the current build, test, release, and incident costs?
- What is the supported OS/device matrix and migration window?

**Compare viable options:**
1. Keep both apps native and improve shared API contracts/tooling.
2. Share a bounded Kotlin domain/data layer while retaining native UI.
3. Share selected UI as well, if design/accessibility and platform needs justify it.
4. Rewrite both apps, only if evidence shows incremental migration cannot reach the business goal.

**Recommended approach:** Start with a bounded pilot in logic that is genuinely duplicated and has deterministic behavior. Keep platform APIs behind explicit adapters. Compile and test both Android and iOS consumers. Baseline defect parity, change lead time, build/CI duration, integration friction, and maintenance ownership. Set a time-box and stop conditions before expanding.

**Risks to discuss:** Kotlin/Gradle/Xcode compatibility, native interop ergonomics, build times, platform-specific lifecycle/background behavior, debugging, release coordination, library support, and the risk of creating a shared team bottleneck.

## 8. Example of a strong Staff answer

"I would not commit to a shared-code percentage or a rewrite before identifying the cost we want to reduce. I would map duplicated behavior and platform-specific constraints, then compare keeping the apps native, sharing domain/data logic, and sharing UI. I would choose a pilot with meaningful business logic but low platform coupling. Before starting, I would record the current defect rate, feature lead time, build/CI cost, and consumer integration effort. The pilot would have an owner on each platform, a compatibility test in both apps, and an explicit stop condition. If shared code improves consistency but makes releases or debugging materially harder, I would narrow the boundary rather than expand it. I would scale only after the pilot demonstrates measurable product and team benefit."

Do not memorize this as a script. Replace the measurements and constraints with evidence from a real project. Never invent metrics; if the team did not measure a baseline, say what proxy evidence you have and how you would instrument the next phase.

## 9. Interview questions

- **How do you make a decision with incomplete data?** State assumptions, bound risk, gather evidence, and choose a reversible experiment where possible.
- **How do you know strategy works?** Adoption and outcome metrics, not document completion.
- **How do you handle disagreement?** Shared problem framing, evidence, decision rights, and documented trade-offs.
- **When do you revisit?** Predefined triggers or materially changed assumptions.
- **How do you avoid becoming a bottleneck?** Delegate decisions with principles, contracts, and escalation boundaries.
- **What if the pilot misses its goals?** Diagnose whether the hypothesis, implementation, or adoption failed; narrow or stop rather than defending sunk cost.

## 10. Practice lab

Write a two-page decision memo for modularizing a monolith or adopting KMP. Include status quo, options, cost/risk, pilot scope, measurable exit criteria, migration ownership, and rollback. Prepare to defend the decision under skeptical follow-ups:
- What evidence would change your recommendation?
- What is the smallest useful first step?
- Who owns the system after you move on?
- What happens if adoption stalls?
- Which risk cannot be mitigated by a feature flag?

## Evaluation rubric

Strong Staff answers turn ambiguity into an executable decision, create alignment without relying on authority, account for organizational costs, and define how the decision will be measured and revisited. Weak answers start with a preferred technology, hide assumptions, ignore migration ownership, or define success as completing the architecture work.
