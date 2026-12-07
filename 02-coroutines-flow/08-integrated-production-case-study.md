# Integrated Coroutine and Flow Production Case Study

This chapter connects coroutine ownership, Flow contracts, Android lifecycle, cancellation, buffering, and tests in one realistic feature. It is intended as a design and implementation exercise, not a claim that every snippet is a drop-in app.

## 1. Product requirement

Build a home feed with three independently refreshing sections:

- Account summary is mandatory for the page shell.
- Recommendations and promotional content are optional and may fail independently.
- A pull-to-refresh starts a new refresh generation.
- Leaving the screen stops UI observation. It should not silently convert a durable user-requested operation into an application-global task.
- Returning to the screen should render the latest known state quickly and refresh according to an explicit freshness policy.
- Duplicate taps must not create unbounded concurrent requests.
- Cancellation must not be reported as a network error.

Before choosing APIs, define the invariants: mandatory versus optional data, latest-refresh-wins, whether cached content can be shown, how long a refresh may run, and whether any operation must survive process death.

## 2. Choose owners before operators

A reasonable ownership graph:

~~~text
Fragment / Compose lifecycle
  └── UI collectors (repeatOnLifecycle / collectAsStateWithLifecycle)
        └── ViewModel
              ├── StateFlow<HomeUiState>
              └── refresh job in viewModelScope
                    └── structured refresh scope
                          ├── mandatory account request
                          ├── optional recommendations request
                          └── optional promotions request
                                └── main-safe repositories
~~~

The ViewModel owns screen state and screen-scoped refresh work. UI collection is separately lifecycle-aware. If refresh must survive process death, persist an operation record and use WorkManager or another platform-appropriate durable mechanism; viewModelScope is not durable storage.

## 3. Model partial state explicitly

~~~kotlin
data class SectionState<T>(
    val value: T? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

data class HomeUiState(
    val account: SectionState<Account> = SectionState(isLoading = true),
    val recommendations: SectionState<List<Recommendation>> = SectionState(isLoading = true),
    val promotions: SectionState<List<Promotion>> = SectionState(isLoading = true),
    val isRefreshing: Boolean = false,
)
~~~

This model can preserve cached values while a refresh is running. Avoid replacing useful content with a full-screen spinner unless that is the product requirement. Keep errors typed in the domain layer and map to user-safe messages at the presentation boundary.

## 4. Make optional failures cancellation-safe

~~~kotlin
suspend fun <T> loadOptional(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: IOException) {
        Result.failure(failure)
    }
~~~

This deliberately maps only expected IO failures. A broad catch can hide programmer defects. If the repository exposes typed domain failures, map those explicitly instead of depending on IOException everywhere.

Use supervision only where independent panels are genuinely allowed to fail independently. Supervision changes sibling cancellation; it does not consume exceptions or decide how UI state should represent them.

## 5. Bound concurrency and define deadlines

Three independent requests may run concurrently, but concurrency should be bounded when the number of sections is dynamic. A semaphore or limitedParallelism policy can cap local work; it is not a backend rate limiter. Give the overall refresh a product-appropriate deadline and define what happens when only optional sections time out.

Do not wrap non-idempotent writes in automatic retries. For reads, use bounded retries only for classified transient failures, with backoff and jitter. A client timeout after a server commit is ambiguous for writes; use idempotency keys or reconciliation.

## 6. Latest refresh wins

A new refresh should cancel the previous refresh job or supersede it through a request-generation policy. Cancellation is cooperative, so a legacy blocking client may continue consuming resources. In that case, also prevent stale completion from overwriting newer state by checking a monotonically increasing refresh ID before publishing.

The invariant is more important than the operator: only the currently authoritative refresh generation may publish the screen's current state.

## 7. Lifecycle and sharing policy

Expose immutable StateFlow state. Collect it with repeatOnLifecycle in a Fragment or collectAsStateWithLifecycle in Compose. If upstream observation should stop when there are no UI subscribers, stateIn with WhileSubscribed may be appropriate; if the ViewModel intentionally continues a refresh independent of collection, that refresh is a separate viewModelScope job.

Do not use replay-zero SharedFlow for a result that must be reconstructed after backgrounding. Persist important outcomes in state. Use SharedFlow only for transient signals whose loss/replay behavior is acceptable and explicitly designed.

## 8. Verification plan

| Contract | Unit test | Integration/production check |
|---|---|---|
| Mandatory account failure blocks page-ready state | Fake account repository fails | API error mapping and telemetry |
| Optional panel failure does not erase other panels | Fail recommendations while promotions succeed | Partial outage dashboard |
| Cancellation is not shown as network error | Cancel refresh and assert no error state | Real HTTP cancellation hook |
| Latest refresh wins | Complete refresh B before A | Request IDs in logs |
| UI stop cancels collection | Lifecycle test around repeatOnLifecycle | Verify collector/subscription count |
| Shared upstream stops as designed | Test WhileSubscribed timeout with virtual time | Observe request/subscription churn |
| No unbounded buffering | Slow collector with bounded producer test | Queue/drop/latency metrics |
| Write retry is safe | Simulate timeout after commit | Server idempotency/reconciliation |

Use runTest and a shared TestCoroutineScheduler for timing. Use backgroundScope for deliberately infinite collectors. Do not use Thread.sleep, assert arbitrary thread names, or collect StateFlow with an unbounded toList.

## 9. Interview answer: “How would you design this?”

“I would first separate the page's product invariants: account is mandatory, recommendations and promotions are independently optional, refresh is latest-wins, and important results must be reconstructable after lifecycle changes. The ViewModel owns immutable screen state and screen-scoped refresh jobs; the UI owns only lifecycle-aware collection. I use structured concurrency for the refresh, a deliberate supervision boundary for independent optional sections, and cancellation-aware error mapping. I bound concurrency and retry budgets, preserve cached content where appropriate, and never assume cancellation rolls back a server-side effect. Tests use virtual time and controlled completion order to prove races, while adapter/integration tests verify that the real HTTP client releases work. Production telemetry tracks request IDs, refresh generation, cancellation, retry, latency, and partial failures.”

## 10. Exercises

1. Implement the state model and a fake repository for all three sections.
2. Make account mandatory and the other sections optional; prove partial failure behavior.
3. Start refresh A, start refresh B, complete B first and A last; assert A cannot overwrite B.
4. Cancel while a repository call is suspended; assert CancellationException propagates and cleanup runs.
5. Add a blocking fake that ignores cancellation and demonstrate why generation checks are still needed.
6. Test lifecycle stop/start and a WhileSubscribed upstream timeout with virtual time.
7. Add bounded retry for a read and prove cancellation interrupts backoff.
8. Write a short production dashboard specification for partial failures, retries, duplicate requests, and dropped stream values.

## 11. Acceptance criteria

A strong solution:
- has an explicit owner for every Job and callback registration;
- never swallows cancellation;
- distinguishes mandatory from optional failures;
- cannot publish stale refresh results;
- documents cache freshness and retry/idempotency semantics;
- uses bounded concurrency and a deliberate buffering policy;
- survives UI collector stop/restart without relying on ephemeral events for durable state;
- has deterministic race/cancellation tests plus real-adapter verification;
- can explain every guarantee and its limits in an interview.

**Validation status:** This is an architecture/case-study chapter with illustrative Kotlin excerpts. The repository folder is Markdown-only; no unified Gradle sample module was available for compilation. Review is static, not compiler-validated.
