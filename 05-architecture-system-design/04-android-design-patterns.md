# Android Design Patterns — Practical Interview Guide

## In simple terms

A design pattern is a common way to solve a problem that appears in many applications. It gives engineers a shared name for a solution.

A pattern is not automatically good. Use it when it makes code easier to understand, test, or change. If it adds extra classes without solving a real problem, keep the simpler design.

## 1. The three groups

| Group | What it helps with | Android examples |
|---|---|---|
| Creational | Creating objects | Builder, Factory, dependency injection |
| Structural | Connecting or wrapping objects | Adapter, Decorator, Facade |
| Behavioral | Sharing work or deciding what happens next | Strategy, Observer, State, Command |

You do not need to memorise every GoF pattern. Explain patterns you have used and the trade-offs they introduced.

## 2. Builder

**Problem:** An object has many optional settings. A long constructor with many Boolean or nullable arguments is hard to read.

~~~kotlin
val client = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .retryOnConnectionFailure(true)
    .build()
~~~

Each call names the setting, so the code is easier to read than a constructor with many positional arguments.

**When to use:** Many optional configuration values, especially when the object should be immutable after creation.

**When not to use:** A data class with two required fields does not need a builder.

## 3. Factory

**Problem:** The caller should ask for an object without knowing all the details of how it is created.

~~~kotlin
interface PaymentProcessor {
    suspend fun pay(order: Order): PaymentResult
}

class PaymentProcessorFactory(
    private val card: CardProcessor,
    private val wallet: WalletProcessor
) {
    fun create(method: PaymentMethod): PaymentProcessor =
        when (method) {
            PaymentMethod.Card -> card
            PaymentMethod.Wallet -> wallet
        }
}
~~~

The caller depends on the interface and asks the factory for the right implementation.

**Trade-off:** A factory centralizes creation, but can become a large switch statement if every feature is added to it. Keep creation logic close to the feature it belongs to.

## 4. Singleton and dependency injection

**Problem:** Some objects should be shared rather than recreated for every request, such as a database or configured HTTP client.

A singleton means one instance within a defined scope. It does not mean one instance across every process, device, or app installation.

Dependency injection makes object creation and ownership visible:

~~~kotlin
class UserRepository(
    private val api: UserApi,
    private val dao: UserDao
)
~~~

The repository does not create its own API or database. A DI container or composition root supplies them.

**Interview trade-off:** Shared instances save setup work and keep configuration consistent, but global mutable singletons make tests and lifecycle ownership harder. Prefer scoped dependencies with clear owners.

## 5. Adapter

**Problem:** Two APIs have different shapes, but one side expects the other shape.

RecyclerView.Adapter turns data into rows. An API adapter can convert a third-party SDK model into an app-owned model.

~~~kotlin
data class UserUiModel(val title: String)

fun ApiUser.toUiModel() = UserUiModel(
    title = displayName.ifBlank { email }
)
~~~

**Trade-off:** Adapters protect the rest of the app from external API changes. Too many tiny adapters can add navigation overhead, so use them at meaningful boundaries.

## 6. Decorator

**Problem:** Add behavior around an object without changing its original implementation.

OkHttp interceptors are a useful example. An interceptor can add headers, log a request, or measure duration while forwarding the call.

~~~kotlin
class AuthInterceptor(
    private val tokenProvider: TokenProvider
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer ${tokenProvider.token()}")
            .build()
        return chain.proceed(request)
    }
}
~~~

**Trade-off:** Decorators compose well, but a long chain can make behavior hard to trace. Keep each interceptor focused and order them deliberately.

## 7. Facade

**Problem:** A caller needs one simple operation, but several lower-level services are involved.

~~~kotlin
class CheckoutFacade(
    private val cart: CartRepository,
    private val pricing: PricingService,
    private val payment: PaymentService
) {
    suspend fun checkout(): CheckoutResult {
        val cartSnapshot = cart.currentCart()
        val quote = pricing.quote(cartSnapshot)
        return payment.pay(quote)
    }
}
~~~

The facade offers one entry point for a multi-step operation.

**Important:** A facade should not hide important business rules or pretend a multi-step operation is atomic. Payment and order creation still need server-side idempotency and recovery.

## 8. Strategy

**Problem:** The app can perform the same task in different ways, and the choice can change.

~~~kotlin
interface ImageCachePolicy {
    fun key(url: String, width: Int, height: Int): String
}

