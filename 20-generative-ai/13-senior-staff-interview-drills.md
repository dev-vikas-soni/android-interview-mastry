# 13. Senior/Staff Generative AI Interview Drills

## 1. Why not always use the strongest model?

Discuss task quality, latency, cost, availability, data policy, context, and routing. Choose through representative evaluation, not brand preference.

## 2. Citations exist but answers are wrong

Citation presence is not entailment. Inspect retrieval relevance, freshness, chunking, contradictory evidence, synthesis, and citation mapping. Add claim-level support evaluation and abstention.

## 3. Can a system prompt solve prompt injection?

No. Explain untrusted input, least-privilege tools, server-side authorization, argument validation, output handling, approvals, and adversarial testing.

## 4. Agent executed a payment twice

Explain idempotency, durable operation IDs, uncertain outcomes, reconciliation, and why model intent is not an execution ledger.

## 5. Fine-tuning removes hallucinations, right?

Challenge the premise. Separate dynamic facts from task behavior; use retrieval, validation, abstention, and measured adaptation only where evidence supports it.

## 6. Compare two providers

Use the same held-out tasks and constraints. Compare slice-level quality, safety, latency distribution, throughput, cost per successful task, tool behavior, data handling, and migration effort. Canary and preserve rollback.

## 7. Establish a platform for multiple teams

Provide provider adapters, identity/tenant context, safe tool registry, retrieval primitives, evaluation harness, observability, cost attribution, versioning, and incident controls. Keep domain ownership with teams.

## 8. When should an agent be autonomous?

Start with the least autonomous design that meets the task. Increase autonomy only after realistic/adversarial evaluation, reversible or approval-gated actions, and safe stop/reconciliation exist.

## Staff rubric

| Dimension | Weak | Strong |
|---|---|---|
| Model | Treats output as truth | Understands probabilistic limits |
| Architecture | One prompt/API call | Explicit trust boundaries and deterministic services |
| Retrieval | “Add vector DB” | Ingestion, ACL, ranking, freshness, evaluation |
| Agents | Unlimited loop | Bounded state machine, least privilege, idempotency |
| Quality | Demo feedback | Versioned data, layered metrics, regression gates |
| Security | Prompt-only defense | Authorization outside model |
| Operations | Retry everything | Budgets, fallback, observability, rollback |
| Leadership | Picks vendor | Platform standards and adoption/outcome metrics |

Practice each answer in 2–3 minutes, then handle: what would change your recommendation; first metric watched; worst failure mode; what you would not automate; how to roll back. Score evidence and trade-offs, not jargon.
