# Real-time messaging machine-coding lab

A runnable, pure Kotlin core for the state-management portion of a production chat client. It deliberately excludes Android UI, WebSocket implementation, and backend persistence so the reducer can be reasoned about and tested deterministically.

## Run

```bash
gradle test --no-daemon
```

## Implemented contracts

- Optimistic send with a stable client-generated ID.
- ACK and WebSocket echo can arrive in either order without duplicating a message.
- Duplicate server events are idempotently ignored.
- Messages are ordered by server sequence, with local time as a fallback for unsent items.
- Read cursors are monotonic; stale receipts cannot move them backwards.
- Typing state, connection state, and send failure are explicit reducer events.
- Events for another conversation cannot mutate this conversation's state.

## 60-minute interview exercise

**Prompt:** Build a chat screen for one conversation. Users can send text, receive messages live, see typing/read state, scroll older history, and recover after a network interruption.

| Time | Expected work |
|---|---|
| 0–5 min | Clarify delivery semantics, offline support, ordering, multi-device, and scope |
| 5–15 min | Define UI state, message model, repository/socket boundaries |
| 15–30 min | Implement optimistic send, ACK/echo merge, duplicate suppression |
| 30–40 min | Add reconnect + history catch-up and pagination |
| 40–50 min | Add typing/read receipts, failure and retry UX |
| 50–60 min | Tests, complexity, observability, trade-offs |

## Required follow-up design

1. Persist outgoing messages and outbox mutations in Room in one transaction.
2. Use a stable client message ID as the idempotency key; server must atomically deduplicate it.
3. On reconnect, fetch messages after the last durable server sequence before declaring the stream caught up.
4. Use a single ordered stream per conversation or explicitly define how multiple partitions merge.
5. Keep typing indicators ephemeral and TTL-bound; do not persist them as chat history.
6. Apply read receipts monotonically and batch them to avoid a network request per row.
7. Bound in-memory history and use Paging for older messages.
8. Treat WebSocket as a transport, not the source of truth; persist authoritative server events.

## Production caveats

The reducer is not a complete chat implementation. A production app still needs durable Room storage, a transactional outbox, reconnect/backoff policy, token refresh, foreground/background constraints, push notification handoff, attachment upload, moderation, encryption policy, telemetry, and multi-device conflict semantics. Do not claim exactly-once delivery: describe at-least-once transport plus server-side idempotency and deduplication.


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
