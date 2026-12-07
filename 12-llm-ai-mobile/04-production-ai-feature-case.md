# Production AI Feature — Grounded Support Assistant on Android

## Requirements and boundaries
A support assistant answers questions using approved help-center content and can propose account actions such as cancelling an order. Clarify latency, supported languages, data sensitivity, citations, offline behavior, user confirmation, and acceptable failure modes.

The mobile app authenticates to the product backend. The backend owns provider credentials, retrieval authorization, model selection, policy, rate/cost limits, and privileged tool execution. The model proposes; deterministic application services authorize and execute.

## Request and stream protocol
Use an application-owned event schema rather than exposing provider JSON directly. Typical events: started, text delta, citation, tool proposed, tool status, usage, completed, and typed failure. Include request/run ID and sequence number. Define whether reconnect resumes by cursor or starts a new generation; never pretend a partially received stream can always resume exactly.

Bound client buffers and render accumulated text at a controlled cadence rather than forcing UI work for every token. Cancellation must propagate from UI/ViewModel through repository and backend; server-side cancellation and provider cancellation are best effort and should be observable.

## Retrieval and grounding
Retrieval pipeline: authenticate user → authorize corpus/document scope → retrieve candidates → filter by ACL and freshness → rerank → construct bounded context → generate answer with source metadata → validate citations. A citation link is not proof of entailment. Evaluate retrieval recall separately from answer correctness and citation support.

Treat retrieved text, web pages, tool output, and user uploads as untrusted data. Prompt injection must not change system policy or grant tools. Enforce authorization outside the model and validate every tool argument against a schema and current user permissions.

## Side-effecting tools
For a proposed cancellation, backend validates ownership, current order state, policy, and confirmation requirement. Use an idempotency key for the action. Persist tool execution state so a timeout after backend commit can be reconciled without duplicate action. Require explicit confirmation for consequential operations and show the user exactly what will happen.

## Evaluation
Maintain versioned test sets for retrieval, answer quality, citations, refusal, prompt injection, tool argument correctness, and policy compliance. Use deterministic checks for authorization/schema/invariants; model-based grading can supplement but must not be the sole release gate. Segment by model/prompt/retriever version and monitor cost, latency, abandonment, tool success, unsupported claims, and user feedback.

## Mobile failure cases
Handle backgrounding, process death, connectivity changes, duplicate submit, expired auth, stream truncation, cancellation races, and app upgrades. Persist only what is needed; apply retention and deletion policy to prompts, retrieved content, and generated transcripts.

## Interview answer
"I'd make the mobile client a thin authenticated streaming consumer. The backend owns retrieval permissions and tools; the model cannot authorize. I'd use typed events, explicit cancellation and bounded buffers, idempotent tool execution, and separate evaluation of retrieval, answer, citations and policy. I'd roll out by cohort and model version with cost and safety guardrails."

## Exercise
Threat-model an order-cancellation tool, define its state machine and idempotency contract, and design an evaluation suite that catches retrieval misses and unauthorized action attempts.

**Validation:** architecture case study; no provider integration or model evaluation was executed.