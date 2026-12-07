# 7. Tools, Agents and Model Context Protocol (MCP)

## Tool calls are proposals

A model can propose a tool and arguments; application code parses, validates, authorizes, and decides whether to execute. A tool should have one narrow responsibility, typed/bounded arguments, side-effect classification, explicit authorization, timeout/output limits, idempotency, and auditability.

## Bounded tool loop

```mermaid
sequenceDiagram
 participant U as User
 participant O as Orchestrator
 participant M as Model
 participant A as Authorization
 participant T as Tool
 U->>O: Request
 O->>M: Context and permitted tools
 M-->>O: Tool proposal
 O->>A: Validate identity, scope, arguments
 A-->>O: Allow / deny / approval
 O->>T: Execute bounded operation
 T-->>O: Typed result
 O->>M: Result as untrusted data
 M-->>O: Response
 O-->>U: Validated answer
```

Set maximum tool calls, wall-clock time, token budget, recursion depth, and output size. Detect loops and repeated equivalent calls. Persist long-running operation state.

## Workflow versus agent

Use deterministic workflows when steps/transitions are known. Use an agent when selecting among bounded actions based on observations adds value. Increase autonomy gradually: single call → model-proposed plan with deterministic execution → bounded tool selection → checkpoints/approval → broader autonomy only if evidence justifies it.

## State and memory

Separate request-local state, conversation history, durable preferences, workflow state, and retrieved knowledge. Each needs its own correctness, access, retention, and deletion policy. Store important workflow state in typed versioned records, not raw transcript alone.

## Side effects

For refunds, payments, account changes, messages, deletion, or grants: display exact action parameters; obtain required explicit approval; bind approval to operation/version; re-check authorization at execution; use idempotency and reconciliation; audit the result. Model text saying “approved” is not approval evidence.

## MCP

MCP standardizes how applications expose context and capabilities to model clients, including tools, resources, and prompts. Exact protocol/transport/auth details evolve; use the current official specification for normative requirements. MCP does not replace identity, authorization, validation, isolation, rate limits, or audit. Treat tool descriptions and outputs as untrusted.

## Failure case

A refund times out after the payment system may have completed it. A lost response is an unknown outcome, not proof of failure. Query status using a durable operation ID/idempotency key and reconcile before retrying.
