# Round 1 — Kotlin, concurrency, and Android runtime

**Format:** 50 minutes. Ask the candidate to reason aloud. Introduce the follow-up only after the initial answer.

## 1. Kotlin API design (10 min)

**Prompt:** Design a public Kotlin API that accepts a user identifier and returns a typed result. The API is used from Kotlin and Java.

Probe:
- How do nullability, checked exceptions (or their absence), overloads, default arguments, and @JvmOverloads affect Java callers?
- Would an inline/value class be appropriate? What boxing and ABI constraints matter?
- How do you evolve the API without breaking binary consumers?

Strong signals: caller ergonomics, nullability contract, explicit error model, ABI compatibility, and migration plan.

## 2. Structured concurrency under load (15 min)

**Prompt:** A screen loads 200 independent resources. The current implementation launches all requests at once and occasionally freezes navigation when the user leaves.

Probe:
- Identify scope ownership and cancellation boundary.
- Bound concurrency and preserve ordering if the UI requires it.
- Distinguish cancellation from failure.
- Explain supervisorScope versus coroutineScope for this use case.
- Test cancellation and peak concurrency without sleeps.

Constraint change: the product now accepts partial results. Explain how the result contract and failure isolation change.

## 3. Android process recreation (15 min)

**Prompt:** A user starts a multi-step checkout, backgrounds the app, and the process is killed. On return, the app sometimes shows stale data and sometimes duplicates a payment attempt.

Probe:
- Separate durable business state from transient UI state.
- Explain what saved state can and cannot guarantee.
- Identify idempotency boundary for payment submission.
- Describe lifecycle-aware collection and background work ownership.
- Explain how you would reproduce process death and verify recovery.

Constraint change: checkout must continue when the app is not visible. Re-evaluate execution mechanism, user expectations, and platform restrictions.

## 4. Debugging exercise (10 min)

A coroutine exception appears on a background dispatcher, but the crash stack points to a UI event. Walk through how you would correlate request IDs, coroutine names, structured logs, traces, and parent-child Jobs.

**Scoring:** correctness, ownership, explicit contracts, testability, and calm reasoning under new constraints.
