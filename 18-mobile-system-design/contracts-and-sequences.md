# Mobile System Design — API Contracts, Data Models, and Sequences

These contracts are interview artifacts, not claims about any named company's private APIs. They make assumptions explicit so an interviewer can challenge them.

## 1. Ride-hailing / live trip

### Core client/server contract

| Operation | Request | Response / guarantee |
|---|---|---|
| Fetch trip | GET /v1/trips/{tripId} | Authoritative trip snapshot, stateVersion, serverTime |
| Accept offer | POST /v1/trips/{tripId}/accept | Idempotency-Key header; accepted state or conflict |
| Cancel trip | POST /v1/trips/{tripId}/cancel | Idempotency-Key; server returns authoritative terminal/current state |
| Upload location | POST /v1/drivers/{driverId}/location-batches | Session ID, monotonic sequence, capturedAt, coordinates, accuracy; ack highest accepted sequence |
| Reconnect | GET /v1/trips/{tripId}?afterVersion={version} | Snapshot plus optional event cursor |

Location payload example:

~~~json
{
  "tripSessionId": "session-opaque",
  "sequence": 1842,
  "capturedAtEpochMillis": 1770000000000,
  "latitude": 12.9716,
  "longitude": 77.5946,
  "accuracyMeters": 8.5,
  "speedMetersPerSecond": 5.2
}
~~~

The server deduplicates by (tripSessionId, sequence). Device wall-clock time is diagnostic metadata, not the sole ordering authority. The client batches/coalesces samples under network pressure and must not silently claim a stale location is current.

### State model

~~~text
OFFERED -> ACCEPTED -> ARRIVING -> IN_PROGRESS -> COMPLETED
    |          |            |             |
    +----------+------------+-------------+-> CANCELLED
~~~

The server owns consequential trip transitions. The client can render optimistic affordances, but must reconcile with the returned stateVersion. A stale command receives a conflict response and current state.

### Accept + reconnect sequence

~~~mermaid
sequenceDiagram
    participant App
    participant API
    participant Trip as Trip Service
    participant Push as Push Channel
    App->>API: POST accept + Idempotency-Key
    API->>Trip: Conditional transition from OFFERED
    Trip-->>API: ACCEPTED, stateVersion=12
    API-->>App: Accepted snapshot
    Push-->>App: Later stateVersion=13
    App->>API: Reconnect GET trip afterVersion=12
    API-->>App: Current snapshot version=13
    App->>App: Apply only newer authoritative version
~~~

### Illustrative capacity reasoning

Assumption for an exercise: 80,000 active driver sessions, each uploading one location every 4 seconds. Average ingest is 20,000 events/second before batching, retries, and burst factors. If 30% reconnect within a 60-second regional outage, reconnect attempts average 400/second over that minute, but real traffic is burstier. Design capacity with regional peaks, retry jitter, backpressure, and queue retention—not only the average.

## 2. Food delivery / discovery and checkout

### Contract sketch

| Operation | Request | Contract |
|---|---|---|
| Discover | GET /v2/discovery?lat=&lng=&filters=&cursor= | Cursor bound to location/filters/sort; returns nextCursor and contentVersion |
| Menu | GET /v2/restaurants/{id}/menu | Menu version, item availability, price, modifier schema |
| Validate cart | POST /v2/carts/{id}/validate | Recomputes price, fees, promotions, availability |
| Place order | POST /v2/orders | Idempotency-Key; returns order ID and processing state |
| Order status | GET /v2/orders/{id} | Authoritative order/payment/fulfilment state |

A cache key must include every dimension that changes results: normalized query, delivery location/market, filters, sort, experiment cohort, and relevant account context. A cursor must be opaque and tied to the same query contract; clients should discard it when those dimensions change.

### Client data model

~~~kotlin
data class FeedKey(
    val normalizedQuery: String,
    val marketId: String,
    val filterHash: String,
    val sort: String,
    val experimentCohort: String,
)

data class MenuSnapshot(
    val restaurantId: String,
    val version: String,
    val items: List<MenuItem>,
    val fetchedAtEpochMillis: Long,
)

