# Mobile System Design — Offline-First Commerce

## Requirements
Clarify browse/search offline expectations, cart ownership across devices, inventory reservation, price freshness, promotions, checkout authorization, and whether checkout is allowed offline. A local cart can be edited offline; a payment/order cannot be truthfully confirmed without server authority.

## Read model
Cache product/catalog data with explicit freshness and market/locale/entitlement dimensions. The UI reads from local storage and refreshes in background. Do not treat a cached price or inventory count as a reservation.

## Cart write model
Use stable cart/item IDs and versioned mutations. Persist local intent and an outbox record transactionally. Merge policy must be explicit: quantity increments may be modeled as operations; absolute quantity updates can conflict. Account identity and market must be part of cache and operation scope.

## Checkout protocol
At checkout, backend revalidates price, tax, promotion, stock, address, and payment eligibility. Use an idempotency key for order creation/payment orchestration. Model payment authorization, capture, order creation, and fulfillment as distinct states. A timeout after commit requires reconciliation, not a fresh checkout ID.

## Failure behavior
- Stale catalog: label/refresh; do not imply inventory reservation.
- Concurrent cart edit: version conflict and merge policy.
- Payment timeout: query operation status using stable ID.
- Account switch: isolate or pause old-account cart/outbox.
- App process death: recover pending cart mutations and checkout status.
- Backend partial failure: expose pending/reconciliation state, not false success.

## Metrics
Track catalog freshness, cart mutation conflict rate, checkout conversion, idempotent replay rate, payment/order reconciliation backlog, duplicate order prevention, and time from local edit to server sync.

## Interview answer
"I would make browsing cache-first, but keep inventory and final price authoritative on the server. Cart edits can be durable local intent with versioned sync. Checkout uses stable idempotency and explicit payment/order state so ambiguous timeouts are reconciled rather than duplicated."

## Exercise
Draw cart merge behavior for two devices and define the API contract for a checkout timeout after payment authorization but before the client receives an order response.

**Validation:** system-design case; no commerce service was implemented.