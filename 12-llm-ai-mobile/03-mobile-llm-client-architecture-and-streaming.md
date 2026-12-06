# Mobile LLM Client Architecture and Streaming

An AI feature is not just an HTTP request that returns text. A production mobile client must handle long-running work, partial output, cancellation, app lifecycle changes, tool approvals, privacy, cost, and unreliable networks.

## 1. Keep provider credentials on the server

Do not ship a long-lived model-provider API key inside an APK. Obfuscation does not make a secret safe. A common architecture is:

Compose UI -> ViewModel -> AI repository -> your backend -> model provider

The backend authenticates the user, checks entitlement and data permissions, selects the model, applies policy, calls retrieval and approved tools, enforces time/token/cost budgets, and returns an application-level response format. The app should not depend on provider-specific JSON.

## 2. Define typed stream events

A stream has more states than "text received". Define application events such as:
- TextDelta(text)
- Status(message)
- ToolStarted(callId, name)
- ToolFinished(callId)
- Usage(inputTokens, outputTokens)
- Completed(responseId)
- Failed(code, retryable)

The protocol should define request and response IDs, event ordering, terminal events, replay support, malformed-event behavior, payload limits, and cancellation acknowledgement. Do not leak raw provider events into UI state.

## 3. Choose transport based on the interaction

| Transport | Strength | Cost or limitation |
|---|---|---|
| Server-Sent Events | Simple one-way HTTP stream | Client messages need separate requests |
| WebSocket | Bidirectional events | More reconnect and connection state |
| Chunked HTTP | Simple request/response stream | Intermediary buffering needs testing |
| Polling | Easy to resume and operate | Extra latency and request overhead |

For one prompt followed by streamed text, SSE or streamed HTTP is often enough. WebSocket may be justified for voice, collaborative sessions, or frequent bidirectional events. Verify proxy behavior, radio changes, background restrictions, authentication refresh, and reconnect semantics before choosing.

## 4. Model the UI as a state machine

A boolean isLoading cannot represent a streamed conversation. Consider Idle, Submitting, Streaming, AwaitingToolApproval, Reconnecting, Completed, Failed, and Cancelled.

Keep transition logic in a reducer or ViewModel. Every request needs an ID. A late text delta from an old request must never append to the current request. Store conversation messages separately from transient request state. A partial response can be persisted as incomplete and marked complete only after a terminal success event.

## 5. Cancellation must reach the backend

When the user taps Stop:
1. Cancel the client coroutine.
2. Close the active stream or socket operation.
3. Send a cancellation request if the protocol supports it.
4. Stop downstream tool work where possible.
5. Mark the message cancelled, not completed.
6. Ignore late events for that request ID.

Coroutine cancellation does not guarantee remote generation stops. The server must propagate cancellation to the provider and tools. Some providers may not stop immediately or may bill for already generated tokens.

Tie stream collection to a request job. Avoid detached jobs for each token. If the product allows one active generation, cancel the previous request before starting another.

## 6. Avoid recomposing on every token

A provider may emit many tiny deltas. Updating a large conversation list for every token can cause unnecessary work.

Buffer deltas briefly, publish snapshots at a bounded cadence, keep stable lazy-list keys, avoid rebuilding the transcript, and parse expensive Markdown away from the main thread. Render incomplete Markdown safely because a partial code fence or table may not yet be valid. Measure the trade-off: batching should reduce UI churn without delaying the first visible token.

## 7. Define reconnect honestly

A mobile connection can disappear while the backend continues generating. Decide whether the client can reconnect to the same response, request events after a sequence number, fetch final response by ID, cancel the server operation, or start a new request.

If the server cannot replay events, do not claim that reconnect resumes the same stream. Fetch response state or mark it interrupted. Blindly resubmitting the prompt can create duplicate generations and duplicate tool side effects.

## 8. Treat tool calls as untrusted proposals

The model can propose a tool call. Application code decides whether it is allowed.

For every tool, define a typed schema, validate arguments, check authorization on the server, enforce time and output limits, require confirmation for consequential actions, use idempotency for side effects, and correlate the result with the request. Never authorize a tool because the model says the user is allowed. Never trust a client-supplied account ID without binding it to the authenticated session.

## 9. Protect user data

Do not log raw prompts, retrieved documents, access tokens, or full model responses by default. Define retention and deletion rules. Redact identifiers from diagnostics. Explain when content leaves the device and what is sent. Retrieval permission checks must happen on the server close to the data source; a prompt instruction is not access control.

## 10. Test streaming deterministically

Use a fake event source that can emit small chunks, delay the first token, finish normally, fail after partial output, emit malformed or out-of-order events, deliver late events after cancellation, simulate reconnect, and request tool approval.

Test that old request events never mutate a new request; cancellation stops collection and requests remote cancellation; partial output is not marked complete after transport failure; long output does not freeze the UI; and sensitive values never appear in logs. Backend contract tests must cover provider cancellation, replay, tool authorization, and usage accounting.

## 11. Interview scenario

**Interviewer:** Your AI chat works on Wi-Fi but gets stuck when users switch networks. Some users see duplicated answers, and Stop does not stop generation. How do you investigate?

**Strong answer:**

"I would separate the client stream, backend generation, and provider operation. I would correlate each request with stable IDs and inspect where the event sequence stops. I would verify whether the transport supports replay; if it does not, the client should fetch response state rather than resubmit the prompt. I would make the reducer ignore events from stale request IDs and deduplicate events if the protocol has sequence IDs. For Stop, I would trace cancellation from the ViewModel through the backend to the provider and tools. I would also check network changes, proxy buffering, token refresh, and server timeouts. Finally, I would add deterministic tests for disconnect after partial output, reconnect, duplicate delivery, and cancellation."

## 12. Design review checklist

Are provider credentials kept off-device? Is the event contract typed and versioned? Are request IDs and terminal states explicit? Can late events corrupt the conversation? Does cancellation reach the backend? Is reconnect behavior deterministic? Are tool permissions enforced outside the model? Are latency, token usage, and failures observable without leaking content? Does the UI remain responsive for long responses?

## Senior-level mobile client answers

### “Should the app call a model provider directly?”
Usually not for a production product with privileged credentials or sensitive policy. A backend should own secrets, authorization, quotas, model routing, audit and safety checks. The client can stream through an authenticated backend with bounded payloads and explicit cancellation.

### “What if the app backgrounds during streaming?”
Define whether generation continues server-side, is cancelled, or can be resumed. Persist a run ID and minimal state if recovery is required. The UI must show interrupted/partial state rather than presenting a truncated response as complete. Process death means in-memory coroutine state is gone.

### “How do you secure tool calls?”
The client should not be trusted to authorize consequential actions. Validate tool schemas and user/resource permissions on the server, enforce budgets and idempotency, and require confirmation for sensitive actions. Tool output is untrusted input when passed back to the model.