data class CartLine(
    val menuItemId: String,
    val quantity: Int,
    val selectedModifierIds: List<String>,
    val observedMenuVersion: String,
)
~~~

The cart stores user intent and the menu version the user saw. It is not a price guarantee. Checkout must revalidate. If validation changes price or availability, show the difference and require confirmation where product policy requires it.

### Checkout sequence

~~~mermaid
sequenceDiagram
    participant App
    participant Cart as Cart Service
    participant Order as Order Service
    participant Pay as Payment Service
    App->>Cart: Validate cart + observed menu versions
    Cart-->>App: Repriced cart / unavailable items
    App->>Order: Create order + Idempotency-Key
    Order->>Pay: Authorize payment
    Pay-->>Order: Authorized / declined / unknown
    Order-->>App: Processing or confirmed state
    Note over App,Order: On timeout, query operation/order status before resubmitting
~~~

If the order request times out after the server commits, blindly retrying without the same idempotency key risks duplicate orders. If payment outcome is unknown, query payment/order status; do not infer failure from a client timeout.

### Illustrative capacity reasoning

Assumption: 1.5 million daily active users, 8 discovery sessions per user/day, 5 page requests/session. That is 60 million page requests/day, roughly 694 requests/second averaged over 24 hours. A 6x peak factor yields about 4,200 requests/second. This rough estimate excludes retries, image/CDN traffic, restaurant menu fan-out, and geographic skew. Explain cache hit assumptions and peak windows.

## 3. E-commerce / cart, inventory, and fulfilment

### Contract sketch

| Operation | Request | Contract |
|---|---|---|
| Product search | GET /v3/search?q=&filters=&cursor= | Stable cursor, catalog version, facets |
| Product detail | GET /v3/products/{id}?storeId= | Store/market-specific price and availability |
| Add cart line | PUT /v2/carts/{cartId}/lines/{lineId} | Idempotent line identity and client mutation ID |
| Merge cart | POST /v2/carts/merge | Explicit guest/account conflict policy |
| Checkout quote | POST /v2/checkout/quote | Price, tax, fulfilment promise, quote expiry |
| Submit order | POST /v2/orders | Idempotency-Key; server revalidates inventory/quote |
| Order status | GET /v2/orders/{id} | Authoritative payment and fulfilment state |

### Consistency decisions

- Product descriptions and images can be cached with version/freshness policy.
- Price and inventory are observations, not reservations, unless the backend explicitly creates a reservation.
- Cart mutations can be optimistic locally, but conflicts must be reconciled using line IDs, server revision, and a documented merge policy.
- Guest/account merge is a domain operation. Quantity addition, keep-newest, and user-choice are different policies; choose intentionally.
- Checkout quote has an expiry and must be revalidated at order submission.
- Payment secrets never enter analytics, logs, or local plaintext storage.

### Cart merge sequence

~~~mermaid
sequenceDiagram
    participant App
    participant Local as Local Cart DB
    participant API as Cart API
    App->>Local: Read guest cart + mutation IDs
    App->>API: POST merge with guest revision
    API-->>App: Merged cart + server revision + conflicts
    App->>Local: Transactionally replace snapshot and clear acknowledged mutations
    App->>App: Present unresolved conflicts to user
~~~

## 4. Mobile-specific design review checklist

- Lifecycle: who owns long-running work across rotation, process death, and background restrictions?
- Offline: what is cached, for how long, and what is unsafe to perform offline?
- Consistency: which service is authoritative, and how are stale/out-of-order events rejected?
- Idempotency: what happens if the request committed but the response was lost?
- Privacy: are location, account identifiers, and search terms minimized and protected?
- Performance: what are first-content, scroll frame-time, image decode, and low-end device budgets?
- Battery: can sampling, polling, and retries adapt to state and connectivity?
- Observability: can client request IDs be correlated with backend traces without logging secrets?
- Rollout: is there a kill switch, cohort rollout, and rollback path?

## Interview answer discipline

State the assumptions, then define API semantics, client persistence, state transitions, consistency, failure recovery, and measurable SLOs. If the interviewer changes one constraint—offline duration, active users, server authority, or freshness—show which contract and component changes. Do not respond by merely adding another library.
