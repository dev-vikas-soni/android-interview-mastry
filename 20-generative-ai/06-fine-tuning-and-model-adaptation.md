# 6. Fine-Tuning and Model Adaptation

## Choose the intervention by failure mode

| Failure | First intervention |
|---|---|
| Missing current/private facts | RAG or trusted API/tool |
| Inconsistent output format | Schema-constrained output and validation |
| Ambiguous instructions | Prompt/context redesign |
| Repeated task behavior/style is weak | Curated examples; evaluate fine-tuning |
| Latency/cost too high | Smaller model, routing, caching, shorter context |
| Deterministic business rule | Ordinary code |

Fine-tuning is not a replacement for retrieval of changing facts or authorization.

## Supervised fine-tuning

Train on curated input/output examples. Dataset quality, coverage, deduplication, label consistency, rights, and provenance matter more than raw volume. Split by source/entity/time where appropriate to reduce leakage. Keep a held-out set untouched by training and prompt iteration.

## Parameter-efficient adaptation

LoRA-style methods train adapter parameters rather than all model weights. They can reduce training/storage cost, but serving compatibility, adapter composition, and measured quality still matter. A low-rank adapter does not automatically improve the task.

## Data governance

Establish lawful use and retention; remove secrets and unnecessary personal data; deduplicate; inspect label disagreements; balance critical slices; document synthetic data and provenance; honor deletion obligations.

## Evaluation

Compare base and adapted models on target-task accuracy, robustness, safety/refusal, language slices, latency, memory, and cost. Check regressions outside the target task. Use repeated runs or uncertainty estimates where output variance matters.

## Routing and distillation

A router can send simple requests to a smaller model and complex ones to a stronger model. Evaluate routing errors. Distillation transfers behavior from a teacher into a smaller model; teacher outputs are fallible labels and need validation.

## Scenario

A team wants fine-tuning to fix policy hallucinations. First ask whether policies change and whether the system retrieves authoritative sources. Dynamic facts belong in retrieval; fine-tuning may teach format or task behavior, not guarantee current truth.
