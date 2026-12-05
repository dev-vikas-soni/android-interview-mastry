# Process, Task & Lifecycle

## 1. Separate the lifetimes

| Concept | What it represents | What it does not guarantee |
|---|---|---|
| Activity instance | One UI controller instance | Process survival |
| Task/back stack | User navigation history | Durable business state |
| Process | Linux process hosting app components | A fixed lifetime |
| ViewModel | State holder scoped to a ViewModelStore owner | Survival after process death |
| Saved state | Small restorable state captured by framework APIs | A database or arbitrary object graph |
| Persistent storage | Durable local data | Automatic synchronization with server |

Android controls process lifetime based on system resource pressure and component importance. Do not assume the app can reliably run cleanup callbacks before process termination.

## 2. Lifecycle and process death

~~~mermaid
flowchart TD
    A[User opens screen] --> B[Activity and ViewModel created]
    B --> C[Render from state]
    C --> D{Configuration change?}
    D -->|Yes| E[Old Activity destroyed]
    E --> F[New Activity attaches to retained ViewModel]
    D -->|No| G{Process reclaimed?}
    G -->|No| C
    G -->|Yes| H[Process and in-memory objects disappear]
    H --> I[App recreated later]
    I --> J[Restore saved UI state]
    J --> K[Reload durable domain data]
~~~

The exact callback sequence depends on event and API level. Design around the invariant that in-memory state can disappear without a graceful shutdown path.

## 3. State placement

- **Composable/local UI state:** ephemeral interaction state such as expanded/collapsed.
- **ViewModel:** screen-level state and orchestration across configuration changes.
- **SavedStateHandle / rememberSaveable:** small inputs needed to reconstruct a screen, such as selected tab, filter, or item ID.
- **Database / files:** durable user-created or cached domain data.
- **Server:** authoritative remote state when the product consistency model says so.

Persist identifiers and reconstruction inputs rather than serializing an entire screen graph. On recreation, reload domain objects through repositories.

## 4. Task and back stack reasoning

A task is a collection of activities the user interacts with as a unit. Launch modes, intent flags, document tasks, and deep links can alter how activities are created or reused. Avoid using launch modes as a substitute for a coherent navigation model.

When debugging back-stack bugs, record intent action/data/categories/flags, Activity launch mode and task affinity, existing task state and entry point, and whether the Activity was recreated or reused.

## 5. Configuration change versus process recreation

A configuration change can recreate an Activity while the process remains alive. A ViewModel can survive that recreation when scoped to the same ViewModelStore owner. Process death removes the ViewModel too. Saved state and durable storage are separate responsibilities.

## 6. Debugging process-death bugs

1. Identify what state was lost and whether it was expected to be durable.
2. Reproduce with developer options or adb process kill while backgrounded; do not confuse force-stop semantics with ordinary process reclamation.
3. Inspect saved-state inputs and persistence transactions.
4. Verify restoration is idempotent and tolerates missing or stale server data.
5. Test cold start through every entry point, including notifications and deep links.

## Interview answer

**Can I rely on onDestroy to save everything?** No. Process termination is not guaranteed to invoke Activity.onDestroy. Save reconstructable UI state through saved-state APIs and durable domain state through persistence during normal operations, not as a last-second shutdown strategy.

## References
- [Processes and app lifecycle](https://developer.android.com/guide/components/activities/process-lifecycle)
- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle)
- [Save UI states](https://developer.android.com/topic/libraries/architecture/saving-states)
