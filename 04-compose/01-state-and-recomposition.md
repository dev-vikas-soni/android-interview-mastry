# Compose State, Ownership, and Recomposition

This chapter owns the state model. Runtime internals and compiler mechanics live in chapters 06–07; effects and lifecycle collection are expanded in chapter 04.

## 1. State is a source-of-truth decision

Ask three questions for every value:
1. Who decides the current value?
2. Who needs to read or change it?
3. How long must it survive?

A local visual toggle can live in composition. State shared by siblings belongs at their lowest common owner. Screen/business orchestration commonly belongs in a ViewModel. Durable facts belong in a repository/database/DataStore. Do not hoist every animation detail to a ViewModel, and do not keep business state in a composable merely because it is visible there.

## 2. State hoisting and unidirectional data flow

State flows down; user intent flows up. A stateless component is easier to preview, reuse, and test.

~~~kotlin
@Composable
fun QuantityControl(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
) {
    Row {
        Button(
            onClick = { onQuantityChange((quantity - 1).coerceAtLeast(0)) }
        ) { Text("−") }

        Text(quantity.toString())

        Button(onClick = { onQuantityChange(quantity + 1) }) {
            Text("+")
        }
    }
}
~~~

Imports: androidx.compose.foundation.layout.Row, androidx.compose.material3.Button, androidx.compose.material3.Text, androidx.compose.runtime.Composable, androidx.compose.runtime.getValue, androidx.compose.runtime.mutableStateOf, androidx.compose.runtime.remember, and androidx.compose.runtime.setValue. This component does not own the quantity; its caller is the source of truth.

## 3. Immutable UI snapshots

Compose observes snapshot-aware writes, not arbitrary mutation of nested objects. This is unsafe:

~~~kotlin
var names by remember { mutableStateOf(mutableListOf("Ada")) }
names.add("Grace") // same list reference; not a snapshot-state write
~~~

Prefer immutable replacement:

~~~kotlin
var names by remember { mutableStateOf(listOf("Ada")) }
names = names + "Grace"
~~~

For a large mutable collection, use snapshot-aware collections only when their mutation semantics are required. Immutable snapshots make ownership, equality, and reducer tests easier to reason about.

## 4. Model UI states explicitly

Avoid independent booleans that permit impossible combinations. A sealed model can encode the screen's meaningful states:

~~~kotlin
sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Content(val name: String, val followers: Int) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}
~~~

This example requires Kotlin language support for data objects (Kotlin 1.9+). A production model may retain stale content while refreshing; represent that deliberately rather than accidentally combining booleans.

## 5. Concurrent requests and stale results

A common production bug is an old request completing after a newer selection and overwriting the latest screen. Define a policy: latest-wins, merge, queue, or reject concurrent work. For latest-wins, cancel the previous job or associate results with a request identity. Cancellation alone is not enough if the underlying API ignores cancellation; validate the identity before publishing.

The ViewModel should own this policy. The composable should render the resulting state and emit user intent.

## 6. remember, rememberSaveable, ViewModel, and persistence

| Mechanism | Intended lifetime |
|---|---|
| remember | While the call site remains in composition |
| rememberSaveable | Small saveable UI state across recreation via saved-state mechanisms |
| ViewModel | Configuration changes for its ViewModelStoreOwner |
| SavedStateHandle | Small restoration inputs/state for a ViewModel |
| Repository/database/DataStore | Durable domain state |

Do not store large object graphs in saved state. Store stable identifiers and reconstruct from the data layer. A ViewModel is not durable storage and does not automatically survive process death.

## 7. Recomposition mental model

A state read associates a consumer with the observed state. A relevant write can invalidate that consumer. The runtime may coalesce invalidations, skip eligible work, or cancel/restart optimistic recomposition. A composable must not depend on invocation count. Composition, layout, and draw are separate phases; not every recomposition triggers all of them.

## 8. Interview questions

**Where should state live?** At the lowest owner that satisfies sharing and lifetime requirements. I separate ephemeral visual state, screen orchestration, and durable domain state.

**Why immutable UI state?** It makes transitions explicit, prevents hidden alias mutation, and gives observers a meaningful new snapshot. It also makes concurrent updates and tests easier to reason about.

**Does recomposition mean redraw?** No. State reads invalidate scopes; composition, layout, and drawing are distinct. I identify the expensive phase rather than assuming every recomposition is expensive.

**When is state hoisting harmful?** When it lifts purely local interaction/animation state into a distant owner, increasing API surface and coupling without a sharing or lifetime requirement.

## Practice

Build a search screen with query, selected filter, loading, results, and error states. Define the state owner, event contract, cancellation policy, and restoration requirements. Add a fake repository that completes requests out of order and prove that stale results cannot replace the latest query.

## References

- [Thinking in Compose](https://developer.android.com/develop/ui/compose/mental-model)
- [State and Jetpack Compose](https://developer.android.com/develop/ui/compose/state)
- [Save UI state](https://developer.android.com/topic/libraries/architecture/saving-states)
