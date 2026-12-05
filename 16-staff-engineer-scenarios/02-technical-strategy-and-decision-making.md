# Staff Technical Strategy & Decision-Making

## 1. Frame the decision

Separate the desired outcome from the proposed solution. Clarify who experiences the problem, what metric changes, what constraints are fixed, and what evidence would change the decision.

## 2. Compare options explicitly

For each option, evaluate customer impact, engineering cost, migration risk, reversibility, operational burden, security/privacy, and organizational ownership. Include doing nothing or a smaller experiment as a legitimate option.

## 3. Reversibility

Prefer reversible decisions when uncertainty is high. For hard-to-reverse decisions, invest in prototypes, architecture reviews, compatibility seams, and staged adoption before committing broadly.

## 4. Technical strategy memo outline

- Context and problem statement.
- Goals and non-goals.
- Current-state evidence and constraints.
- Options considered.
- Recommendation and trade-offs.
- Migration phases and ownership.
- Success metrics and guardrails.
- Risks, mitigations, and rollback.
- Revisit triggers.

## 5. Interview prompt

**The organization wants to adopt a new cross-platform stack.**

Do not begin with a framework comparison alone. Clarify product strategy, platform parity, team skills, hiring, build/release ownership, native integration, accessibility, performance, and migration constraints. Propose a bounded pilot with explicit success/failure criteria and a path to stop safely.

## Evaluation rubric

Strong Staff answers make uncertainty visible, create alignment, establish ownership, and turn strategy into measurable execution. They do not rely on charisma or a technology preference.
