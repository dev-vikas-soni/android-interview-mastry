# 11. GenAI System Design Interview Cases

Use a repeatable structure: clarify task/users; define quality, latency, cost, and safety targets; draw data flow and trust boundaries; compare options; enumerate failures; define evaluation, rollout, and rollback.

## Case A — Enterprise knowledge assistant

**Flow:** source connectors → parsing/versioning → ACL-aware chunk/index → authenticated retrieval → hybrid search/rerank → grounded generation → citation validation.

Critical decisions: apply ACL before content reaches the model; propagate updates/deletion/revocation to indexes and caches; surface conflicting/stale sources; measure retrieval recall, faithfulness, citation support, freshness, latency, and leakage.

Failure probes: employee changes team, document revoked, stale cache, empty retrieval, contradictory policies, malicious PDF instructions.

## Case B — Support agent with tools

**Flow:** authenticated conversation → bounded orchestration → read-only order lookup → policy service → approval → idempotent refund operation → audit.

Model proposes; policy service authorizes. Refund limits/account ownership are deterministic. Timeout requires reconciliation, not blind replay. Ambiguous/high-risk cases escalate.

Failure probes: duplicate tool call, cross-account request, provider outage after approval, partial payment status, malicious order note.

## Case C — Document intelligence

**Flow:** secure upload → file validation → OCR/layout extraction → schema-constrained extraction → deterministic validation → human exception queue → versioned output.

Retain page/region provenance; distinguish absent, illegible, and null; validate arithmetic and IDs outside the model; measure field precision/recall and review burden.

Failure probes: poor scan, multiple currencies, table across pages, contradictory fields, injection in document.

## Capacity discussion

Ask request volume, input/output tokens, retrieval fan-out, concurrency, retention, and latency objectives. Estimate token throughput and quota needs; state assumptions instead of inventing benchmarks.

## Staff-level dimensions

Platform boundaries, provider portability, data governance, evaluation ownership, cost allocation, incident command, kill switches, rollback, and adoption strategy. Build paved roads without removing domain-team ownership.

## Answer template

1. Clarify task and failure severity.
2. State quality, latency, cost, privacy assumptions.
3. Draw data flow and trust boundary.
4. Explain that model proposes; services validate and authorize.
5. Define layered evaluation.
6. Explain degraded mode, rollout, and rollback.
