# 8. Evaluation and Quality Engineering

## Evaluate the system, not a demo

A GenAI workflow is multi-stage and often nondeterministic. Evaluate retrieval, generation, tool selection, policy enforcement, and end-to-end task success separately. A single aggregate score can hide a critical failure slice.

## Dataset design

Include representative requests, acceptable answers, evidence labels, expected tool decisions, abstention/refusal cases, adversarial inputs, malformed data, and slices by language, tenant, document type, and difficulty. Version datasets, preserve label provenance, adjudicate disagreements, and keep a held-out release set.

## Metrics by layer

| Layer | Metrics |
|---|---|
| Retrieval | Recall@k, precision@k, MRR, nDCG, freshness |
| Answers | Correctness, faithfulness, completeness, citation support |
| Extraction | Precision, recall, F1, exact match, field accuracy |
| Tools | Selection accuracy, argument validity, authorization violations |
| Safety | Harmful completion, refusal precision/recall, leakage |
| Operations | p50/p95 latency, timeout, cost per successful task |
| Product | Task completion, correction, escalation, abandonment |

Unauthorized access should have a zero-tolerance target with explicit negative tests.

## LLM-as-judge

A model judge may scale qualitative review but can share model biases, prefer verbosity, miss subtle factual errors, and vary with wording/order. Calibrate against human labels, blind model identity when practical, audit disagreements, and use deterministic checks for schemas, citations, and permissions.

## Online evaluation and release gates

Use canaries and monitor task completion, user corrections, escalation, latency, and cost. Define privacy-safe sampling and retention first. Release gates should include critical slice thresholds, regression tolerance, zero critical leakage, latency/cost budgets, fallback verification, version metadata, and rollback.

## Error analysis

Classify failures: missing evidence, wrong retrieval, instruction conflict, generation error, invalid schema, tool misuse, stale data, over-refusal, or transport defect. Fix the responsible layer instead of prompt-tuning every symptom.

## Interview answer

To prove a model is better: compare against a stable baseline on a held-out dataset, use paired/sliced metrics, human adjudication for ambiguity, repeated runs where needed, online canary, and rollback. Include cost and latency.
