# 2. Inference, Prompting and Context Engineering

## Prompt as an interface contract

A useful prompt defines task, constraints, evidence boundaries, available tools, output contract, and uncertainty behavior. Structure it around: task/role; goal and non-goals; trusted instructions; clearly delimited untrusted content; allowed tools; schema; and minimal examples where they remove ambiguity.

Provider role semantics differ. Do not assume identical instruction precedence across vendors. Retrieved text is data, not privileged instruction. Delimiters help interpretation but are not a security boundary.

## Context engineering

Context engineering is deliberate selection, ordering, compression, and lifecycle management of model input. Prioritize authoritative, current, relevant evidence; retain timestamps and source IDs; remove duplicate chunks and irrelevant history; and preserve critical workflow state in typed records rather than relying on transcript summaries.

A summary can lose constraints. Keep business rules and authorization in code, not in a prompt.

## Prompt patterns

- Classification: define labels, decision rules, and an unknown class.
- Extraction: define field types, normalization, and missing/null semantics.
- Grounded answering: require evidence IDs and abstention when support is inadequate.
- Planning: ask for a proposal, then validate each step in orchestration.
- Transformation: state invariants that must be preserved.

Ask for concise rationale, assumptions, or evidence references—not hidden chain-of-thought.

## Prompt injection

Direct injection arrives from a user; indirect injection arrives in documents, web pages, email, code, images, or tool output. Treat external content as untrusted. Enforce tenant/resource authorization in services; expose narrow typed tools; validate destinations and parameters; require approval for sensitive actions; and never let model text grant permissions.

## Versioning and experiments

Version prompts and record model ID, inference settings, dataset version, expected behavior, known regressions, and rollout cohort. Compare with a baseline. Change one major variable at a time when diagnosing. Keep a regression set across languages, document types, and adversarial cases.

## Failure analysis

| Symptom | Likely cause | Response |
|---|---|---|
| Long prompt, poor result | Irrelevant/conflicting context | Retrieve smaller, ranked evidence |
| Inconsistent JSON | Prose-only format contract | Schema mode plus local validation |
| Document instruction followed | Untrusted content/overpowered tools | Enforce trust boundaries and least privilege |
| Prompt change breaks another task | No regression suite | Version and evaluate across task slices |

## Scenario

A prompt works on curated examples but fails on customer documents. Inspect OCR noise, language, injection, truncation, source conflicts, and output validation. Improve the responsible layer; do not reflexively make the prompt longer.

## Exercises

Write extraction instructions distinguishing absent, unknown, and null. Create injection tests and identify controls enforced outside the model. Define prompt rollout and rollback criteria.
