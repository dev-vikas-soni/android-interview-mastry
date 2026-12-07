# Navigation, Lifecycle, and State Restoration

The running example is a **banking app** with an account list, account detail, transaction detail, and a payment flow. We will separate back-stack state, screen state, saved restoration inputs, and durable financial operations. These boundaries are easy to blur and expensive to get wrong.

## 1. Navigation state is not domain state

Navigation owns destinations and back-stack structure. A route should carry the smallest stable identifier needed to reconstruct the destination.

For example, navigate to a transaction using `transactionId`, then load the transaction from a repository. Do not pass a mutable transaction object, Activity, large payload, or secret through the route. An ID is a lookup key, not authorization: the repository/backend must still verify that the current user may access the record.

Deep links are untrusted input. Validate syntax, authenticate, authorize, handle deleted/missing records, and define the intended back stack. A deep link should not bypass domain rules simply because it can construct a destination.

## 2. Lifecycle-aware state collection on Android

A route can collect screen state and pass it to a stateless screen:

```kotlin
@Composable
fun AccountRoute(viewModel: AccountViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AccountScreen(
        state = uiState,
        onRetry = viewModel::retry,
    )
}
```

Import: `androidx.lifecycle.compose.collectAsStateWithLifecycle`. This is Android-specific lifecycle integration. Plain `collectAsState` is appropriate for platform-agnostic Compose or deliberately managed lifecycle behavior.

The stateless `AccountScreen` should render its inputs and emit events. It should not acquire the ViewModel itself unless that is an intentional route/container boundary.

## 3. ViewModel lifetime follows its owner

A ViewModel survives configuration changes for its ViewModelStoreOwner. That owner may be an Activity, navigation entry, or another explicitly scoped owner. It does not automatically survive process death.

With Navigation Compose, a ViewModel can be scoped to a back-stack entry or navigation graph. Understand which owner is used for nested graphs and multiple back stacks. Popping a destination can clear its owner and ViewModel; do not assume a popped screen's ViewModel remains forever.

For a bottom-navigation app, each tab may maintain its own back stack. Define whether switching tabs preserves each tab's navigation history and state. Test the actual navigation library/configuration rather than assuming all tabs share one stack.

## 4. Restoration boundaries

| Mechanism | Intended responsibility | Example |
|---|---|---|
| `remember` | Current composition | Temporary expanded section |
| `rememberSaveable` | Small saveable UI input | Selected sort option |
| ViewModel | Screen orchestration across configuration change | Loaded account UI state |
| `SavedStateHandle` | Small restoration inputs for a ViewModel | Account ID, selected tab |
| Repository/database/DataStore | Durable app/domain state | Favourite account, payment status |

A useful principle: save enough information to reconstruct the screen, not the whole object graph. A large transaction list should be reloaded from the repository using an account ID. A critical payment operation must be persisted independently of the screen.

Activity recreation and process death are different tests. Rotation normally preserves the ViewModel for its owner; process death destroys in-memory objects and relies on saved-state and durable data reconstruction.

## 5. Critical operations must outlive the screen

Suppose the user taps Pay and immediately navigates away. If the payment coroutine belongs to a composable scope, it is cancelled when the screen leaves composition. That is not an acceptable ownership model for a financial operation.

A robust payment flow:
1. Generate a stable operation/idempotency key.
2. Send the operation through a repository/domain boundary.
3. Persist operation identity and status in a durable store/backend.
4. Make retries idempotent.
5. Reconcile with backend truth after process restart.
6. Render pending/success/failure from durable operation state.

`SavedStateHandle` may retain a small operation ID for restoration, but it is not the payment ledger. The backend remains authoritative for whether money moved.

## 6. One-shot events and delivery guarantees

A `SharedFlow` with replay zero can lose an event if no collector is active. A replaying flow can deliver an old event again after recreation. A Channel has its own buffering and consumer semantics. None automatically means exactly once.

For transient effects such as a snackbar, best-effort delivery may be fine. For payment confirmation, model the outcome as persistent state until the UI has reconstructed it. Define whether event delivery is best-effort, at-most-once, or repeatable, and make handlers idempotent where duplication is possible.

## 7. Back stack and deep-link interview scenario

**Question:** A user opens a transaction detail from a push notification, then presses Back. What should happen?

A good answer begins with product navigation behavior: should Back return to the account list, a home screen, or exit? The deep-link handler constructs the intended parent stack. The transaction ID is validated and loaded; access is authorized; missing/deleted data has an explicit empty/error state. Do not let the detail screen assume a prior in-app navigation event occurred.

## 8. Testing navigation and restoration

Test separately:
- Navigate from account list to detail and back.
- Deep link directly to detail with a valid ID.
- Deep link with malformed, missing, or unauthorized ID.
- Switch bottom tabs and verify each stack policy.
- Rotate on a detail screen.
- Recreate the process and reconstruct from saved inputs/repository.
- Kill the process during payment and verify idempotent reconciliation.

A test that only rotates the Activity does not prove process-death recovery.

## 9. Interview scenario

**Question:** The user taps Pay, rotates the device, and sees a stale loading indicator. What is your design?

**Strong answer:** “The payment operation is not owned by the composable. It has a stable operation ID and idempotency policy, and its status is persisted by the data layer/backend. The ViewModel reconstructs screen state from that source. Saved state retains only a small navigation/restoration identifier. I test rotation and process death separately and verify retries cannot duplicate the payment.”

## 10. Hands-on assignment

Build an account list/detail/payment flow with nested navigation and a deep link.

**Acceptance criteria:** routes carry stable IDs rather than domain objects; authorization is checked outside navigation; ViewModel owner is explicit; selected tab restoration is tested; payment state is durable and idempotent; process death does not create an ambiguous outcome.

## References

- [Navigation in Compose](https://developer.android.com/develop/ui/compose/navigation)
- [Lifecycle in Compose](https://developer.android.com/topic/libraries/architecture/lifecycle)
- [Save UI state](https://developer.android.com/topic/libraries/architecture/saving-states)
