# Architecture & System Design

This section teaches you how to design an Android app that can grow without becoming difficult to change. It covers app layers, module boundaries, local data, server communication, offline use, and recovery from failures.

## Read these chapters
- [Data flow and app boundaries](01-data-flow-and-boundaries.md)
- [Offline use and data sync](02-offline-first-and-sync.md)
- [Mobile system design examples](03-system-design-cases.md)
- [Android design patterns](04-android-design-patterns.md)
- [Consistency, caching, and resilient data flows](05-consistency-caching-and-resilient-data-flows.md)
- [Integrated offline-capable task system](06-integrated-offline-task-system.md) — end-to-end design for local-first reads, durable outbox, idempotency, conflict resolution, account isolation and rollout.

## A simple interview plan
1. Ask what users need to do and what limits the system has.
2. Agree on what matters most: speed, reliability, offline use, privacy, or cost.
3. Draw the main app parts and show how data moves between them.
4. Explain what is saved locally and what comes from the server.
5. Walk through failures such as no network, duplicate requests, and app restart.
6. Compare options and explain why you chose one.
7. Explain how you would test, release, monitor, and roll back the change.

Do not just name patterns or libraries. Explain what problem each part solves.
## Recommended learning sequence

1. **Data flow and boundaries:** ownership, dependency direction, source of truth and state transitions.
2. **Offline-first and sync:** durable outbox, idempotency, ordering, conflicts and account isolation.
3. **System design cases:** requirements, API contracts, capacity estimates, large uploads and migrations.
4. **Android design patterns:** choose patterns only when they preserve a meaningful contract and ownership boundary.
5. **Consistency and caching:** snapshots versus deltas, freshness, stale responses and cache isolation.

## How to practise at senior/staff level

For each case, draw the read path and write path separately. Mark every durable commit, process boundary, network boundary and cancellation point. Then walk through timeout-after-server-commit, process death, account switch, concurrent edit, schema upgrade and stale response.

A complete design states the authoritative owner and consistency model; stable IDs, versions, cursors and idempotency scope; transaction boundaries and durable recovery state; cache freshness, invalidation and account isolation; concurrency limits, ordering and retry budget; security, observability, rollout and rollback; and measurable trade-offs with the conditions that would change the design.

**Validation note:** this folder is a collection of Markdown interview guides and illustrative snippets, not a unified runnable Android project. This pass is a static technical/documentation review; the examples have not been compiled or integration-tested as a complete application.
