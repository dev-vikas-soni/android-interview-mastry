# Compose Effects, Coroutines, and Lifecycle Integration

Layout, modifiers, navigation, and gesture mechanics now have dedicated chapters. This chapter owns effect lifecycle and the boundary between composition and asynchronous work.

## 1. Choose the owner before the API

Ask whether the operation should live only while a composable is present, whether it is initiated by a user event, or whether it must survive leaving the screen.

- LaunchedEffect: suspend work tied to composition identity and keys.
- rememberCoroutineScope: launch from a callback; scope is cancelled when the call site leaves composition.
- DisposableEffect: register/unregister a listener or resource.
- SideEffect: publish committed Compose state to a non-Compose object after successful recomposition.
- rememberUpdatedState: keep a long-lived effect alive while exposing the latest callback/value.
- ViewModel/repository: screen/business operations that must outlive one composition.

## 2. Keys are lifecycle contracts

When a LaunchedEffect key changes, the previous coroutine is cancelled and a new one starts. If the composable leaves composition, the coroutine is cancelled. Include values whose change means the work is no longer relevant. Do not use random keys or timestamps to force restarts.

~~~kotlin
@Composable
fun UserRoute(userId: String, viewModel: UserViewModel) {
    LaunchedEffect(userId) {
        viewModel.load(userId)
    }
}
~~~

This is appropriate only if loading is intentionally owned by this composition. Many applications instead expose a selected ID to the ViewModel and let the ViewModel own the request policy.

## 3. Callback freshness versus resource identity

If a listener should remain registered while its callback changes, use rememberUpdatedState. If the resource itself changes, put that resource in DisposableEffect keys.

~~~kotlin
@Composable
fun ConnectivityObserver(
    source: ConnectivitySource,
    onStatus: (Boolean) -> Unit,
) {
    val currentOnStatus by rememberUpdatedState(onStatus)

    DisposableEffect(source) {
        val listener: (Boolean) -> Unit = { connected ->
            currentOnStatus(connected)
        }
        source.addListener(listener)
        onDispose { source.removeListener(listener) }
    }
}
~~~

ConnectivitySource is an application-defined interface. The same listener instance is used for registration and removal. If the subscription should be enabled/disabled, include enabled in the key and conditionally register.

## 4. snapshotFlow

Use snapshotFlow to observe snapshot state from a coroutine, for example a scroll position. Apply distinctUntilChanged or other Flow operators when the consumer needs semantic transitions rather than every value. Avoid moving business decisions into a UI scroll observer unless the behavior is genuinely UI-scoped.

## 5. collectAsState versus lifecycle-aware collection

In Android screens, collectAsStateWithLifecycle is generally preferred so collection follows the Lifecycle. Plain collectAsState is useful for platform-agnostic Compose or deliberately managed lifecycle behavior. This distinction is platform-specific; do not import Android lifecycle dependencies into commonMain without an abstraction.

## 6. Common failure modes

- Missing key: effect retains stale resource/input.
- Excessive key: unnecessary cancellation and restart.
- Side effect in composable body: duplicated or abandoned work.
- DisposableEffect cleanup uses a different listener identity.
- LaunchedEffect used for a payment/upload that must outlive the screen.
- One-shot event assumed to be delivered exactly once without defining collector/replay/persistence semantics.

## 7. Interview questions

**LaunchedEffect versus rememberCoroutineScope?** LaunchedEffect starts because composition state/keys say the work should run. rememberCoroutineScope gives an event callback a composition-owned scope to launch work. Choose based on the trigger and lifetime.

**Why rememberUpdatedState?** It updates the value observed by a long-lived effect without restarting the effect. It does not replace correct keys for resource identity.

**Can LaunchedEffect guarantee work completes?** No. It is cancelled when keys change or the call site leaves composition. Durable work needs an owner with an appropriate lifetime and persistence strategy.

## References

- [Side effects in Compose](https://developer.android.com/develop/ui/compose/side-effects)
- [Lifecycle in Compose](https://developer.android.com/topic/libraries/architecture/lifecycle)
- [State and Compose](https://developer.android.com/develop/ui/compose/state)
