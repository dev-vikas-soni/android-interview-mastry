# Android Networking & HTTP — From Socket to Product Contract

**Validation:** D0/D1. Code is illustrative and not compiled. Pin OkHttp, Retrofit, Kotlin and AndroidX versions before using snippets.

## 1. Think in layers

~~~text
UI intent -> repository -> request policy -> HTTP client
 -> DNS -> TCP -> TLS -> HTTP
 -> proxy/CDN/service -> response parse -> persistence -> UI
~~~

A timeout does not prove the server did nothing. It may have committed a write while the response was lost. Retry safety belongs to the endpoint contract, not the client library.

Separate transport failure, HTTP status, domain failure, local persistence failure and cancellation. They have different recovery semantics.

## 2. HTTP semantics and retry policy

| Situation | Typical policy |
|---|---|
| GET timeout/reset | Bounded retry with jitter may be safe |
| POST timed out after send | Outcome unknown; retry only with server idempotency or reconciliation |
| 401 | Single-flight credential refresh, then one bounded retry if still valid |
| 403 | Usually authorization denial; refreshing blindly does not fix it |
| 409 | Resolve according to API conflict contract |
| 429 | Respect Retry-After and rate budget |
| 5xx | Bounded retry only for retryable operations |
| Validation 4xx | Surface actionable error; do not retry unchanged input |

Use an attempt cap, total deadline, exponential backoff with jitter, and per-host/global concurrency limit. Avoid retries at multiple layers: repository + interceptor + worker can multiply attempts into a retry storm.

## 3. OkHttp client ownership

Reuse a long-lived OkHttpClient per intentional connection-pool/configuration boundary. A client owns connection pooling, dispatcher and cache configuration. Creating one per request discards pooling and multiplies resources.

~~~kotlin
val client = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .callTimeout(30, TimeUnit.SECONDS)
    .build()
~~~

Timeouts are illustrative, not universal recommendations. Connect, read, write and whole-call deadlines differ. Streaming transfers need a duration policy. Never disable certificate validation or install a trust-all hostname verifier to bypass TLS errors.

## 4. Cancellation and structured concurrency

A screen read can be owned by a ViewModel scope. A durable upload must be owned by persisted work, not a transient screen scope.

~~~kotlin
suspend fun loadProfile(): Profile = api.getProfile()
~~~

A Retrofit/OkHttp suspend adapter performs its network work without requiring the caller to wrap it in Dispatchers.IO; use IO for genuinely blocking APIs. The example assumes a suspend client that correctly propagates cancellation. A manual callback bridge must cancel the underlying Call and complete at most once. Cancellation stops the caller's interest or aborts transport where possible; it does not prove a remote write rolled back.

Never swallow CancellationException in broad error handling.

## 5. Authentication and token refresh

A production refresh path needs single-flight refresh, refresh-token expiry/revocation handling, bounded replay, session generation checks, and redaction. Do not let an interceptor recursively refresh its own refresh request. An old request must not write into a newly signed-in account's state.

## 6. HTTP cache versus application cache

HTTP caching follows Cache-Control, validators (ETag/Last-Modified), freshness and conditional requests. An application cache may store parsed domain data and follow a different product policy.

- no-cache generally means revalidate before reuse, not “never store”.
- no-store is not a short TTL.
- Room cache does not automatically obey HTTP freshness.
- 304 is a validation response, not a full representation.

Define one freshness policy across HTTP and database layers. Avoid independent caches that disagree about stale data.

## 7. Connectivity is not reachability

A network callback describes available transports/capabilities, not proof that a specific host is reachable. Captive portals, VPN, DNS, firewall, TLS and service outages can still fail. Use connectivity to improve UX/scheduling; use request outcomes to determine success.

## 8. Large uploads and downloads

