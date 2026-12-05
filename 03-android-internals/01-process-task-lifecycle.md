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

Android controls process lifetime based on system resource pressure and component importance. Do not assume the app can reliably run cleanup callbacks before process termination. A task is a user-navigation concept, not a process container guarantee: tasks and processes have related but distinct lifetimes, and multiple tasks may refer to the same app process.

## 2. Lifecycle and process death

```mermaid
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
```

The exact callback sequence depends on event and API level. Design around the invariant that in-memory state can disappear without a graceful shutdown path. Activity callbacks describe component visibility and destruction; they are not a durable transaction boundary.

## 3. State placement

- **Composable/local UI state:** ephemeral interaction state such as expanded/collapsed.
- **ViewModel:** screen-level state and orchestration across configuration changes.
- **SavedStateHandle / rememberSaveable:** small inputs needed to reconstruct a screen, such as selected tab, filter, or item ID.
- **Database / files:** durable user-created or cached domain data.
- **Server:** authoritative remote state when the product consistency model says so.

Persist identifiers and reconstruction inputs rather than serializing an entire screen graph. On recreation, reload domain objects through repositories. Saved-state bundles have size and serialization constraints; putting large lists or bitmaps in them can cause transaction-too-large failures and excessive recreation cost. A ViewModel is a cache of screen state, not a persistence mechanism.

## 4. Activity lifecycle reasoning

Understand the practical meaning of onCreate, onStart, onResume, onPause, onStop, and onDestroy rather than memorizing one happy-path sequence. An Activity can be paused but still visible in multi-window or partially obscured situations. onStop generally means it is no longer visible. A configuration change can destroy and recreate the Activity while retaining its ViewModelStore owner relationship; finishing the Activity or clearing its owner removes that ViewModel.

Use lifecycle callbacks to acquire/release resources whose validity depends on visibility or interactivity: camera preview, sensors, receivers, animations, and exclusive resources. Avoid starting irreversible business transactions in callbacks that may be repeated due to recreation. Make such operations idempotent and owned by a longer-lived layer when product semantics require it.

## 5. Task and back stack reasoning

A task is a collection of activities the user interacts with as a unit. Launch modes, intent flags, document tasks, and deep links can alter how activities are created or reused. Avoid using launch modes as a substitute for a coherent navigation model.

When debugging back-stack bugs, record intent action/data/categories/flags, Activity launch mode and task affinity, existing task state and entry point, and whether the Activity was recreated or reused. Test launcher entry, notification entry, app links, explicit intents, and multi-task behavior. Deep links should reconstruct a valid destination path even when the app process and task do not exist.

## 6. Configuration change versus process recreation

A configuration change can recreate an Activity while the process remains alive. A ViewModel can survive that recreation when scoped to the same ViewModelStore owner. Process death removes the ViewModel too. Saved state and durable storage are separate responsibilities.

Do not equate "backgrounded" with "killed." The system may keep a cached process for a long time, but that is an optimization, not a contract. Also distinguish force-stop, task removal, low-memory process reclamation, crash, and reboot; each has different semantics for scheduled work and restart behavior.

## 7. Debugging process-death bugs

1. Identify what state was lost and whether it was expected to be durable.
2. Reproduce with developer options or adb process kill while backgrounded; do not confuse force-stop semantics with ordinary process reclamation.
3. Inspect saved-state inputs and persistence transactions.
4. Verify restoration is idempotent and tolerates missing or stale server data.
5. Test cold start through every entry point, including notifications and deep links.

Instrument restoration with screen/entry-point identifiers, restoration source, and repository outcome. Never log sensitive state merely to diagnose recreation. Ensure partially completed writes use database transactions or durable operation records rather than relying on callback timing.

## 8. Interview answer

**Can I rely on onDestroy to save everything?** No. Process termination is not guaranteed to invoke Activity.onDestroy. Save reconstructable UI state through saved-state APIs and durable domain state through persistence during normal operations, not as a last-second shutdown strategy.

## 9. Advanced interview questions

- **Does a ViewModel survive process death?** No. It survives configuration recreation while its ViewModelStore owner remains, not process termination.
- **Can a task exist without the process?** Yes. Task/back-stack history and process lifetime are separate concepts; the system can recreate components later.
- **What belongs in SavedStateHandle?** Small reconstruction inputs and UI state, not large domain datasets or durable records.
- **Why is onSaveInstanceState not a database?** It is intended for bounded transient restoration state and has parceling/transaction constraints.
- **How do deep links behave on cold start?** The app must build a valid navigation state from the incoming intent and durable identifiers, independent of prior in-memory state.

## 10. Senior/Staff scenario

A commerce app loses the cart screen after the OS reclaims its process during payment. Define what must survive: cart and payment intent are durable domain state; selected tab and scroll position may be saved UI state; transient animation state need not survive. Payment initiation must use a server-side idempotency key and a durable transaction record. On cold start, query payment status rather than assuming the interrupted client call failed. Explain recovery UX, observability, and how to test interruption at every boundary.

## 11. Practice lab

Create a sample app with a multi-step checkout flow. Test rotation, multi-window, backgrounding, process recreation, task removal, deep-link cold start, and duplicate notification taps. Keep only identifiers in saved state and persist checkout progress in Room. Add tests proving that restoration does not submit payment twice.

## References
- [Processes and app lifecycle](https://developer.android.com/guide/components/activities/process-lifecycle)
- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle)
- [Save UI states](https://developer.android.com/topic/libraries/architecture/saving-states)
