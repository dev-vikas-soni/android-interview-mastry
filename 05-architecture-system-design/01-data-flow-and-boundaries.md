# Android Architecture: Data Flow & Boundaries

![Mobile application architecture](../assets/diagrams/mobile-app-architecture.svg)

## 1. Architecture starts with change boundaries

A useful architecture reduces the cost and risk of change. Layer names alone do not create good architecture. Define ownership of business rules, state, persistence, networking, and platform concerns.

```mermaid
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
```

The exact number of layers should follow complexity and team boundaries. Avoid pass-through abstractions with no ownership or substitution value. A layer is justified when it owns policy, isolates a volatile dependency, defines a reusable contract, or gives a team a meaningful boundary. A class that only forwards every method to another class without adding semantics may be accidental complexity.

## 2. Dependency direction

High-level policy should not depend on low-level transport or storage implementation details. A repository implementation can depend on database and network clients while consumers depend on a stable repository contract.

Dependency inversion is useful when it protects a meaningful boundary, supports multiple implementations, or makes policy testable. It is not a mandate to create an interface for every class. Keep interfaces at architectural seams rather than mechanically mirroring every implementation.

A useful dependency graph is acyclic. Cycles make build order, testing, ownership, and change impact harder to reason about. Enforce dependency direction with module boundaries and build checks, not only code review conventions. Avoid exposing implementation modules through public API dependencies unless consumers truly need those types.

## 3. Single source of truth

For observable domain data, choose an authoritative source. In offline-first Android apps, a local database often becomes the source of truth for UI reads; network responses update the database, which then emits a consistent stream to consumers.

```mermaid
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
```

Do not return network data directly to one screen while other screens observe the database unless the inconsistency is intentional and documented. Define freshness semantics: stale-while-revalidate, network-first, cache-first, or explicit refresh. A "single source of truth" is a consistency policy, not merely a slogan that every value must live in one database.

## 4. Repository responsibilities

A repository can expose application data, centralize source-of-truth policy, coordinate local and remote sources, resolve freshness/conflict policy, and translate data-source models into domain-facing models where appropriate.

A data source should focus on one source such as a database, file system, or network API. Keep transport DTOs from leaking into broad UI contracts. Do not turn a repository into a god object: separate repositories by cohesive aggregate/capability and avoid coupling unrelated features through one global repository.

Mapping belongs where it protects a boundary. Avoid redundant DTO -> entity -> domain -> UI transformations when they add no semantics, but do not expose server wire models to every consumer merely to save a mapper. Make ownership of caching, invalidation, and synchronization explicit.

## 5. State and error modeling

A screen state should represent renderable facts, not mirror every repository method. Prefer immutable snapshots with explicit loading/content/empty/error states where those states are mutually exclusive. For complex screens, independent sub-states may be more accurate than one giant sealed state that forces unrelated regions to reload together.

Distinguish expected domain outcomes, transient infrastructure failures, permanent configuration/programming failures, and cancellation. Avoid a single Result type that erases actionable semantics across every layer. Model errors at the boundary where the caller can make a meaningful decision. Never convert coroutine cancellation into an ordinary failure state.

## 6. Transaction boundaries and consistency

A database transaction protects invariants within the database. It does not make a network call plus local write atomic. For cross-system workflows, use durable operation records, outbox/inbox patterns, idempotency keys, and reconciliation. State the consistency model: strong consistency, eventual consistency, read-your-writes, or best effort. Interviewers expect you to explain what the user sees during partial failure.

## 7. Testing strategy by boundary

- Domain policy: fast unit tests with deterministic fakes.
- Repository: contract tests for caching, mapping, retry, and source-of-truth rules.
- Database: migration tests and transaction/invariant tests.
- Network adapter: serialization and HTTP contract tests.
- UI state holder: event-to-state transition tests, including cancellation.
- End-to-end: a small number of critical user journeys.

Prefer fakes when behavior matters and mocks when verifying a narrow interaction contract. Do not test implementation call counts if the architectural contract is about resulting state.

## 8. Architecture decision record

For significant decisions, record context, constraints, options, decision, consequences, migration, and revisit triggers. This creates a durable explanation for future teams and prevents decisions from becoming folklore. Include measurable consequences where possible: build time, crash rate, data freshness, migration cost, or team ownership.

