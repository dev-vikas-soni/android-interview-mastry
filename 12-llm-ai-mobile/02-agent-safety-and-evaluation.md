# AI Agent Safety & Evaluation

## 1. Bound the agent

Set explicit limits for tool calls, loop iterations, elapsed time, token usage, and monetary cost. Define terminal states and a safe fallback when a model or tool is unavailable.

## 2. Separate proposal from execution

The model proposes a plan or tool invocation. Deterministic application/backend code validates arguments, authenticates the user, authorizes the action, enforces business invariants, and executes the operation. The model is never the authority for access control.

## 3. Prompt injection and retrieved content

Retrieved documents, web pages, user uploads, and tool output may contain hostile instructions. Treat them as data, not trusted policy. Keep system/developer policy outside retrieved content and enforce authorization before retrieval and before tool execution.

## 4. Evaluation

Build a representative test set from real product tasks and failure modes. Evaluate:
- Task success and correctness.
- Grounding and citation accuracy.
- Tool selection and argument validity.
- Unauthorized action rate.
- Refusal/abstention quality.
- Latency, cost, and cancellation.
- Robustness to malformed, adversarial, and stale inputs.

Run offline evaluations before rollout and monitor production outcomes with privacy-aware sampling.

## 5. Mobile-specific concerns

Design for flaky connectivity, app backgrounding, process death, battery, streaming interruption, partial output, and account switching. Persist only the minimum run state needed for a recoverable user experience.

## Interview scenario

**An agent attempts to call a refund tool with a model-generated account ID.** Verify the account and permission from authenticated server-side context, not the model argument. Validate amount and policy, require confirmation if needed, enforce idempotency, log an audit event, and return only a safe result to the model.
