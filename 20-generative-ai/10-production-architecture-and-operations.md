# 10. Production Architecture and Operations

## Reference architecture

Authenticated gateway → request validation/policy → conversation/task state → provider adapter → retrieval/tool services → output validation → streaming response. Add evaluation, observability, cost accounting, and incident controls. Provider credentials stay server-side. Durable business state should not depend on provider conversation retention unless guarantees meet product needs.

## Latency and concurrency

Break down queueing, auth, retrieval, reranking, model time-to-first-token, generation, tool execution, and serialization. Measure p50/p95/p99 by stage. Streaming improves perceived latency, not necessarily total completion time. Bound fan-out, queues, and concurrent streams; use admission control and tenant fairness.

## Cost controls

Track input/output tokens, embeddings, reranking, tool calls, retries, and cost per successful task. Reduce context, cap output, cache safely, route simple tasks to smaller models, batch offline work, and cancel abandoned requests. Cache keys must include model/prompt/data version and tenant/authorization dimensions; never share private answers across principals.

## Reliability

Define behavior for provider outage, rate limits, timeouts, malformed output, retrieval outage, and tool failure. Use bounded retry, circuit breaker, fallback, queueing, or graceful degradation. Fallback must preserve quality and security. Side-effecting calls require idempotency and status reconciliation.

## Observability

Correlate API, retrieval, model, and tool spans. Record model/prompt/index versions, latency, token usage, finish reason, error category, evidence IDs, and tool outcomes. Redact user content/secrets. Dashboard success, time-to-first-token, p95, throttling, cost/task, stale/empty retrieval, schema failures, escalation, and abstention.

## Deployment

Version prompt, model, tool schema, index, and dataset independently. Use offline gates, shadow evaluation, canaries, cohort analysis, and rollback. Provider aliases can change; pin versions where possible and requalify upgrades.

## Incident drill

p95 doubles and cost rises. Compare cohorts and inspect model revision, input size, retrieval count, reranker, retries, tool loops, queueing, concurrency, and cache hit rate. Mitigate the dominant stage, then add a regression and guardrail.