## 9. Interview questions with answer signals

- **Why use a repository?** To own data-source policy and expose a stable application-facing contract, not simply to wrap Retrofit.
- **Where should mapping happen?** At boundaries where it prevents transport/storage concerns leaking into domain/UI; avoid meaningless mapping layers.
- **How do you choose a source of truth?** Define consistency/freshness and mutation semantics first; often local DB drives observable UI in offline-first apps.
- **Should every use case have an interface?** No; introduce abstractions where they protect policy, volatility, substitution, or ownership.
- **How do you make a multi-system operation reliable?** Durable state machine, idempotent remote operations, outbox/reconciliation, and explicit partial-failure behavior.

## 10. Senior/Staff scenario

Three teams independently implement caching and error mapping for the same customer profile API. Propose a shared data capability without creating a central bottleneck. Define ownership, stable contracts, cache freshness, authorization, schema evolution, observability, and migration. Explain how teams can adopt incrementally and how you will measure reduced duplication and incidents.

## 11. Practice lab

Design a feature with local-first reads and remote refresh. Draw dependency and data-flow graphs. Implement a repository with database/network sources, explicit freshness policy, typed failures, and tests for partial failure. Then introduce an API schema change and show how it is prevented from leaking into UI modules.

## References
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations)
- [Data layer](https://developer.android.com/topic/architecture/data-layer)

## Senior-level architecture answers

### “Is Clean Architecture the same as having many layers?”
No. The useful property is dependency direction and ownership of business rules, not the number of packages or interfaces. I introduce boundaries where they isolate volatility, enable independent testing or protect domain invariants. A layer that only forwards calls adds indirection without leverage.

### “Should every repository return Flow?”
No. Use suspend functions for one-shot operations and Flow when the consumer needs a stream of changes or progress. A cold Flow may repeat upstream work per collector; a hot stream needs an explicit owner and sharing policy. The API should express the temporal contract.

### “Where does mapping belong?”
At the boundary where one model's semantics stop being valid. Transport DTOs should not leak into domain policy; UI models may be tailored to presentation. I avoid mapping layers that merely rename identical fields without enforcing a meaningful boundary.
## 12. Make boundaries executable, not aspirational

A dependency diagram is useful only if the codebase enforces it. For a modular app, define which modules may depend on which others and test that graph in CI. A practical dependency direction might be:

~~~text
:app -> :feature:* -> :core:domain
                  -> :core:designsystem
:core:data -> :core:domain
:core:data -> :core:database / :core:network
:core:domain -X-> Android / Retrofit / Room
~~~

The exact graph depends on the project, but domain policy should not import Android framework, Retrofit DTOs or Room entities. Avoid a giant core module that becomes a dependency dumping ground; split by cohesive capability and ownership, not arbitrary class count.

A repository contract should express application semantics, not transport mechanics:

~~~kotlin
interface OrdersRepository {
    fun observeOrders(accountId: AccountId): Flow<List<Order>>
    suspend fun submit(command: SubmitOrder): SubmitOrderResult
}
~~~

The implementation decides whether reads come from Room and how submit is persisted/retried. Document whether submit means locally accepted or server-confirmed; ambiguous verbs create architectural bugs.

## 13. Define a state transition contract

For important workflows, write the allowed transitions before implementing classes. Example:

~~~text
Draft -> PendingSync -> InFlight -> Confirmed
                         |            |
                         v            v
                   RetryableFailure  (terminal)
                         |
                         +-> InFlight
PendingSync -> Conflict / Rejected
~~~

Specify which transitions are durable, user-visible, and require server acknowledgement. A sealed class makes states explicit but does not prevent invalid transitions by itself; centralize transition rules and test them. Include duplicate/out-of-order callbacks and process restart in the test matrix.

## 14. Architecture review checklist

- Can each mutable datum name one owner?
- Is the authoritative source and freshness policy explicit?
- Are writes and outbox records committed atomically where required?
- Does every async operation have a lifetime owner and cancellation policy?
- Are external effects idempotent or reconcilable?
- Are API/database models prevented from leaking across intended boundaries?
- Can dependency direction be checked automatically?
- Does each abstraction have a clear reason to exist and a test that proves its contract?
