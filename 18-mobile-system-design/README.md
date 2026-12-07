# Mobile System Design Practice

These case studies train you to design a mobile product end to end. Explain the user journey, app architecture, APIs, local data, backend ownership, offline behavior, security, operations and rollout—not only a diagram of services.

## A 45-minute interview plan

1. Clarify users, journeys and success criteria.
2. Ask about scale, latency, consistency, offline use, privacy and device constraints.
3. Draw app, edge, service, data and event boundaries.
4. Define API contracts and data ownership.
5. Walk through a normal path and important failure paths.
6. Estimate traffic, storage, bandwidth and bottlenecks.
7. Define metrics, SLOs, rollout, rollback and operational ownership.
8. Compare alternatives and explain trade-offs.

## Case studies

- [Image loading library](04-image-loading-library.md) — request pipeline, memory/disk cache, decoding, cancellation and lifecycle.
- [OTT video streaming](05-ott-video-streaming.md) — HLS/DASH, adaptive bitrate, Media3, DRM, downloads and playback quality.
- [Capacity, failure and rollout](06-capacity-failure-and-rollout.md) — request-rate estimates, latency budgets, retry safety, degraded modes, SLOs and staged release.
- [API contracts and sequences](contracts-and-sequences.md) — sample data models, API examples, request sequences and illustrative capacity estimates.

## Product scenarios

The existing case material also covers ride-hailing, food delivery and e-commerce. For each one, explain stale data, duplicate writes, account isolation, process death, network recovery, and which decisions must be made by the server.

## Senior/Staff expectations

A strong answer states assumptions, calculates a rough workload, handles p95/p99 latency, identifies retry storms and partial success, and defines what users see during an outage. It also explains migration and compatibility for old app versions.

Do not present practice numbers as real traffic. Do not claim an operation succeeded before the authoritative system confirms it. Include observability and a rollback plan.
## Additional end-to-end product designs
1. [Chat and realtime messaging](01-chat-and-realtime-messaging.md) — durable sends, deduplication, reconnect cursors, ordering, and delivery semantics.
2. [Offline-first commerce](02-offline-first-commerce.md) — catalog freshness, cart merge, authoritative checkout, and payment reconciliation.
3. [Location-aware delivery](03-location-aware-delivery.md) — location permissions, sampling, battery, sequence-based upload, and privacy.