class UrlAndSizeCachePolicy : ImageCachePolicy {
    override fun key(url: String, width: Int, height: Int) =
        "$url-$width-$height"
}
~~~

A strategy keeps each algorithm behind the same interface. The caller can use a different strategy without changing its main logic.

**Trade-off:** Strategy is useful when alternatives are real. Do not create an interface for an algorithm that is unlikely to vary.

## 9. Observer

**Problem:** One part of the app changes, and interested parts need to hear about it.

Flow, LiveData, and callbacks can all support observer-style designs, but their lifecycle and delivery guarantees differ.

Example: a Room Flow query emits a new list when the observed table changes. The ViewModel converts it into screen state, and the UI collects that state.

**Trade-off:** Observers reduce direct coupling, but hidden event paths can make debugging difficult. Make ownership, replay, buffering, and lifecycle behavior clear.

## 10. State

**Problem:** An object behaves differently depending on its current state.

For example, an upload can be Queued, Uploading, Paused, Completed, or Failed. Representing these states explicitly is safer than several unrelated Boolean flags.

~~~kotlin
sealed interface UploadState {
    data object Queued : UploadState
    data class Uploading(val sentBytes: Long, val totalBytes: Long) : UploadState
    data object Paused : UploadState
    data object Completed : UploadState
    data class Failed(val reason: String) : UploadState
}
~~~

The compiler helps make handling exhaustive when using a sealed type.

**Trade-off:** Explicit state makes invalid combinations harder to represent, but too many tiny states can make transitions difficult to manage. Define allowed transitions and test them.

## 11. Command

**Problem:** Represent an action as data so it can be queued, retried, logged, or processed later.

An offline mutation such as AddToCart can be stored in an outbox with an ID, account ID, payload, and retry state. A worker sends it later.

**Trade-off:** Commands are useful for durable work. They need idempotency, ordering rules, expiry, and a clear response to permanent failure.

## 12. Kotlin features that can replace classic patterns

Kotlin gives us language features that can make some traditional patterns smaller:

- Lambdas can replace many one-method strategy classes when behavior is simple.
- Sealed classes/interfaces model a fixed set of states or results.
- Data classes reduce boilerplate for value objects.
- Extension functions add focused helper behavior without subclassing.
- Delegation wraps an interface without manually forwarding every method.
- Constructor injection makes dependencies explicit without a service locator.

Do not force every feature into a named pattern. The goal is clear code, not a pattern count.

## 13. Common interview questions

### What is the difference between Factory and Builder?

A Factory chooses or creates an implementation. A Builder configures an object with several options before creating it.

### Is Singleton always a good idea?

No. Shared instances can be useful for expensive resources, but global mutable state makes testing and lifecycle management harder. Define the scope and owner.

### Is Repository a design pattern?

It is an architectural pattern that hides data-source details behind a domain-facing API. It is useful when it creates a meaningful boundary, not as an automatic wrapper around every DAO.

### How do you choose a pattern?

Start with the problem. Explain the simpler design first, then show what becomes difficult as requirements grow. Use a pattern only when its benefit is greater than the extra abstraction.

### Which pattern have you used in production?

Give a real example, the problem, the chosen pattern, alternatives, the cost, how you tested it, and what you would change now.

## 14. Practical exercises

1. Build a payment processor factory and test each supported method.
2. Add an OkHttp interceptor for request IDs and timing.
3. Model an upload flow using a sealed state and test allowed transitions.
4. Compare a lambda strategy with an interface strategy.
5. Add an outbox command and explain retry, ordering, and duplicate protection.
6. Remove an unnecessary abstraction from an existing sample and explain why the simpler code is better.

## References

