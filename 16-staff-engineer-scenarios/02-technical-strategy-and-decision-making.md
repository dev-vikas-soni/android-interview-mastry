# Staff Technical Strategy & Decision-Making

## 1. Frame the decision

Separate the desired outcome from the proposed solution. Clarify who experiences the problem, what metric should change, what constraints are fixed, what uncertainty remains, and what evidence would change the decision. Include the option to do nothing or run a smaller experiment.

## 2. Compare options explicitly

Evaluate customer impact, engineering cost, migration risk, reversibility, operational burden, security/privacy, hiring/team capability, and ownership. Make trade-offs visible. Do not compare only feature lists or benchmark numbers without the workload and constraints.

## 3. Reversibility and staged commitment

Prefer reversible decisions when uncertainty is high. For hard-to-reverse decisions, invest in prototypes, architecture reviews, compatibility seams, and staged adoption. Define stop conditions and rollback before the first production migration.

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

## 5. Strategy execution

Translate direction into a roadmap with accountable owners, milestones, decision checkpoints, and cross-team dependencies. Make the smallest useful platform capability available early. Avoid a strategy that produces only architecture diagrams and no adoption path.

Track leading indicators (pilot adoption, migration friction, build time, API stability) and lagging indicators (defect rate, lead time, customer outcomes). Revisit the strategy when evidence changes.

## 6. Cross-team alignment

Identify teams affected, their incentives, and decision rights. Establish shared principles and contracts, create forums for unresolved trade-offs, and document decisions. A Staff engineer should make teams more autonomous rather than centralize every technical decision.

## 7. Interview prompt: adopt a cross-platform stack

Clarify product strategy, platform parity, native UX, team skills, hiring, build/release ownership, accessibility, performance, and migration constraints. Propose a bounded pilot with measurable success/failure criteria and a safe stop path. Explain what should remain native and how you will avoid a big-bang rewrite.

## 8. Interview questions

- **How do you make a decision with incomplete data?** State assumptions, bound risk, gather evidence, and choose reversible experiment where possible.
- **How do you know strategy works?** Adoption and outcome metrics, not document completion.
- **How handle disagreement?** Shared problem framing, evidence, decision rights, and documented trade-offs.
- **When do you revisit?** Predefined triggers or materially changed assumptions.
- **How avoid becoming bottleneck?** Delegate decisions with principles, contracts, and escalation boundaries.

## 9. Practice lab

Write a two-page decision memo for modularizing a monolith or adopting KMP. Include status quo, options, cost/risk, pilot scope, measurable exit criteria, migration ownership, and rollback. Prepare to defend the decision under skeptical follow-ups.

## Evaluation rubric

Strong Staff answers turn ambiguity into an executable decision, create alignment without relying on authority, account for organizational costs, and define how the decision will be measured and revisited.
