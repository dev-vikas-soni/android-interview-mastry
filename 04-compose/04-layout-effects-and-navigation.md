# Compose Effects, Coroutines, and Lifecycle Integration

The running example is a **live account screen**. It observes account status, registers a connectivity listener, scrolls to an error after a user action, and triggers refresh. The key question for every operation is: who owns it, what starts it, and what event ends it?

## 1. Why composable bodies must be side-effect free

A composable describes UI. It can be re-executed, skipped, or have recomposition cancelled. Therefore this is unsafe:

```kotlin
@Composable
fun AccountScreen(viewModel: AccountViewModel) {
    viewModel.refresh() // Wrong: may run because UI is recomposed
    Text("Account")
}
```

A state change unrelated to refresh could cause the body to run again. The operation has no explicit trigger or cancellation policy.

Move the operation to an owner that matches its trigger and lifetime:
- User tapped Refresh: event callback / ViewModel method.
- Start an observation while this composable exists: `LaunchedEffect`.
- Register a listener and always unregister it: `DisposableEffect`.
- Publish a committed value to a non-Compose object: `SideEffect`.
- Keep the latest callback inside a long-lived effect: `rememberUpdatedState`.
- Work that must survive leaving this destination: ViewModel/repository/work manager or durable operation owner.

## 2. LaunchedEffect: keys are a restart policy

Suppose an account screen observes a selected account ID. If the ID changes, the old observation is no longer relevant.

```kotlin
@Composable
fun AccountRoute(
    accountId: String,
    viewModel: AccountViewModel,
) {
    LaunchedEffect(accountId) {
        viewModel.observeAccount(accountId)
    }
}
```

When `accountId` changes, Compose cancels the previous effect coroutine and starts a new one. When the call site leaves composition, the coroutine is cancelled.

The key is therefore a lifecycle contract:
- Include values whose change makes the old work obsolete.
- Do not include values that change frequently but should not restart the work.
- Do not use random values or timestamps to force restarts.

This example is correct only if observation is intentionally tied to this composable's lifetime. Often the ViewModel should observe the selected account itself, especially if the work should survive a temporary UI absence.

## 3. rememberCoroutineScope: work initiated by an event

A snackbar after a button click is a good composition-owned callback operation:

```kotlin
@Composable
fun RefreshAction(onRefresh: () -> Unit) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Button(
        onClick = {
            onRefresh()
            scope.launch {
                snackbarHostState.showSnackbar("Refresh requested")
            }
        },
    ) {
        Text("Refresh")
    }
}
```

The scope is cancelled when this call site leaves composition. Use it for UI work such as showing a snackbar or scrolling in response to a click. Do not use it for a payment, upload, or other operation that must continue after navigation.

## 4. DisposableEffect: pair registration with cleanup

A connectivity listener must be removed using the same listener instance that was registered. The source is the resource identity; the callback may change independently.

```kotlin
@Composable
fun ConnectivityObserver(
    source: ConnectivitySource,
    onStatus: (Boolean) -> Unit,
) {
    val latestOnStatus by rememberUpdatedState(onStatus)

    DisposableEffect(source) {
        val listener: (Boolean) -> Unit = { connected ->
            latestOnStatus(connected)
        }
        source.addListener(listener)
        onDispose {
            source.removeListener(listener)
        }
    }
}
```

`ConnectivitySource` is an application-defined interface. When `source` changes, the old effect disposes its listener and a new one registers. If `onStatus` changes, `rememberUpdatedState` lets the listener invoke the latest callback without unregistering/re-registering the same resource.

If an enabled flag controls whether the subscription exists, include it in the effect keys and register only when enabled.

## 5. snapshotFlow: bridge snapshot reads into Flow

Suppose a screen should show a “Back to top” affordance after the user scrolls beyond the first few items. A coroutine can observe snapshot state through `snapshotFlow`:

```kotlin
LaunchedEffect(listState) {
    snapshotFlow { listState.firstVisibleItemIndex > 2 }
        .distinctUntilChanged()
        .collect { pastThreshold ->
            // Update UI-scoped behavior or report a meaningful transition.
        }
}
```

The block tracks snapshot state read inside it. The flow emits when the calculated result changes according to equality. Here, the consumer receives a Boolean transition rather than every pixel offset. Avoid putting business decisions into scroll observers unless the behavior is truly UI-scoped.

## 6. collectAsStateWithLifecycle versus collectAsState

For Android screens, `collectAsStateWithLifecycle` is generally preferred because it starts/stops collection according to the Lifecycle. Plain `collectAsState` is appropriate in platform-agnostic Compose or when lifecycle behavior is intentionally managed elsewhere.

```kotlin
@Composable
fun AccountRoute(viewModel: AccountViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AccountScreen(state = state, onRefresh = viewModel::refresh)
}
```

Android import: `androidx.lifecycle.compose.collectAsStateWithLifecycle`. Keep Android lifecycle APIs out of `commonMain` in a multiplatform project; use platform-specific integration at the UI boundary.

## 7. One-shot events are not automatically exactly-once

A `SharedFlow` with replay zero can lose an event when no collector is active. A replaying flow can deliver an old event again after recreation. A Channel has buffering and consumer semantics of its own.

For a transient snackbar, best-effort delivery may be acceptable. For “payment succeeded,” do not rely on a one-shot event as the only record. Persist operation status and render confirmation from durable state. Define whether an effect is repeatable, at-most-once, or best-effort; make handlers idempotent when duplication is possible.

## 8. Common production bugs

| Symptom | Likely mistake | Better ownership |
|---|---|---|
| Refresh happens repeatedly | Side effect in composable body | Explicit event or keyed effect |
| Listener fires after navigation | Missing or incorrect disposal | DisposableEffect with exact listener identity |
| Listener uses stale callback | Callback captured by long-lived effect | rememberUpdatedState |
| Search is cancelled on tab switch | Work incorrectly tied to composition | ViewModel/repository |
| Old account subscription remains | Resource missing from keys | Key by resource identity |
| Snackbar appears twice | Event replay/collector policy undefined | Define delivery contract |

## 9. Interview questions

**LaunchedEffect vs rememberCoroutineScope?** “LaunchedEffect starts because composition state/keys require an effect. rememberCoroutineScope lets an event callback launch UI work in a composition-owned scope.”

**Why rememberUpdatedState?** “It keeps a long-lived effect or listener alive while allowing it to invoke the latest callback. Resource identity still belongs in the effect keys.”

**Can LaunchedEffect guarantee completion?** “No. It is cancelled when keys change or the call site leaves composition. Durable operations need a longer-lived owner and, where necessary, persistence.”

## 10. Practice

Build an account screen with a fake connectivity source and a fake repository. Navigate into and out of the screen; change the callback while the source remains the same; switch account IDs; trigger refresh; and simulate a process recreation.

**Acceptance criteria:** assert active listener count returns to zero after leaving the destination; verify callback freshness; prove account switching cancels the old observation; prove a critical operation is not owned by a composable scope.

## References

- [Side effects in Compose](https://developer.android.com/develop/ui/compose/side-effects)
- [Lifecycle in Compose](https://developer.android.com/topic/libraries/architecture/lifecycle)
- [State and Compose](https://developer.android.com/develop/ui/compose/state)
- [Kotlin structured concurrency](https://kotlinlang.org/docs/coroutines-basics.html)
