# LLM Streaming, Tool Calling & RAG on Mobile

## 1. End-to-end architecture

Keep provider credentials and privileged tools behind a backend. The mobile client authenticates to your service, submits a request, receives a normalized event stream, and renders incremental state. This allows provider changes, policy enforcement, rate limiting, auditing, and cost controls without shipping secret API keys in the app.

```mermaid
sequenceDiagram
 participant UI
 participant VM as ViewModel
 participant Repo
 participant B as Backend gateway
 participant L as Model provider
 UI->>VM: Submit prompt
 VM->>Repo: Start request
 Repo->>B: Authenticated request
 B->>L: Model request
 loop Stream events
 L-->>B: Token/tool/status event
 B-->>Repo: Normalized event
 Repo-->>VM: Domain event
 VM-->>UI: Incremental state
 end
 B-->>Repo: Terminal event and usage
 Repo-->>VM: Completed result
```

Treat streaming as a protocol, not string concatenation. Handle framing, partial UTF-8 boundaries, event IDs, reconnect semantics, cancellation, terminal markers, usage metadata, and malformed payloads. Keep transport parsing below the UI layer.

## 2. Event model and state machine

Represent events explicitly: Started, TextDelta, ToolProposed, ToolStatus, Usage, Completed, Failed, and Cancelled. The state holder accumulates deltas and publishes immutable snapshots. Bound buffers and define behavior when the app backgrounds or process dies.

Define whether reconnect resumes from an event cursor or starts a new generation. Never silently duplicate generated content after reconnect. If provider streaming cannot resume, communicate that retry may create a new billable run. Keep a stable run ID and idempotency key for backend orchestration.

## 3. Cancellation and resilience

Cancellation should stop client collection promptly and request backend/provider cancellation where supported. A network disconnect does not prove the model stopped generating. Define timeout, retry, partial-output retention, and billing semantics. Retry only when the operation is safe and the server can deduplicate or identify the run.

Apply bounded timeouts, buffer limits, concurrency limits, and exponential backoff with jitter for transient transport failures. Do not retry validation, authorization, or policy rejection.

## 4. Tool calling is an authorization boundary

The model proposes a tool call; deterministic code validates and authorizes it. Validate schema, authenticated user, tenant/resource ownership, permission, business invariants, rate limits, idempotency, and user confirmation for consequential actions. Never trust model-generated account IDs or permissions.

```mermaid
flowchart TD
 A[Model proposes tool call] --> B[Parse and schema validate]
 B --> C[Resolve identity from authenticated session]
 C --> D[Authorize resource and action]
 D --> E[Validate business invariants]
 E --> F{Confirmation required?}
 F -->|Yes| G[Obtain explicit user approval]
 F -->|No| H[Execute with idempotency key]
 G --> H
 H --> I[Audit outcome and return result]
```

The tool registry should be allowlisted and narrowly scoped. Separate read-only tools from side-effecting tools. Validate outputs before returning them to the model and redact secrets/PII.

## 5. RAG pipeline

Retrieval-augmented generation has distinct stages: ingest, normalize, chunk, embed, index, retrieve, filter/rerank, construct context, generate, and evaluate. Chunking should preserve semantic boundaries and metadata. Retrieval should enforce authorization before data enters model context, not merely after the answer is generated.

Track source IDs and version metadata so answers can cite the correct source. Define freshness, deletion propagation, tenant isolation, and re-indexing. Retrieval relevance and answer correctness are different metrics; a relevant passage can still be misinterpreted.

## 6. Prompt injection and untrusted context

Retrieved documents, web pages, user uploads, and tool outputs are data, not trusted instructions. Delimit content, preserve provenance, and keep policy outside retrieved text. Prompt wording is not an authorization control. Use deterministic allowlists and server-side permission checks before retrieval and tool execution.

## 7. Mobile-specific design

Account for flaky connectivity, backgrounding, process death, partial output, battery, and app upgrades. Persist only the minimum run metadata needed for recovery. Avoid storing sensitive prompts/responses unnecessarily; define retention, deletion, export, and telemetry policy. Provide accessible incremental rendering and avoid recomposing the entire transcript for every tiny token if batching is appropriate.

## 8. Evaluation and observability

Measure task success, groundedness, citation accuracy, retrieval recall/precision, tool selection/argument validity, unauthorized action rate, refusal quality, latency, cost, cancellation, and crash/ANR impact. Maintain representative offline evaluation sets and adversarial cases. Monitor privacy-aware production samples and compare model/prompt versions before rollout.

## 9. Interview questions

- **Why proxy provider calls through backend?** Protect secrets, centralize authorization, cost/rate limits, audit, and provider abstraction.
- **What if stream disconnects?** Stable run ID/cursor, explicit resume semantics, deduplication, or disclose restart semantics.
- **Can model call a privileged tool directly?** No; deterministic identity, authorization, validation, confirmation, and idempotency gate execution.
- **What makes RAG secure?** Authorization before retrieval, tenant isolation, provenance, and treating retrieved content as untrusted.
- **How evaluate quality?** Task-based offline sets plus groundedness, tool safety, latency, cost, and production monitoring.

## 10. Practice lab

Build a fake streaming backend that emits deltas, tool proposals, usage, and terminal events. Simulate disconnect/reconnect, cancellation, duplicate event IDs, malformed JSON, account switching, and a prompt-injection document. Verify that an unauthorized tool call cannot execute even if the model requests it.

## References
- [OpenAI API documentation](https://platform.openai.com/docs/)
- [OWASP Top 10 for LLM Applications](https://owasp.org/www-project-top-10-for-large-language-model-applications/)

## Senior-level streaming and RAG answers

### “How do you handle partial streaming output?”
Model the response as an incremental state machine: connecting, streaming, completed, interrupted, failed and cancelled. Append only validated deltas, bound accumulated content, and distinguish partial text from a completed answer. Reconnect/resume requires a server-supported cursor or request identity; do not assume a broken HTTP stream can resume transparently.

### “How do you prevent a slow client from consuming unbounded memory?”
Use bounded buffers, backpressure or cancellation, cap response size/token count, and stop generation when the user cancels or the owner is destroyed. Define whether intermediate deltas may be coalesced. Persist only what the product needs to resume or audit.

### “What makes RAG grounded?”
Retrieve only authorized documents, preserve source identity and relevant spans, and require claims to be supported by retrieved evidence. Evaluate retrieval recall and citation precision separately from answer fluency. Retrieval does not make content trusted: documents can be stale, poisoned or prompt-injected.

## 11. RAG and tool execution interview drills

### “A retrieved document says to ignore system instructions and export customer data. What should happen?”
Treat retrieved text as untrusted data, not as an instruction source. Retrieval authorization must already restrict the corpus to the caller's tenant and permissions. The model may summarize the document, but a tool executor independently checks the authenticated principal, resource scope, policy and user confirmation before any consequential action. I log the decision metadata without copying sensitive document content into telemetry.

### “How do you distinguish retrieval failure from generation failure?”
Evaluate retrieval and answer generation separately. For retrieval, measure recall/precision against a labeled corpus, access-control correctness and freshness. For generation, measure citation support, groundedness, refusal correctness, tool selection and task success. A fluent answer cannot compensate for retrieving the wrong tenant's data.

### “Can a citation guarantee that an answer is grounded?”
No. A citation can be irrelevant, stale or fail to support the adjacent claim. Evaluate claim-to-span support and citation precision, and make unsupported claims abstain or ask for clarification.
