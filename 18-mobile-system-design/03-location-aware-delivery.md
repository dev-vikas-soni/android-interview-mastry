# Mobile System Design — Location-Aware Delivery Tracking

## Clarify product requirements
Driver or customer app? Live tracking or periodic updates? Required location precision, update frequency, background operation, battery budget, retention, privacy consent, geofencing, and behavior under poor connectivity? Avoid designing continuous GPS polling without a product requirement.

## Location capture
Use platform location APIs with the least accuracy and frequency that satisfy the use case. Respect permission downgrade, approximate location, background restrictions, battery, and user-visible disclosure. Attach accuracy, capture timestamp, provider/source, and monotonic sequence. Wall-clock timestamps can jump; use sequence/session identity for ordering.

## Upload protocol
Batch/coalesce updates under network pressure. Use a trip/session ID and monotonically increasing sequence so server deduplicates and detects gaps. Bound queue size and retention. Decide whether latest-location semantics permit dropping intermediate samples; audit/safety use cases may require stronger delivery guarantees.

## Server and fan-out
Authenticate driver/device and authorize active trip membership. Validate coordinates and timestamp plausibility. Persist latest state separately from history if query patterns differ. Publish updates to authorized subscribers; do not broadcast precise location to arbitrary clients. Apply retention and access audit.

## Map client
Render latest known position with freshness indicator and accuracy radius. Interpolate visual movement only as presentation; never invent authoritative coordinates. On reconnect, fetch a snapshot and resume from a cursor. Handle stale updates, trip completion, permission loss, and app process death.

## Battery and reliability
Use adaptive sampling based on motion/state and required service level. Monitor location permission availability, upload lag, battery cost, stale-position duration, sequence gaps, and reconnect behavior. Do not assume a foreground service is always permitted; follow current Android execution and user-visible notification rules.

## Interview answer
"I'd first establish the product's precision and freshness needs. Capture with the least expensive permitted location policy, attach accuracy and sequence metadata, batch uploads, and let the server authorize and deduplicate by trip/session sequence. The client displays freshness and uncertainty, and I would measure battery cost alongside location lag."

## Exercise
Design behavior for a driver who loses connectivity for 20 minutes, revokes location permission, then reconnects after the trip has ended.

**Validation:** system-design case; no location service or Android permission flow was implemented.