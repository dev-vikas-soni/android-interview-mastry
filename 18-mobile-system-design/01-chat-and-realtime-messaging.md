# Mobile System Design — Chat and Realtime Messaging

## Requirements to clarify
One-to-one or group chat? Delivery/read receipts? Ordering guarantees? Offline compose/send? Attachments? Multi-device sync? End-to-end encryption? Retention/search? Push notifications? These choices change storage, fan-out, and security design.

## Client architecture
UI → conversation ViewModel → message repository → local database + sync/transport layer. Render from local storage. A message has a client-generated stable ID, conversation ID, sender ID, local sequence/time metadata, server sequence/version, delivery state, and payload metadata. Device time is not authoritative global ordering.

## Send and acknowledgement protocol
1. Commit message locally as pending.
2. Enqueue a durable send operation in the same transaction.
3. Send stable message ID/idempotency key.
4. Server authenticates sender, authorizes conversation membership, deduplicates, assigns canonical ordering metadata, persists, and fans out.
5. Client reconciles acknowledgement by stable ID.
6. On timeout, retry/reconcile the same ID rather than creating a second message.

## Realtime transport
WebSocket or another persistent channel can reduce delivery latency but mobile networks and OS lifecycle make it unreliable. Use push as a wake-up/notification hint, not as the sole durable event log. On reconnect, request missed events from a cursor and reconcile with local state. Define cursor retention and full-resync behavior.

## Ordering and consistency
Guarantee ordering within a conversation if the product requires it; do not promise global ordering across all conversations. Handle duplicate, delayed, and out-of-order events. Use server sequence/cursor or version, and make message upsert idempotent. Edits/deletes should be explicit events or versioned mutations.

## Offline and lifecycle
Persist outgoing messages before acknowledging local send. Background scheduling is best effort; do not promise immediate delivery while the app is force-stopped or network constrained. Distinguish queued, sent-to-server, delivered-to-recipient, and read states. These are different facts.

## Security and operations
Authorize every conversation operation server-side. Define encryption model and key lifecycle explicitly; transport TLS is not end-to-end encryption. Monitor connection success, reconnect rate, cursor lag, send acknowledgement latency, duplicate suppression, push-to-sync conversion, and delivery failures.

## Interview answer
"I'd use a local durable store as the UI source, an outbox for outgoing messages, stable IDs for deduplication, server ordering/cursors for reconciliation, and a realtime channel as an optimization over durable sync. I'd state delivery guarantees precisely and account for mobile lifecycle and multi-device conflicts."

## Exercise
Design reconnect after 24 hours offline, including cursor expiry, message edits/deletes, duplicate delivery, and account switching.

**Validation:** system-design case; no backend or realtime client was implemented.