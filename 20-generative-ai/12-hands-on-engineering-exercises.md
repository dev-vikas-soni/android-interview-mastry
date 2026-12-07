# 12. Hands-on GenAI Engineering Exercises

These are implementation briefs, not claims that runnable code already exists. Pin dependencies and record exact test commands/results before calling an implementation validated.

## 1. Typed model gateway

Build provider interface + adapter; typed request/response/errors; timeouts; bounded transient retry; correlation IDs; usage metadata; fake-provider tests. Acceptance: auth errors are not retried, timeout is distinct, and provider types do not leak into domain code.

## 2. Streaming parser

Consume events where network chunks split UTF-8, delimiters, and JSON. Test multiple events/chunk, malformed event, terminal error, abrupt disconnect, cancellation, and output cap. Acceptance: incomplete streams never report successful completion.

## 3. Minimal RAG

Ingest a versioned corpus, parse/chunk/embed/index, retrieve, optionally rerank, and generate citations. Test relevant/irrelevant query, contradiction, stale/deleted document, missing ACL, cross-tenant attempt, and empty retrieval. Acceptance: unauthorized text never reaches model context; citations refer to retrieved IDs; insufficient evidence abstains.

## 4. Tool state machine

Implement read-only lookup and mock side-effecting tool. States: proposed → validated → approval → executing → succeeded/failed/unknown → reconciled. Test duplicate proposal, malformed args, revoked access, timeout after remote success, retry, and approval bound to changed parameters. Acceptance: duplicate operation harmless; unknown outcome reconciled before retry.

## 5. Evaluation harness

Version dataset; compare baseline/candidate prompt or model. Measure correctness, schema validity, recall, citation support, abstention, latency, and cost. Acceptance: report slice regressions; no release decision relies only on an LLM judge.

## 6. Production readiness review

Produce threat model, data classification, tenant/deletion policy, latency/cost budget, rate limits, fallback, prompt/model/index versioning, dashboards, canary/rollback, kill switch, and incident plan.

## Capstone

Build an enterprise support assistant with authorized retrieval, grounded citations, read-only order lookup, explicit approval for a mock refund, evaluation dataset, and failure-injection suite. The LLM must not own identity, authorization, or final side-effect decisions.