Stream rather than loading entire files into memory. Persist operation ID and source URI. Persist URI permission if supported and needed for deferred work. Use resumable transfer only when server protocol supports it. Verify checksums where useful. Write downloads to a temporary file, validate, then atomically publish/rename. Handle storage-full, revoked URI, account switch and app upgrade.

## 9. Observability

Capture correlation/operation IDs, endpoint template (not raw sensitive URL), attempt number, queue duration, DNS/connect/TLS/TTFB/transfer timing where available, response class, payload size bucket and cancellation reason. Redact tokens, PII and bodies by default. Measure p50/p95/p99 by endpoint, app version, network and device cohort.

## 10. Case study: duplicate payment

A payment request times out after send and the user taps Pay again.

1. Create a stable payment-attempt ID before the first request.
2. Persist the pending attempt and order/amount/currency binding.
3. Send the same idempotency key on retry.
4. Server atomically binds key to one outcome and rejects mismatched payload reuse.
5. On timeout, query/reconcile status before showing definitive failure.
6. Keep UI in processing/unknown until outcome is known.
7. Test server commit + lost response + client death + retry.

The client alone cannot guarantee exactly-once payment. Server idempotency and reconciliation define the outcome.

## 11. Testing strategy

- Unit-test retry classification/deadline with injected clock.
- Use MockWebServer or equivalent for malformed JSON, empty body, 304, 401 refresh, 429, slow response, disconnect and cancellation.
- Test commit-then-drop-response with server-side fake state.
- Test account switch while request is in flight.
- Test large transfer memory and partial-file cleanup.
- Keep real-device TLS/network smoke tests; emulator does not cover every carrier/VPN/proxy.

## Backend idempotency contract test matrix

A mobile client cannot prove server-side idempotency. Require a server-owned integration/contract suite that exercises the real persistence boundary:

| Server test | Required invariant |
|---|---|
| Same key + same canonical payload, sequential replay | One domain mutation; every replay returns the same stable outcome |
| Same key + different payload | Reject key reuse; do not mutate the original operation |
| Same key + concurrent requests | Unique-key/transaction boundary serializes requests; exactly one mutation wins |
| Commit followed by dropped response, then retry | Retry returns the committed result without repeating the side effect |
| Process/server crash around commit | Durable idempotency record and domain mutation commit atomically or recover consistently |
| Same key under another account/tenant | Keys are scoped to authenticated principal/tenant; no cross-account result disclosure |
| Key expiry versus retry horizon | Retention exceeds the maximum client retry/reconciliation window |
| Stale base revision | Conflict response includes authoritative revision/snapshot; no lost update |

Store a canonical request fingerprint with the key and the terminal response/result. Do not implement idempotency as a cache lookup followed by a separate unprotected write; that has a concurrency race. These are backend release gates, not tests that a mobile-only repository can claim to have passed.

## Senior interview answer

“I treat networking as a distributed-system boundary, not a Retrofit call. I define operation identity, deadlines, retryability, auth/session ownership, cache freshness, cancellation and observability. I reuse clients for pooling, never retry non-idempotent writes blindly, and distinguish transport success from durable local persistence. Ambiguous writes require server idempotency or reconciliation.”

## Staff-level follow-ups

- How would you enforce one retry budget across UI, repository, interceptor and durable worker layers?
- How would you standardize idempotency-key scope, expiry and payload binding across dozens of backend teams?
- How do you prevent an in-flight request from an old session from mutating a new account's state?

A strong Staff answer discusses API governance, shared client policy, observability ownership, rollout compatibility and the server contract—not only interceptor code.

## Official references

- [Android connectivity](https://developer.android.com/develop/connectivity)
- [OkHttp](https://square.github.io/okhttp/)
- [HTTP caching — RFC 9111](https://www.rfc-editor.org/rfc/rfc9111)
- [HTTP semantics — RFC 9110](https://www.rfc-editor.org/rfc/rfc9110)
- [Network Security Configuration](https://developer.android.com/privacy-and-security/security-config)
