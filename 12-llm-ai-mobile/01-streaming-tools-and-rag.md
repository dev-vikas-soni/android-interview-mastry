# LLM Streaming, Tool Calling & RAG on Mobile

## 1. Mobile streaming architecture

~~~mermaid
sequenceDiagram
    participant UI
    participant VM as ViewModel
    participant Repo
    participant API as Backend / Model API
    UI->>VM: Submit prompt
    VM->>Repo: start request
    Repo->>API: Authenticated streaming request
    loop Chunks
        API-->>Repo: Token/event chunk
        Repo-->>VM: Parsed domain event
        VM-->>UI: Incremental UI state
    end
    API-->>Repo: Completion / usage metadata
    Repo-->>VM: Final result
    VM-->>UI: Completed state
~~~

Treat streaming as a protocol, not string concatenation. Handle partial UTF-8 boundaries, framing, cancellation, connection loss, duplicate events, server completion markers, and usage metadata. Keep transport parsing below the UI layer.

## 2. UX and resilience

Define states for connecting, streaming, completed, cancelled, retryable failure, and terminal failure. Preserve partial output only when product policy allows it. Cancellation should stop client work promptly; understand whether backend generation also stops and how billing is handled.

Apply timeouts, bounded buffers, retry only when safe, and avoid automatically resubmitting a non-idempotent action after an ambiguous timeout.

## 3. Tool calling is an authorization boundary

A model can propose a tool call; it must not authorize itself. Validate schema, user identity, permissions, arguments, rate limits, and business invariants in deterministic code. Require explicit user confirmation for consequential actions. Use idempotency keys for side effects and record an auditable decision trail.

~~~mermaid
flowchart TD
    A[Model proposes tool call] --> B[Parse and schema validate]
    B --> C[Authenticate user]
    C --> D[Authorize requested operation]
    D --> E{Consequential action?}
    E -->|Yes| F[Request user confirmation]
    E -->|No| G[Execute bounded tool]
    F -->|Approved| G
    F -->|Rejected| H[Return safe refusal/result]
    G --> I[Validate tool result]
    I --> J[Return bounded result to model]
~~~

## 4. RAG quality

A retrieval pipeline includes ingestion, normalization, chunking, metadata, embedding/indexing, query rewriting, retrieval, reranking, context assembly, generation, and evaluation.

Evaluate retrieval separately from generation:
- Recall@k and precision@k for relevant sources.
- Citation/grounding correctness.
- Freshness and permission filtering.
- Answer correctness and abstention behavior.
- Latency and cost per task.

A fluent answer is not proof that retrieval found the right evidence. Enforce document-level access control before context reaches the model.

## 5. Agent boundaries

Bound tool count, iteration count, wall-clock time, token budget, and monetary cost. Persist enough state to resume or explain a run. Provide human approval for irreversible actions. Make tools narrow, typed, auditable, and independently authorized.

## 6. MCP mental model

MCP defines a protocol for AI applications to connect to external tools and context providers. Distinguish host, client, and server responsibilities. Treat discovered tools and returned content as untrusted. Validate schemas and permissions, and do not assume tool discovery implies authorization.

## References
- [Model Context Protocol documentation](https://modelcontextprotocol.io/introduction)
- [OpenAI API documentation](https://platform.openai.com/docs)
- [OWASP Top 10 for LLM Applications](https://owasp.org/www-project-top-10-for-large-language-model-applications/)