- [Android app architecture guide](https://developer.android.com/topic/architecture)
- [Dependency injection on Android](https://developer.android.com/training/dependency-injection)
- [Kotlin interfaces and delegation](https://kotlinlang.org/docs/interfaces.html)


## 15. Production scenario answers: choosing patterns without cargo culting

### “A screen has five repositories, each wrapping one DAO call. Is that Clean Architecture?”

Not automatically. I first ask whether the repository owns a meaningful policy: combining local and remote sources, mapping persistence models, enforcing cache freshness, reconciling writes, or hiding a storage technology. If it only renames `dao.observeItems()` as `repository.observeItems()`, it may be indirection without value. I keep the boundary where it protects a change or gives a useful test seam, and I avoid one-interface-per-class rules that make navigation harder.

### “How would you support several payment providers?”

I define a domain-level payment contract around capabilities and outcomes, then select an implementation through an injected factory/registry based on trusted configuration. Provider-specific request/response types stay behind adapters. The backend remains authoritative for payment state; the mobile strategy selects a supported flow but does not decide whether a payment is settled. I test provider-specific errors, timeout/unknown outcomes, idempotency, and fallback eligibility. I would not silently retry a charge through another provider when the first provider's outcome is unknown.

### “Would you use Observer, StateFlow, or callbacks?”

I choose based on ownership and delivery semantics. A callback is suitable for a narrow one-shot response with a clear owner. StateFlow represents current state and replays the latest value to a new collector; it is not a durable event log. A database-backed stream is appropriate when updates must survive process death or be observed by multiple independent consumers. For one-time UI effects, I define what happens when the screen is stopped or recreated instead of assuming an event is delivered exactly once.

### “How do you model a multi-step upload?”

I model the lifecycle as explicit states and define legal transitions, terminal states, retryable failures, and persisted fields. A sealed type helps make rendering exhaustive, but it does not enforce transition validity by itself. I put transition rules in a reducer/state machine and test duplicate acknowledgements, out-of-order callbacks, cancellation racing with completion, process restart, and account changes. Durable execution belongs to a persisted operation plus a scheduler, not a composable's effect.

### “When is Decorator better than inheritance?”

When behavior should be layered around an implementation without creating a subclass for every combination. For example, an HTTP client can be wrapped with request tracing, metrics, or a bounded retry policy. Each wrapper must preserve the underlying contract: cancellation, error semantics, ordering, and resource closing. I avoid stacking opaque decorators whose order changes behavior without being documented.

## 16. Pattern selection decision table

| Symptom | Candidate | Question to ask before adding it |
|---|---|---|
| Many interchangeable algorithms | Strategy | Are the variants real and independently testable? |
| Construction depends on configuration | Factory | Who owns the trusted selection policy? |
| Many optional construction parameters | Builder | Can a typed configuration object be simpler? |
| Cross-cutting behavior around an interface | Decorator | Does wrapper ordering preserve the contract? |
| Different data sources and consistency policy | Repository | Is there actual source orchestration or domain policy? |
| Durable user intent | Command/outbox | What are ordering, idempotency, expiry and failure semantics? |
| UI needs current observable state | StateFlow/observable state | Is latest-state replay correct, or is a durable event log needed? |

**Senior signal:** explain the force that makes the pattern useful, the simplest alternative, the cost it introduces, and the test that proves the boundary is doing real work.
## 17. Pattern correctness: preserve the underlying contract

A pattern is not correct merely because its class diagram matches a textbook. Wrappers, decorators, adapters and proxies must preserve cancellation, exception behavior, thread-safety, ordering and resource ownership unless the contract explicitly changes.

A retry decorator around a suspend API must rethrow CancellationException immediately, retry only classified transient failures, use bounded attempts and backoff with jitter, avoid retrying non-idempotent operations unless protected by idempotency, avoid holding locks across suspension, and expose the final failure meaningfully.

A cache decorator must define invalidation, account scope, freshness and whether stale data can be returned. A logging decorator must redact secrets and avoid consuming one-shot request/response bodies.

## 18. Dependency injection scope is lifecycle policy

Singleton is not synonymous with a safe global object. A singleton repository may accidentally retain an Activity, user-specific mutable state or a stale token. Choose scopes based on ownership: application scope for process-wide infrastructure safe across accounts; session/account scope for authenticated capabilities; ViewModel scope for screen state; and operation scope for transaction-specific dependencies.

When the active account changes, account-scoped objects and caches must be invalidated or replaced. Do not let a long-lived singleton capture a token once at construction if credentials rotate.

## 19. Pattern exercise: retry and cache composition

Given a remote repository, decide whether the desired composition is:

~~~text
UI -> repository -> cache policy -> retry policy -> HTTP client
~~~

or another order. The order changes semantics: caching a transient failure is not the same as retrying before caching a successful response. Draw request and response paths, specify which failures are cached, and test cancellation and invalidation. There is no universally correct decorator order; it follows the data contract.

## 20. Pattern review checklist

For every pattern, answer:
1. Which concrete problem does it solve?
2. What is the simplest alternative?
3. What new state, indirection or lifecycle does it introduce?
4. Which contract must it preserve?
5. How will it be tested and observed?
6. What evidence would make you remove it?
