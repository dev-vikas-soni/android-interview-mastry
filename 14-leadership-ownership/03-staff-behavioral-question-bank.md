# Staff Android Engineer — Behavioral Question Bank

This chapter is a practice bank, not a script to memorize. Interviewers ask for evidence. They will challenge vague claims, ask what you personally did, and look for how you handled disagreement, risk, and failure.

## 1. Scope and impact

**Q: Tell me about a project where your impact went beyond your own team.**

Strong answer: Explain the business problem, teams affected, why the current approach did not scale, how you aligned owners, what mechanisms you introduced, and measurable results. Make your personal contribution clear without taking credit for the whole team.

Follow-ups:
- Which teams disagreed?
- What did you personally decide?
- What evidence changed the plan?
- What continued after you left?

**Q: How do you decide whether a problem deserves Staff-level attention?**

Strong answer: Look for repeated cross-team friction, systemic risk, high customer impact, or decisions that are expensive to reverse. Do not escalate every technical issue. Help the closest team solve local problems and focus your time where leverage is broader.

## 2. Technical disagreement

**Q: Describe a major architecture disagreement.**

Strong answer: Present the competing options fairly. Explain constraints and evidence, who owned the decision, how you tested assumptions, and how you supported the final choice. Include what you learned or changed.

Follow-ups:
- What was the strongest argument against your proposal?
- Did you change your mind?
- What if the decision failed?
- How did you avoid making it personal?

**Q: A principal engineer rejects your proposal. What do you do?**

Strong answer: Ask which risk or assumption concerns them. Bring evidence, narrow the decision, prototype the uncertain part, or revise the proposal. If they are the decision owner and the decision is safe, commit after disagreement. Escalate only for unresolved material risk or unclear ownership.

## 3. Delivery and prioritization

**Q: Product wants a deadline that the team says is unsafe.**

Strong answer: Make the scope/risk trade-off explicit. Offer a smaller safe release, staged rollout, or a date change. Identify non-negotiable quality/security controls. Give stakeholders options and consequences instead of saying only “no.”

**Q: Tell me about a time you cut scope.**

Strong answer: Explain what you removed, why it was lower value, what risk it reduced, and how you protected the core user outcome. Include how you communicated the decision and what happened after release.

**Q: A dependency team misses its commitment.**

Strong answer: Surface the risk early, confirm the dependency and owner, create a fallback or sequence change, and renegotiate scope. Do not silently absorb the delay and surprise stakeholders at the deadline.

## 4. Failure and accountability

**Q: Tell me about a technical decision you got wrong.**

Strong answer: Own the decision, explain what information you missed, how the impact was contained, and what mechanism changed afterward. Avoid disguising a humblebrag as a failure.

Follow-ups:
- Who was affected?
- When did you know?
- What did you communicate?
- What would you do differently?
- How do you know the same failure is less likely?

**Q: Describe a production incident you led.**

Strong answer: Separate mitigation from root-cause analysis. State customer impact, your role, decision timeline, coordination, recovery verification, and lasting prevention. Do not claim root cause before evidence supports it.

## 5. Mentoring and team growth

**Q: How did you help an engineer grow into a larger role?**

Strong answer: Describe their goal, the ownership opportunity, decision boundaries, feedback, and observable growth in independence or scope. The result should be that they can do more without depending on you.

**Q: What do you do when a strong engineer dominates design discussions?**

Strong answer: Set discussion norms, invite written proposals and quieter voices, ask for evidence, and separate idea quality from seniority. Address repeated behavior privately and directly.

## 6. Influence and organizational design

**Q: How did you introduce a standard across teams?**

Strong answer: Explain the repeated problem, why a standard was needed, which parts had to be common and which could vary, how teams helped shape it, and how adoption was measured. A document alone is not adoption.

**Q: How do you balance platform consistency and team autonomy?**

Strong answer: Standardize interfaces, security, compatibility, observability and operational guardrails. Allow local implementation choices where they do not create shared risk. Make exceptions explicit and reviewable.

## 7. Strategy and technical debt

**Q: How do you prioritize technical debt against features?**

Strong answer: Translate debt into delivery delay, incidents, defect risk, build time, operational cost, or blocked product work. Propose a bounded investment and measure whether it reduces that cost.

**Q: When would you stop a migration?**

Strong answer: Define success and stop conditions before starting. Stop or narrow when the original problem disappears, the pilot disproves the benefit, cost exceeds value, or the migration creates unacceptable product risk. Do not continue because of sunk cost.

## 8. Ethics and trust

**Q: You discover a security risk just before launch.**

