# AI Agent Safety & Evaluation

## 1. Bound the agent

An agent is a stateful loop that observes context, selects an action, receives tool output, and continues toward a goal. Bound tool calls, iterations, elapsed time, token usage, monetary cost, parallelism, and maximum payload size. Define terminal states and safe fallback when a model or tool is unavailable.

Use a deterministic orchestrator for state transitions and policy. Avoid an unbounded autonomous loop that relies on the model to decide when to stop. Every run should have an ID, owner, deadline, cancellation path, and audit record.

## 2. Proposal versus execution

The model proposes a plan or tool invocation. Backend/application code validates arguments, authenticates the user, authorizes the action, enforces business invariants, and executes. The model is never the authority for access control.

For consequential actions, separate planning from execution and require explicit confirmation with a human-readable summary of what will happen. Revalidate permissions and resource state at execution time because they may change after confirmation.

## 3. Prompt injection and data boundaries

Retrieved documents, web pages, user uploads, tool output, and model-generated summaries may contain hostile instructions. Treat them as untrusted data. Keep policy outside retrieved context, enforce tenant/resource authorization before retrieval, and restrict tools to an allowlist with narrow schemas.

Do not place secrets in prompts. Minimize context, redact sensitive fields, and prevent cross-user memory/retrieval contamination. Validate model output before rendering as HTML/Markdown or passing to another system.

## 4. Failure and recovery model

Handle tool timeout, partial success, duplicate execution, malformed arguments, model refusal, rate limits, provider outage, cancellation, and process death. Side-effecting tools require idempotency keys and durable operation state. A retry after ambiguous timeout must not repeat a payment/refund/account change.

Persist the minimal run state needed to recover or explain an interrupted workflow. Define whether the agent resumes, restarts, or asks the user. Do not imply exactly-once execution without a deduplication contract at the system boundary.

## 5. Evaluation design

Build a representative evaluation set from product tasks and real failure modes. Include normal, ambiguous, adversarial, stale-data, and unauthorized scenarios. Evaluate:
- Task completion and factual correctness.
- Grounding/citation precision and recall.
- Tool choice and argument validity.
- Unauthorized action rate and policy compliance.
- Refusal/abstention quality.
- Latency, cost, cancellation, and recovery.
- Robustness across model/prompt/tool versions.

Use deterministic assertions for authorization and business invariants; model-graded quality can supplement but must not be the only safety gate. Track regressions by category rather than one aggregate score.

## 6. Rollout strategy

Version prompts, tool schemas, retrieval indexes, and model configurations. Run offline evaluations, shadow/canary traffic where safe, gradual rollout, and rollback. Monitor distribution shifts and user correction rates. Avoid silently changing model behavior for all users without a compatibility and support plan.

## 7. Mobile-specific concerns

Design for flaky connectivity, app backgrounding, process death, streaming interruption, battery, account switching, and local data retention. Avoid long-running foreground work unless genuinely user-visible and platform-policy compliant. Keep UI state resumable and communicate partial/uncertain outcomes clearly.

## 8. Interview scenario

**An agent requests a refund using a model-generated account ID.** Resolve account identity from authenticated server context, verify resource ownership and policy, validate amount/state, require confirmation where appropriate, execute with idempotency, and audit. Add an adversarial test where prompt injection attempts to override the account.

## 9. Interview questions

- **How prevent prompt injection?** Treat retrieved/tool content as untrusted and enforce deterministic authorization/tool restrictions.
- **How prevent duplicate side effects?** Durable operation ID, idempotency, and reconciliation.
- **What do you evaluate?** Task quality, grounding, tool correctness, safety, cost, latency, and recovery.
- **Why version prompts/tools?** Reproducibility, regression attribution, and rollback.
- **What is human-in-the-loop for?** Confirm consequential actions with understandable details; it does not replace server authorization.

## 10. Practice lab

Implement a bounded agent with two read-only tools and one simulated side-effect tool. Add per-run budgets, deadline, cancellation, audit events, authorization checks, confirmation, and idempotency. Create an evaluation suite with prompt injection, invalid schema, timeout, duplicate retry, and cross-tenant access attempts.

## References
- [OWASP Top 10 for LLM Applications](https://owasp.org/www-project-top-10-for-large-language-model-applications/)
- [OpenAI API documentation](https://platform.openai.com/docs/)

## 11. Senior-level interview answers

### “Why isn't a system prompt enough to prevent prompt injection?”

Because instructions in retrieved documents, web pages, tool output and user uploads are untrusted content that can influence model behavior. A prompt is probabilistic guidance, not an authorization boundary. I enforce access control before retrieval, restrict tools with deterministic allowlists and schemas, validate every argument server-side, and keep secrets out of model context. I test direct and indirect injection attempts against the actual retrieval/tool path.

### “How do you make a side-effecting agent safe to retry?”

Persist a run and operation ID before execution, validate the requested action against authenticated server context, and pass a stable idempotency key to the side-effect boundary. If a timeout occurs, query operation status or reconcile before retrying. A human confirmation does not remove the need for idempotency or authorization because state can change between approval and execution.

### “What should be deterministic and what can be model-evaluated?”

Authorization, tenant isolation, schema validation, budgets, state transitions and idempotency must be deterministic assertions. Model-based graders can help assess helpfulness, tone, relevance and nuanced answer quality, but they are noisy and should be calibrated against human-reviewed examples. I report category-level failure rates and confidence intervals, not only a single aggregate score.

### “How do you evaluate a new model or prompt safely?”

Freeze a representative dataset with normal, ambiguous, adversarial, stale-context and unauthorized cases. Compare task completion, groundedness, tool selection/arguments, unsafe-action rate, refusal quality, latency and cost. Run offline regression first, then shadow/canary where side effects are disabled or safely simulated. Version prompts, tools, model configuration and retrieval index so a regression can be attributed and rolled back.

### “What is the mobile-specific failure mode?”

A stream may stop because the app backgrounds, network changes, process dies or the user switches accounts. I model the run as a durable state machine with explicit partial/complete/failed/cancelled states, operation identity and resume policy. The UI must distinguish a partial answer from a completed action. A client disconnect does not prove the backend operation was cancelled.

## 12. Safety precision checklist

- Human confirmation is an additional control, not a replacement for authorization.
- Retrieved content and tool output remain untrusted even when they come from internal systems.
- A client-generated idempotency key is useful only if the receiving service persists and enforces it.
- Separate model-quality evaluation from deterministic security invariants.
- Do not resume a side-effecting run under a different authenticated account.
