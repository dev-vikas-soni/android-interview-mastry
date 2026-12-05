# Offline-first feed: design review notes

## Component boundaries

~~~mermaid
flowchart TD
    UI[Compose FeedScreen] --> VM[FeedViewModel]
    VM --> REPO[FeedRepository]
    REPO --> DAO[Room FeedDao]
    REPO --> API[Retrofit FeedApi]
    DAO --> DB[(Room database)]
    API --> HTTP[JSONPlaceholder HTTP API]
~~~

The UI observes a Flow backed by Room. A successful remote response is persisted, and the database emission updates the UI. This avoids maintaining two competing lists in memory.

## Refresh sequence

~~~mermaid
sequenceDiagram
    participant User
    participant VM as FeedViewModel
    participant Repo as Repository
    participant API as Remote API
    participant DB as Room
    participant UI as Compose UI

    User->>VM: Change search query
    VM->>VM: Debounce and cancel previous query generation
    VM->>Repo: Observe cached query
    Repo->>DB: Observe rows for query key
    DB-->>UI: Cached rows (if present)
    VM->>Repo: Refresh first page
    Repo->>API: GET /posts?_start=0&_limit=20
    API-->>Repo: Page response
    Repo->>DB: Transactionally replace query cache
    DB-->>UI: Updated rows
    Note over VM,UI: On failure, keep cached rows and expose stale-data message
~~~

## Data and cache contract

| Field | Meaning |
|---|---|
| queryKey | Trimmed search string; separates cached search result sets |
| postId | Stable remote item identity |
| title, body | Display data from remote API |
| _start | Zero-based offset |
| _limit | Page size (20 in the sample) |
| title_like | Demo search filter |

The table primary key is (queryKey, postId). This permits one remote post to appear in multiple query result sets without overwriting another query's cache. Refresh deletes/replaces only one query's rows inside a Room transaction. Append uses conflict replacement for stable IDs.

## Concurrency and state invariants

- Query input is debounced; a newer query cancels the previous observation generation.
- Generation checks prevent an old append/refresh completion from mutating the active screen state.
- A mutex serializes user-triggered refresh and append operations.
- Append is rejected while initial loading, refresh, or another append is active.
- Cancellation is rethrown, never converted to a network error.
- Remote failure never deletes local cache.
- Room emits cached data independently of network availability.

## Known limitations worth discussing

1. Offset pagination can skip or duplicate records when the server's underlying dataset changes between pages. Prefer opaque cursors for mutable production feeds.
2. The sample uses a public demo API with no authenticated account partition. A real multi-account cache key must include account/tenant identity and clear or isolate data on logout.
3. The demo does not model deletion tombstones, server versions, ETags, conflict resolution, or a mutation outbox.
4. Manual pagination is intentionally small. Evaluate Paging 3 + RemoteMediator for production-scale feeds.
5. A stale-data message is intentionally non-blocking; production UX should include last successful sync time and retry affordance.
6. The sample has no database migration yet because schema version is 1. Any schema change must add a migration and migration test; do not use destructive migration for user data.
7. The HTTP client has finite connect/read timeouts but no retry policy. Add retries only for classified transient failures, with jitter, a retry budget, and an overall deadline.

## Interview deep dives

- Why is Room the source of truth rather than merging API results into StateFlow?
- What consistency guarantee does the refresh transaction provide?
- How would you prevent stale pages after a refresh?
- How would you change the cache key for user, region, filters, and experiment cohort?
- How would you migrate from offset to cursor pagination without breaking scroll restoration?
- What is the crash behavior if the process dies after HTTP success but before Room commit?
- How would you test DAO transaction behavior and process recreation?