Strong answer: Assess exploitability and impact with security owners, contain the path, communicate clearly, and offer a safe release alternative. Do not hide the risk to protect a date.

**Q: A stakeholder asks you to present uncertain metrics as proven improvement.**

Strong answer: Refuse to misrepresent evidence. Explain what is known, what is uncertain, and what measurement is needed. Trust is a long-term engineering asset.

## 9. Answer structure

Use a natural narrative:
- **Context:** What was happening and why it mattered.
- **Stakes:** Customer, business, technical or team risk.
- **Your role:** What you owned and what others owned.
- **Options:** What alternatives you considered.
- **Action:** Decisions, influence, communication and execution.
- **Outcome:** Measurable result and side effects.
- **Reflection:** What you learned and would change.

Keep the initial answer to roughly two minutes, then let follow-ups explore details. Do not force every answer into an identical acronym if it makes the story sound rehearsed.

## 10. Evidence checklist

Before the interview, prepare real examples with:
- Baseline and after metrics where available.
- A concrete decision and trade-off.
- Stakeholders and disagreement.
- Your personal contribution.
- Failure mode and mitigation.
- What other engineers learned or owned afterward.
- One thing you would do differently.

Never invent metrics. If you do not have an exact number, describe the evidence honestly and say what was measured.

## 11. Mock interview scoring

Score each answer from 1–4:

| Dimension | 1 — Weak | 4 — Strong |
|---|---|---|
| Ownership | Vague “we” story | Clear personal decisions and accountability |
| Judgement | One obvious solution | Options, trade-offs and evidence |
| Influence | Relies on authority | Aligns people without taking over |
| Delivery | No execution detail | Staged plan, owners and risk controls |
| Impact | Claims success | Measurable customer/team outcome |
| Reflection | No learning | Specific change in future behavior |

A strong Staff candidate does not need a heroic story for every question. They need credible evidence of sound judgement, healthy collaboration, and repeatable impact.

## Answer quality rubric

For every behavioral answer, prepare evidence for:
- Context and stakes, including customer/business impact.
- Your actual decision authority and personal contribution.
- Alternatives considered and rejected.
- Conflict, uncertainty or failure encountered.
- Measurable result and how it was measured.
- What changed in the team/system after the work.
- What you learned and would do differently.

Avoid invented metrics, generic “we collaborated” summaries, and stories where the only impact is code shipped. Staff-level leverage should be visible in improved decisions, autonomy, reliability or outcomes beyond one implementation.


## 12. Worked answer structure: disagreement that changes the plan

Use this as a rehearsal scaffold, not a story to claim as your own. Replace every bracket with a real event and evidence.

**Question: Tell me about a time you changed your recommendation after a senior engineer challenged it.**

> “We were deciding [specific decision] because [customer or delivery problem]. I initially recommended [option A] based on [evidence/assumption]. [Person/team] challenged [specific assumption] and made the case for [option B]. I asked what evidence would distinguish the options, and we found [new evidence, prototype result, production data or compatibility constraint].
>
> I changed [part of the proposal] but retained [non-negotiable requirement], because [reason]. I made the decision owner and trade-off explicit, then agreed on [small experiment or rollout] with [guardrail and stop condition]. My contribution was [your actual action]; [other people] owned [their contributions].
>
> The outcome was [measured result or honest qualitative evidence]. The downside was [cost/compromise]. In retrospect, I would [specific improvement]. The lasting change was [decision mechanism, test, ownership model or reusable learning], not just the implementation.”

**Interviewer probes to prepare:**
- What was your original assumption, and why was it reasonable at the time?
- What exact evidence changed your mind?
- Did you disagree with the final decision? How did you commit?
- What did you stop doing or de-scope?
- What metric could have shown the decision was wrong?
- What would the other engineer say about your behavior?

**Scoring:** a strong answer contains a real reversal or meaningful adjustment, gives the opposing view its strongest form, distinguishes your work from the team's, and names a measurable revisit trigger. “I listened and we aligned” is not enough.

## 13. Worked answer structure: failure with accountability

**Question: Tell me about a decision you owned that caused a production problem.**

Cover the decision and the information available at the time; the missed assumption; how you detected customer impact; the immediate containment; who you informed and when; how you separated confirmed facts from hypotheses; the technical and process changes; and the evidence that recurrence risk fell. Do not claim that adding a test “prevents” the whole class of failures unless the test covers the relevant boundary. State residual risk.

A credible answer can include a decision that was reasonable but incomplete. Avoid blaming a teammate, vendor, or “communication issue” without explaining what you personally could have changed.
