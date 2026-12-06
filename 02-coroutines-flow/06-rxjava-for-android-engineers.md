# RxJava for Android Engineers — Plain-English Interview Guide

## In simple terms

RxJava is a library for working with values that arrive over time. You describe a chain of steps—load data, transform it, switch threads, and handle errors—and then subscribe to receive the result.

Coroutines and Flow are usually the first choice for new Kotlin Android code. RxJava still matters because many production apps and libraries use it. A Senior Android engineer should be able to read it, debug it, and migrate it safely.

## 1. The basic pieces

An RxJava stream has three main parts:

- **Source:** creates values, such as an API response or a stream of database updates.
- **Operators:** change or combine values, such as map, filter, zip, and debounce.
- **Observer:** receives values, errors, and completion.

~~~kotlin
val disposable = repository.users()
    .subscribeOn(Schedulers.io())
    .map { users -> users.filter(User::isActive) }
    .observeOn(AndroidSchedulers.mainThread())
    .subscribe(
        { users -> render(users) },
        { error -> showError(error) }
    )
~~~

This says: subscribe to the source on an IO scheduler, keep active users, deliver the result on the main thread, and then render it.

The returned Disposable is the handle used to stop the subscription.

## 2. The main RxJava types

| Type | What it represents | Typical use |
|---|---|---|
| Observable<T> | Zero or more values, then completion or error | UI/data streams where backpressure is not built into the type |
| Flowable<T> | A stream with backpressure support | High-volume streams where the consumer may be slower |
| Single<T> | Exactly one success value or an error | One API response |
| Maybe<T> | One value, no value, or an error | Optional lookup |
| Completable | Completion or error, but no value | Save/delete operation |

Choose based on the contract: can it emit zero, one, or many values?

## 3. subscribeOn vs observeOn

- **subscribeOn** controls where subscription and upstream work begin.
- **observeOn** changes the scheduler used for downstream notifications after that point.

~~~kotlin
api.loadProfile()
    .subscribeOn(Schedulers.io())
    .map(::toUiModel)
    .observeOn(AndroidSchedulers.mainThread())
    .subscribe(::render, ::showError)
~~~

Network work and the mapping before observeOn run on the IO scheduler in this example. Rendering runs on the Android main thread.

A chain can contain more than one observeOn. Each one changes the scheduler for the operators that follow it. Too many thread switches make code harder to follow and add scheduling overhead.

## 4. Disposable and lifecycle

A subscription can outlive the screen unless it is disposed.

~~~kotlin
class ProfilePresenter {
    private val disposables = CompositeDisposable()

    fun load() {
        val disposable = repository.profile()
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(::showProfile, ::showError)

        disposables.add(disposable)
    }

    fun clear() {
        disposables.clear()
    }
}
~~~

Call clear or dispose when the owner is finished. A screen-only request may belong to the screen or ViewModel. Work that must survive process death needs durable scheduling and storage, not just an Rx subscription.

Disposing stops observation and asks upstream work to cancel where supported. It cannot undo a server operation that has already happened.

## 5. Common operators

| Operator | Plain-English meaning | Common use |
|---|---|---|
| map | Change each value | DTO to domain model |
| flatMap | Start another stream for each value and merge results | Search query to request |
| concatMap | Start inner streams one at a time in order | Ordered writes |
| switchMap | Switch to the newest inner stream and dispose the previous one | Search-as-you-type |
| zip | Pair values by position | Combine related one-shot results |
| combineLatest | Use the latest value from each source after each has emitted | Combine filters and query |
| debounce | Wait for a quiet period before emitting | Search input |
| distinctUntilChanged | Ignore consecutive equal values | Avoid duplicate UI work |
| retry | Subscribe again after an error | Carefully bounded transient retry |
| timeout | Fail if no signal arrives in time | Request deadline |

**flatMap vs concatMap vs switchMap**

- flatMap allows inner streams to overlap; results may arrive in a different order.
- concatMap waits for each inner stream to finish before starting the next.
- switchMap disposes the previous inner stream when a new value arrives.

Pick based on product behavior, not personal preference.

## 6. Backpressure

Backpressure is how a stream handles a producer that can emit faster than the consumer can process.

Observable does not provide the Flowable backpressure protocol. Flowable supports strategies such as buffering, dropping, or keeping the latest value, depending on the operator and requirement.

For example, a sensor may emit hundreds of readings per second. If the screen only needs the latest reading, keeping every old value in a growing queue is wasteful. A latest-value strategy may be better.

Do not say Flow has the exact same backpressure protocol as RxJava Flowable. Kotlin Flow is usually suspending and sequential by default, with operators such as buffer, conflate, and collectLatest to control how producer and consumer work interact.

## 7. Error handling and retry

RxJava streams end with either completion or an error. An error normally terminates that subscription.

~~~kotlin
repository.load()
    .retryWhen { errors ->
        errors.zipWith(Flowable.range(1, 3)) { error, attempt ->
            if (error is IOException) attempt else throw error
        }.flatMap { attempt ->
            Flowable.timer(attempt.toLong(), TimeUnit.SECONDS)
        }
    }
    .subscribe(::showData, ::showError)
~~~

This is an illustrative bounded retry shape. Production retry should classify errors, use a maximum attempt/time budget, add jitter when many clients may retry together, and respect cancellation and user intent.

Avoid retrying every error. A 401, validation error, or malformed request is not fixed by waiting and trying again.

