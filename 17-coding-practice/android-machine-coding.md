# Android Machine-Coding Exercises

These exercises target 60–90 minute Senior Android rounds. They are deliberately product-shaped: the interviewer can change constraints while you implement. The [offline-first Compose feed lab](../labs/02-compose-state/RUNNABLE-APP.md) is the runnable reference for the feed exercise.

## 01. Search with debounce, cancellation, and cache

**Prompt:** Build a search screen for products or restaurants. Show recent results immediately, debounce new input, cancel stale work, cache by normalized query and market, and support retry.

**Required behavior**
- Empty query shows recent/popular state.
- Input is normalized consistently; debounce is configurable.
- Latest query wins even if an old dependency ignores cancellation.
- Loading, empty, content, and error-with-stale-data states are distinct.
- Cache key includes market and filters, not only query text.
- UI state survives configuration changes without duplicate requests.

**Tests**
- No request before debounce expires.
- Rapid query changes invoke only the final request.
- Complete request B before request A; A must not overwrite B.
- Cache hit renders before remote completion.
- Network failure preserves stale results.
- Account/market switch does not leak another scope's cached data.

**Follow-ups:** Should search be a StateFlow pipeline or explicit event handler? How do you avoid caching sensitive queries? What is the memory/eviction policy?

## 02. Offline-first paginated feed

**Prompt:** Build a feed with Room as source of truth, remote pagination, refresh, stable item identity, offline fallback, and explicit append state.

**Reference:** [Runnable Compose feed application](../labs/02-compose-state/RUNNABLE-APP.md).

**Additional constraints to implement during interview**
- Replace offset pagination with an opaque cursor.
- Refresh while an append is in flight.
- Deduplicate overlapping pages by stable ID.
- Restore scroll position after process recreation.
- Handle deleted items and server-side reordering.

**Tests:** stale append after refresh, duplicate bottom-reached signal, cursor loop, empty page with next cursor, offline initial launch, database migration.

## 03. Cart with optimistic updates and idempotent checkout

**Prompt:** Build a cart screen supporting quantity edits, remove, price refresh, guest/account merge, and checkout.

**Required behavior**
- Local edits render immediately and are persisted.
- Each mutation has stable client mutation ID and server revision.
- Conflicts are visible; never silently overwrite a newer server revision.
- Checkout revalidates price, inventory, fees, and promotion.
- A timeout after submit queries operation status before retry.
- Repeated checkout uses the same idempotency key for the same logical attempt.

**Tests:** rapid quantity changes, duplicate tap, app process death with pending mutations, guest merge conflict, inventory changed before checkout, server committed but response lost.

**Follow-ups:** What belongs in an outbox? Can the client promise exactly-once payment? How do you model payment pending/unknown?

## 04. Messaging conversation screen

**Prompt:** Build a conversation screen with paginated history, optimistic send, websocket events, reconnect, and read receipts.

**Required behavior**
- Stable message IDs and client-generated IDs.
- Optimistic messages reconcile with server acknowledgement.
- Duplicate websocket events are idempotently ignored.
- Out-of-order events are merged by server sequence/version.
- Reconnect fetches a gap using a cursor before declaring the timeline current.
- Lifecycle stops unnecessary foreground socket work; background delivery uses platform-appropriate mechanisms.

**Tests:** send timeout after server commit, duplicate ack, duplicate event, gap on reconnect, older page arriving after new message, rotation during send, process death with pending send.

## Interview execution rubric (25 points)

| Dimension | Points | Strong signal |
|---|---:|---|
| Functional behavior | 0–6 | Handles happy path and changed constraints |
| State and architecture | 0–5 | Clear ownership, immutable UI state, explicit state machine |
| Concurrency and lifecycle | 0–4 | Cancellation, dedupe, no stale publication or leaked work |
| Persistence and consistency | 0–4 | Source of truth, transaction boundary, idempotency |
| Tests and accessibility | 0–3 | Deterministic tests, semantics, edge states |
| Communication and trade-offs | 0–3 | Clarifies scope, explains alternatives and limitations |

A clean UI with fake data alone is not a complete Senior-level solution. The candidate must explain what happens on process death, duplicate requests, stale responses, network ambiguity, and partial failure.
