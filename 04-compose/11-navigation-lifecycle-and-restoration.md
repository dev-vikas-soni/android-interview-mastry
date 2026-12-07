# Navigation, Lifecycle, and State Restoration

## Separate navigation state from domain state

Navigation owns destinations and back-stack structure. A destination should receive the smallest stable identifier needed to reconstruct content. Load the entity from a repository and enforce authorization there; possession of an ID is not authorization.

Avoid passing large mutable domain objects, Activity instances, or secrets in route arguments. Deep links are untrusted input: validate syntax, authenticate, authorize, handle deleted records, and define the expected back stack.

## Lifecycle-aware collection

On Android, prefer lifecycle-aware collection for screen state.

~~~kotlin
@Composable
fun AccountRoute(viewModel: AccountViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AccountScreen(
        state = uiState,
        onRetry = viewModel::retry,
    )
}
~~~

Import androidx.lifecycle.compose.collectAsStateWithLifecycle. Lifecycle-aware collection starts/stops according to the configured lifecycle state. Plain collectAsState is appropriate in platform-agnostic Compose or when lifecycle behavior is deliberately managed.

## ViewModel ownership and multiple back stacks

A ViewModel's lifetime is defined by its ViewModelStoreOwner, commonly a navigation entry or Activity. It survives configuration changes for that owner but is not durable storage. Navigation Compose can scope ViewModels to back-stack entries; understand the owner used by nested graphs and multiple back stacks.

Do not assume every destination shares one ViewModel or that popping a destination preserves its ViewModel forever. Scope explicitly and test the intended navigation behavior.

## Restoration boundaries

- remember: composition lifetime.
- rememberSaveable: small saveable UI state via saved-state mechanisms.
- SavedStateHandle: ViewModel restoration inputs/state.
- ViewModel: configuration-change lifetime for its owner.
- Repository/database/DataStore: durable state.

Store enough information to reconstruct the screen, not the entire object graph. Persist durable user actions in the data layer; do not rely on a transient navigation event to guarantee business completion.

## Event delivery guarantees

A SharedFlow with replay zero can lose events while no collector is active. A replaying flow can redeliver after recreation. A Channel has its own buffering and consumer semantics. None automatically means exactly once.

For critical outcomes, model the outcome as state that remains true until acknowledged or persisted. For transient effects, document whether delivery is best-effort, at-most-once, or repeatable and make handlers idempotent where possible.

## Interview scenario

A user taps Pay, rotates the device, and returns to a stale loading indicator. Explain how the payment operation is owned independently of the composable, how request identity prevents duplicate submission, how durable status is persisted, and how the UI reconstructs from repository state after process death.

## References

- [Navigation in Compose](https://developer.android.com/develop/ui/compose/navigation)
- [Lifecycle in Compose](https://developer.android.com/topic/libraries/architecture/lifecycle)
- [Save UI state](https://developer.android.com/topic/libraries/architecture/saving-states)
