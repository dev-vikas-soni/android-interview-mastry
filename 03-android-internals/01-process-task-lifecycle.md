# Android Process, Task & Lifecycle

## 1. Separate the lifetimes

| Concept | Represents | Does not guarantee |
|---|---|---|
| Activity instance | One UI controller instance | Process survival |
| Task/back stack | User navigation history | Durable business state |
| Process | Linux process hosting components | Fixed lifetime |
| ViewModel | State scoped to ViewModelStore owner | Survival after process death |
| Saved state | Small restorable UI state | Database/durable transaction |
| Persistent storage | Durable local data | Automatic server synchronization |

Android may reclaim processes based on resource pressure and component importance. Do not rely on a final callback before process death. A task is a navigation concept; task and process lifetimes are related but distinct.

## 2. Configuration change vs process death

On configuration change, Activity instances are recreated and a retained ViewModel can survive through its ViewModelStore owner. On process death, all in-memory objects disappear, including ViewModels and coroutine scopes. The system may later recreate the task and restore saved state. Durable domain data must be loaded from persistence/network.

```mermaid
flowchart TD
 A[Screen visible] --> B{Configuration change?}
 B -->|Yes| C[Activity destroyed and recreated]
 C --> D[ViewModel retained by owner]
 B -->|No| E{Process reclaimed?}
 E -->|No| A
 E -->|Yes| F[All in-memory state lost]
 F --> G[Process recreated later]
 G --> H[Restore small saved UI state]
 H --> I[Reload durable domain data]
```

## 3. State placement

- remember: composition lifetime.
- rememberSaveable: supported small state through saved-state restoration.
- ViewModel: screen state across configuration changes.
- SavedStateHandle: small reconstruction inputs/state.
- Database/DataStore/files: durable local state.
- Backend: authoritative cross-device state.

Do not put large object graphs in saved state or assume ViewModel means persistence. Save identifiers/filters/scroll anchors and reload domain data. Ensure restoration is idempotent.

## 4. Tasks, launch modes, and back stack

Understand task affinity, launch modes, intent flags, document tasks, deep links, and back navigation. These affect whether an Activity is reused, a new task is created, or existing stack entries are cleared/reordered. Choose behavior from user navigation requirements rather than using launchMode as a generic fix.

Deep links and notification intents must reconstruct a coherent back stack and validate identifiers/authorization. Test cold and warm entry paths, multiple tasks, and back behavior.

## 5. Lifecycle-aware work

A lifecycle-bound collector should stop when its UI owner is not in the required state. A screen-scoped coroutine is cancelled when its owner is cleared; it is not durable work. Avoid starting long-running domain operations directly from Activity callbacks without idempotency and explicit ownership.

## 6. Common interview traps

- onDestroy is not guaranteed before process termination.
- ViewModel survives configuration change, not process death.
- Task is not the same as process.
- Saved state is not a database.
- A process can host multiple components/tasks.
- Restored navigation state does not imply restored domain data.

## 7. Interview questions

- **Where persist a checkout draft?** Durable local storage if it must survive process death; saved state only for lightweight UI reconstruction.
- **What survives rotation?** ViewModel state scoped to retained owner; Activity/Views are recreated.
- **What survives process death?** Only persisted/saved-state information, not arbitrary in-memory objects.
- **Why not rely on onDestroy?** Process may be killed without graceful lifecycle completion.
- **How test restoration?** Activity recreation and process-death restoration are separate scenarios.

## 8. Practice lab

Create a screen with filter, scroll position, and server-backed detail. Verify rotation, background process recreation, task removal, and deep-link cold start. Ensure small UI state restores while domain data reloads from durable sources.

## References
- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle)
- [Save UI states](https://developer.android.com/topic/libraries/architecture/saving-states)
- [Tasks and back stack](https://developer.android.com/guide/components/activities/tasks-and-back-stack)