## 8. RxJava and Kotlin Coroutines/Flow

There is no perfect one-to-one mapping. The closest choice depends on whether the source returns one result, an optional result, or a stream.

| RxJava | Common Kotlin equivalent | Important difference |
|---|---|---|
| Single<T> | suspend fun returning T | One result and coroutine cancellation |
| Maybe<T> | suspend fun returning T? or a result type | Decide how absence differs from failure |
| Completable | suspend fun returning Unit | Exceptions are thrown; no separate completion callback |
| Observable<T> | Flow<T> | Flow is cold by default and follows coroutine context rules |
| Flowable<T> | Flow<T> plus buffer/conflate strategy | The protocols are not identical |
| Disposable | Job / cancellation of collection | Cancel the owning coroutine or collection |
| CompositeDisposable | Structured coroutine scope | A scope gives parent-child ownership |
| subscribeOn | withContext / source context design | Dispatchers are coroutine contexts, not Rx schedulers |
| observeOn | flowOn for upstream, withContext for a block | flowOn affects upstream; not downstream collection |
| Subject | SharedFlow or StateFlow, depending on semantics | StateFlow has current state; SharedFlow is configurable |

### Example: one-shot API call

RxJava:

~~~kotlin
api.user(id)
    .subscribeOn(Schedulers.io())
    .observeOn(AndroidSchedulers.mainThread())
    .subscribe(::render, ::showError)
~~~

Coroutine:

~~~kotlin
viewModelScope.launch {
    try {
        val user = withContext(Dispatchers.IO) { api.user(id) }
        render(user)
    } catch (error: IOException) {
        showError(error)
    }
}
~~~

In real architecture, expose state from the ViewModel rather than calling UI functions from the data layer. This example focuses only on the async mapping.

### Example: stream of database updates

~~~kotlin
dao.observeUsers()
    .map(::toUiModels)
    .flowOn(Dispatchers.IO)
    .collect { users -> render(users) }
~~~

Room's Flow query already handles query execution according to Room's implementation. Do not add a dispatcher switch automatically without understanding where the work runs.

## 9. Migration strategy

Do not rewrite every Rx chain just to remove RxJava.

1. Identify the stream contract: one value, optional value, or many values.
2. Identify who owns and disposes the subscription.
3. Record scheduler changes and error behavior.
4. Check ordering, concurrency, and backpressure behavior.
5. Replace one boundary at a time using suspend functions or Flow.
6. Add tests for cancellation, ordering, errors, and duplicate emissions.
7. Keep adapters at boundaries while old and new code coexist.

A migration can change behavior even when happy-path values look the same. Cancellation, hot/cold behavior, buffering, and error propagation need explicit tests.

## 10. Interview questions

### Is RxJava obsolete?

It is not the default choice for new Kotlin Android code, but it remains in existing apps and libraries. Engineers need to maintain and migrate it safely.

### What is the difference between Observable and Flowable?

Flowable supports backpressure. Observable does not use the Flowable backpressure protocol. Choose based on producer rate and what the consumer can handle.

### What is the difference between subscribeOn and observeOn?

subscribeOn controls where subscription/upstream work starts. observeOn changes the scheduler for downstream notifications after that operator.

### Why must we dispose a subscription?

To stop observing and request cancellation of work when its owner is no longer interested. Otherwise, the subscription may keep work and references alive longer than intended.

### Is switchMap the same as flatMapLatest?

They express a similar latest-inner-stream idea, but cancellation and scheduling details belong to their respective libraries. Test the behavior you depend on.

### Is Flow just RxJava with different syntax?

No. They have different execution, cancellation, context, buffering, and backpressure models. Similar operator names do not mean identical contracts.

## 11. Practical exercises

1. Convert an Observable API call into a suspend function.
2. Convert a database Observable into Flow and test cancellation.
3. Implement search with switchMap, then with flatMapLatest.
4. Create a fast producer and slow consumer; compare Flowable strategies with Flow buffer/conflate.
5. Introduce an error and verify whether retry is safe and bounded.
6. Dispose a screen subscription and prove that it no longer updates the screen.

## References

- [RxJava 3 documentation](https://github.com/ReactiveX/RxJava)
- [Kotlin Coroutines guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [Kotlin Flow documentation](https://kotlinlang.org/docs/flow.html)
- [Android coroutine best practices](https://developer.android.com/kotlin/coroutines/coroutines-best-practices)

## 12. Senior migration answers and caveats

### “Does disposing an Rx subscription equal cancelling a coroutine?”
They are analogous ownership controls, not identical contracts. Disposal prevents further downstream observation and requests upstream disposal; cancellation propagates through a coroutine Job and suspending APIs. Neither reverses a remote side effect already committed. I test resource cleanup and cancellation behavior at the adapter boundary.

### “Can I replace every Observable with Flow?”
No. Determine whether the source is hot or cold, whether multiple subscribers share one producer, whether it supports backpressure, how errors/completion work, and who owns cancellation. A cold Flow created from a callback can accidentally register a new listener for every collector; a shared hot source may need SharedFlow/StateFlow or an explicit adapter.

### “What is the dangerous part of a migration?”
The semantics that look invisible in happy-path tests: scheduler placement, ordering, buffering, disposal, replay, terminal errors and duplicate subscriptions. I migrate one boundary at a time and add tests that lock down these behaviors before changing implementation.
