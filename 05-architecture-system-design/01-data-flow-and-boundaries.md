# Android Architecture: Data Flow & Boundaries

![Mobile application architecture](../assets/diagrams/mobile-app-architecture.svg)

## 1. Architecture starts with change boundaries

A useful architecture reduces the cost and risk of change. Layer names alone do not create good architecture. Define ownership of business rules, state, persistence, networking, and platform concerns.

~~~mermaid
flowchart TD
    UI[UI: Compose or Views] --> VM[Screen state holder]
    VM --> UC[Use case / domain policy]
    UC --> REPO[Repository contract]
    REPO --> LOCAL[Local data source]
    REPO --> REMOTE[Remote data source]
    LOCAL --> DB[(Database)]
    REMOTE --> API[Backend API]
    DB --> REPO
    API --> REPO
    REPO --> UC
    UC --> VM
    VM --> UI
~~~

The exact number of layers should follow complexity and team boundaries. Avoid pass-through abstractions with no ownership or substitution value.

## 2. Dependency direction

High-level policy should not depend on low-level transport or storage implementation details. A repository implementation can depend on database and network clients while consumers depend on a stable repository contract.

Dependency inversion is useful when it protects a meaningful boundary, supports multiple implementations, or makes policy testable. It is not a mandate to create an interface for every class.

## 3. Single source of truth

For observable domain data, choose an authoritative source. In offline-first Android apps, a local database often becomes the source of truth for UI reads; network responses update the database, which then emits a consistent stream to consumers.

~~~mermaid
sequenceDiagram
    participant UI
    participant Repo
    participant DB
    participant API
    UI->>Repo: observeItems()
    Repo->>DB: observe query
    DB-->>UI: current local state
    Repo->>API: refresh()
    API-->>Repo: response
    Repo->>DB: transactionally upsert
    DB-->>UI: updated state
~~~

Do not return network data directly to one screen while other screens observe the database unless the inconsistency is intentional and documented.

## 4. Repository responsibilities

A repository can expose application data, centralize source-of-truth policy, coordinate local and remote sources, resolve freshness/conflict policy, and translate data-source models into domain-facing models where appropriate.

A data source should focus on one source such as a database, file system, or network API. Keep transport DTOs from leaking into broad UI contracts.

## 5. Error modeling

Distinguish expected domain outcomes, transient infrastructure failures, permanent configuration/programming failures, and cancellation. Avoid a single Result type that erases actionable semantics across every layer. Model errors at the boundary where the caller can make a meaningful decision.

## 6. Architecture decision record

For significant decisions, record context, constraints, options, decision, consequences, migration, and revisit triggers. This creates a durable explanation for future teams and prevents decisions from becoming folklore.

## References
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations)
- [Data layer](https://developer.android.com/topic/architecture/data-layer)
