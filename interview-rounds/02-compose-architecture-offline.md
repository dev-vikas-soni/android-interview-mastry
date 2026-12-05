# Round 2 — Compose, architecture, and offline-first

**Format:** 55 minutes. Ask for a component diagram and one critical sequence diagram.

## 1. Compose state and performance (15 min)

**Prompt:** A feed scrolls poorly after adding animated badges and live updates. The team proposes adding remember everywhere.

Probe:
- Identify state owners and read scopes.
- Explain stability/skipping and why recomposition count is not a performance metric.
- Describe profiling with Macrobenchmark, frame timing, and allocation data.
- Discuss stable item keys, derivedStateOf, and effect keys.
- Propose a measurement-first experiment.

Constraint change: the feed must support 50,000 items with frequent updates. Discuss paging, immutable snapshots, update frequency, and rendering budget.

## 2. Offline-first architecture (20 min)

**Prompt:** Design a notes feature that works offline on multiple devices and synchronizes edits.

Probe:
- Local source of truth, outbox, idempotency, retry, and conflict policy.
- Transactional boundaries and crash windows.
- Authentication/account switching and stale mutations.
- Observability: pending queue age, retry rate, conflict rate, and sync success.
- Migration and rollback.

Constraint change: product requires collaborative simultaneous editing. Explain why a simple last-write-wins strategy may be insufficient and what domain model changes.

## 3. Architecture boundaries (10 min)

The codebase has UI, domain, data, and networking modules, but every module depends on a shared Common module.

Probe:
- Identify dependency inversion violations.
- Decide which boundary to fix first and why.
- Explain the cost of abstractions and module count.
- Define architectural fitness functions.

## 4. Communication (10 min)

Explain the proposed architecture to a product manager who cares about offline reliability but does not care about repository patterns. State the user outcome, delivery phases, risks, and metrics.
