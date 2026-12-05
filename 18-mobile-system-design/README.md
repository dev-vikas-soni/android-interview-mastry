# Mobile System Design Case Studies

Practice mobile architecture, not backend-only whiteboards. Start with user journeys and quality attributes; define client boundaries, APIs, local data ownership, consistency, failure recovery, observability, and rollout.

## 45-minute structure

1. Clarify platforms, scale, geography, latency, offline expectations, privacy, and constraints.
2. Prioritize user journeys and measurable quality attributes.
3. Sketch modules, local persistence, network boundary, backend services, and event flow.
4. Deep dive into one hard path, state machine, consistency, concurrency, and recovery.
5. Define metrics, alerts, rollout, and kill switches.
6. Explain rejected alternatives and migration cost.

## Case 01 — Ride-hailing client (Uber-style)

### Clarify
Rider vs driver app; foreground trip tracking vs background tracking; location freshness and battery budget; poor connectivity; permission revocation; process death; server authority.

### Client design
- feature:trip owns trip UI/state machine; domain:trip owns invariants; data:trip coordinates remote and local sources.
- A location module owns permission-aware collection and platform adaptation.
- One trip-session owner controls collection based on server trip state. UI collectors do not independently start GPS.
- Persist last acknowledged trip snapshot and durable command/outbox records. Local prediction is not authoritative.
- Use foreground execution only when platform policy and visible ongoing work justify it.

### Protocol and consistency
- Location event includes session ID, monotonic sequence, timestamp, coordinates, accuracy, and provider metadata.
- Commands such as accept/cancel carry idempotency keys; server deduplicates.
- Push updates state; reconnect fetches authoritative versioned snapshot.
- Coalesce location updates under pressure; explicitly balance freshness and battery.

### Failure modes
Permission revoked: stop collection and surface degraded state. Socket lost: bounded reconnect with jitter then resync. Duplicate/out-of-order events: sequence/version checks. Process death: restore snapshot then reconcile before consequential actions. Do not order solely by device wall clock.

### Metrics
Location age at server, reconciliation latency, reconnect success, battery per active trip, permission-denial rate, active-trip ANR/crash rate, idempotency conflicts.

### Probes
Why not collect GPS in a composable? How avoid duplicate collectors? What if another device changes trip state? What is recovery after process death?

## Case 02 — Food delivery / restaurant discovery (Zomato-style)

### Clarify
Feed, search, menu, cart, checkout, order tracking; personalization and experiments; menu freshness; price/availability correctness; low-end performance; payment authority.

### Client design
- Feed is paginated and cacheable; cache key includes query, location/market, filters, and experiment cohort.
- Menu/cart have explicit freshness policies. A cart is user intent, not a promise that price or inventory is unchanged.
- Checkout revalidates price, availability, taxes, fees, and promotions server-side.
- Image pipeline uses bounded caches, display-sized decoding, request deduplication, and cancellation tied to visible demand.
- Compose list items use stable IDs and immutable UI models.

### Protocol and recovery
- Cursor pagination with opaque cursor and stable sort contract.
- Menu version/ETag detects stale cart state.
- Checkout uses idempotency key; ambiguous payment timeout triggers status lookup, not blind resubmission.
- Refresh racing pagination cancels or versions old generation so stale pages cannot append.
- Offline browse may use cached content with freshness disclosure; never imply checkout succeeded without server confirmation.

### Metrics
Feed first-content render, image cache hit, scroll jank, search latency, stale-menu rate, checkout conversion, duplicate order prevention, crash-free sessions.

### Probes
How prevent old pages corrupting a refreshed feed? How do experiments affect cache keys? How debug low-end jank?

## Case 03 — E-commerce app (Walmart-style)

### Clarify
Catalog/search, product detail, cart, inventory, fulfillment, checkout, order history; store-specific inventory; guest/account cart merge; offline behavior; payment security.

### Client design
- Separate catalog, identity, cart, checkout, fulfillment, and order boundaries.
- Catalog is read-optimized/cacheable; price, stock, fulfillment promise, and checkout eligibility require server validation.
- Cart merge is a domain operation with explicit conflict rules, not blind concatenation.
- Local DB stores durable cart intent and cached catalog. Define which mutations are optimistic, queued, or blocked offline.
- Analytics is versioned and privacy-reviewed; never include payment secrets.

### State and reliability
Model checkout as editing → validating → payment pending → confirmed / action required / failed. Idempotency protects repeated submit. On ambiguous timeout, query operation status before retry. Cached availability does not reserve inventory. Use staged rollout and kill switches for risky changes.

### Metrics
Search success, product availability, cart conflict, checkout conversion, payment ambiguity recovery, order confirmation latency, startup, crash-free users, accessibility defects.

### Probes
How merge guest and account carts? What is safe offline? How prevent duplicate order if timeout follows server commit?

## Staff-level evaluation signals

Strong candidates make assumptions explicit; separate local responsiveness from server authority; define invariants and recovery; connect mobile architecture to backend contracts and metrics; consider privacy, battery, memory, accessibility, and low-end devices; and explain migration, rollout, and cross-team ownership.

Weak answers list technologies without guarantees, consistency, failure recovery, or a reason each boundary belongs in its layer.


## Deeper contract exercises

See [API contracts, data models, sequences, and capacity assumptions](contracts-and-sequences.md) for concrete ride-hailing, food-delivery, and e-commerce examples. The numbers are explicitly illustrative interview assumptions, not company traffic disclosures.
