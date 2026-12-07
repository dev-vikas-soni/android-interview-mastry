# Android Process, Task & Lifecycle

## Start with the simple idea

An Android screen, the app process, and the data saved by the app do not all live for the same amount of time.

For example, rotating the phone can recreate an Activity while the app process stays alive. Android can also close the whole app process when the app is in the background. If that happens, everything that was only in memory is lost.

So the main rule is:

**Save important data before the app is closed. Do not depend on a screen or a ViewModel to keep important data safe.**

## 1. Know what can go away

| Thing | What it means | What happens when it goes away? |
|---|---|---|
| Composable or View | The UI shown on the screen | It can be created again when the UI is shown |
| Activity | The Android screen container | Android can destroy and create a new one |
| ViewModel | Holds data and logic for a screen | It can survive rotation, but not process death |
| App process | The running app and its memory | Android can kill it; all in-memory objects are lost |
| Task | The stack of screens used for one user journey | Android can restore the task later |
| Database or file | Data saved on the device | It remains after process death, unless deleted or damaged |
| Server | Data stored by your backend | It can be fetched again when the app reconnects |

A **task** is the set of screens a user moves through. A **process** is the running app in memory. They are different things. One process can serve more than one task.

## 2. Rotation and process death are different

### When the phone rotates

Android may destroy the current Activity and create a new Activity with the new screen size or layout.

The ViewModel can stay alive because Android keeps its ViewModelStore for that screen while the Activity is recreated. But the old Activity, old Views, and old view bindings are gone.

That is why a ViewModel should not keep a reference to an Activity or View. If it does, it may keep the old screen in memory by mistake.

### When Android kills the app process

The whole app process disappears. This means:

- Activities and ViewModels are gone.
- Coroutines running in that process stop.
- In-memory caches and singleton objects are gone.
- onDestroy() is not guaranteed to run before the process is killed.

If the user opens the app again, Android may create a new process and restore the task. The app must rebuild the screen using saved screen details and data from its database or server.

**Example:** Imagine the user is editing an order note. If the note exists only in a ViewModel, it can disappear when Android kills the process. Save the note in Room as the user edits it if losing it would be a problem.

## 3. Where should each kind of state go?

Choose where to save something by asking: "How long must this value survive?"

| Place | Good for | Does it survive process death? |
|---|---|---|
| remember | Small UI values, such as whether a menu is open | No |
| rememberSaveable | Small screen values that Android can restore | It can, when Android restores saved state |
| ViewModel | Screen data while the screen owner stays alive | No |
| SavedStateHandle | Small values needed to rebuild a screen, such as an order ID or search text | It can, when saved state is restored |
| Room / DataStore / files | User data and other information that must stay on the device | Yes |
| Backend | Data that must be shared across devices or users | Yes, and the app can fetch it again |

Do not save a large object or the full screen model in saved state. Save a small value such as an order ID, then load the order from the repository.

A useful way to remember this:

- Is it only needed while drawing the screen? Keep it in the UI.
- Is it needed while the screen is open? A ViewModel may be the right place.
- Must it come back after the app process is killed? Save it in a database or on the server.
- Does the user need it on another device? It needs to reach the backend.

## 4. What do the Activity callbacks really mean?

- onCreate() — this Activity instance is being created.
- onStart() — the Activity is becoming visible.
- onResume() — the Activity is ready for user interaction.
- onPause() — the Activity is losing focus. Keep this callback quick.
- onStop() — the Activity is no longer visible.
- onDestroy() — this Activity instance is being removed. It can happen during a normal finish or a configuration change.

Do not treat onStop() or onDestroy() as the only time to save important data. Android may kill the process without calling them. Save important changes when they happen.

Use lifecycle callbacks for work such as pausing a camera preview or releasing a screen-only resource. Do not wait until a callback to save an order, send a payment, or upload a file.

### Compose example

A screen should normally stop collecting UI updates when it is not active. With Lifecycle Compose, you can write:

~~~kotlin
@Composable
fun OrderRoute(viewModel: OrderViewModel) {
    val state by viewModel.order.collectAsStateWithLifecycle()
    OrderScreen(state = state)
}
~~~

This stops the UI from collecting while it is below the lifecycle state you choose. It does not make the work permanent. If work must continue after the screen closes or the process stops, give it a separate owner such as WorkManager.

## 5. Tasks, Back button, and deep links

A task is the stack of screens for a user journey. The way Android opens an Activity depends on the launch mode, Intent flags, task affinity, and the screens already in the stack.

The common launch modes are:

- standard: normally creates a new Activity instance.
- singleTop: reuses the Activity if it is already at the top of the stack. Android sends the new Intent to onNewIntent().
- singleTask: reuses an Activity in a task and can clear screens above it. Use it only when that is the behavior you want.
- singleInstance and singleInstancePerTask: special cases that keep an Activity in a more isolated task.

Do not pick a launch mode just to hide a navigation bug. First decide what should happen when the user presses Back. Then choose the launch behavior that matches that journey.

A **deep link** opens a specific screen from outside the app, such as from a web link or notification. Test it in two situations:

1. The app is closed and no task exists.
2. The app is already open and has screens in its task.

In both cases, check which screen opens and what Back does. Also check expired links and users who are not allowed to see the requested data. A screen ID in a link is not proof that the user has permission to view it.

## 6. Choosing the right way to run background work

Ask three questions:

1. Does the work need to stop when the screen closes?
2. Must it continue if Android closes the app process?
3. Does the user need to see that it is running?

| Work | Usual choice | Why |
|---|---|---|
| Load data for the current screen | viewModelScope | It stops when the ViewModel is cleared |
| Work that can wait and should be retried later | WorkManager | Android can schedule it again after process death |
| Long-running work the user can see, such as navigation tracking | Foreground service, when allowed | The app must show a notification and follow Android's service rules |
| Small task that only matters right now | Coroutine or executor | It is not saved for later if the process dies |
| Exact alarm | AlarmManager, when the app is allowed to use it | It is for alarm-style timing, not general background jobs |

WorkManager does not promise to run at an exact time. Android chooses when to run it based on system conditions and the rules you set.

A worker can run more than once. For example, the server may receive an upload, but the app may close before it saves the success response. The worker may try again. Give the upload a stable ID and make the server ignore duplicate uploads with the same ID. This is called **idempotency**: repeating the same request does not create a second result.

## 7. How to test these cases

Rotation testing is not the same as process-death testing. Test each case separately:

1. **UI update:** change state and check that the screen updates correctly.
2. **Rotation:** recreate the Activity and check that ViewModel state is still there.
3. **Process death:** close the app process while it is in the background, reopen it, and check that saved screen details and database data are restored.
4. **Deep link:** open a link when the app is closed and when it is already open. Check Back behavior.
5. **Interrupted background work:** stop the process while a worker is running. Check that it can safely try again.
6. **No network:** turn off the network and check which actions still work.

Do not only check that the app does not crash. Check the important user result. For example, the order note should still be there, and retrying an upload should not create a second upload.

## 8. Common bugs and how to avoid them

| Bug | Why it happens | Better approach |
|---|---|---|
| Draft disappears after the app is closed | It was only in a ViewModel | Save the draft in Room or on the server |
| Old Activity leaks after rotation | A long-lived object holds the old Activity or View | Keep Activity and View references out of ViewModels |
| Payment or upload happens twice | The app retries without a stable request ID | Use an idempotency key and check the server result |
| Notification opens the wrong screen | Cold and warm launch behavior was not tested | Test both cases and decide the Back behavior |
| Screen shows old data | It restores an old copy instead of loading current data | Save the ID and load the latest data from the repository |
| Background task is lost | It was started only as an in-process coroutine | Use WorkManager when the work must be saved and retried |

## 9. Interview questions and simple answers

**Q: How would you make a screen survive process death?**

I would first decide what data must come back. I would save small screen details, such as the selected tab or order ID, using saved state. I would save important user data in Room or on the server. When the screen opens again, the ViewModel loads the data through the repository. I would test rotation and process death separately.

**Q: Why not save the whole screen model in SavedStateHandle?**

Saved state is meant for small values that help rebuild the screen. It is not a database. I would save the order ID and load the order from Room or the server. This avoids saving a large, possibly old copy of the order.

**Q: Can WorkManager run a job exactly once?**

No. A job can be tried again. I make the worker safe to run more than once. For a server change, I send a stable request ID so the server can ignore a duplicate.

**Q: Does onStop() mean Android is about to kill the app?**

No. It only means the Activity is no longer visible. The process may stay alive, or Android may kill it later. Important data must already be saved.

## 10. Practice exercise

Build an order screen that has a deep link that opens an order, a selected tab and filter, a note the user can edit, a button that sends the note to the server, and a notification that opens the same order.

Test rotation, app restart, process death, no network, and retrying the send action. Be ready to explain where each value is saved and why.

## References

- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle)
- [Save UI states](https://developer.android.com/topic/libraries/architecture/saving-states)
- [Tasks and back stack](https://developer.android.com/guide/components/activities/tasks-and-back-stack)
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)

## Senior-level lifecycle and process answers

### “Does onDestroy always run?”
No. Process death can terminate the process without giving the app a reliable final lifecycle callback. I persist user-important state continuously or at meaningful transitions, and use saved-state mechanisms for small UI restoration data. onDestroy is cleanup for a lifecycle transition, not a durability guarantee.

### “Is an Activity the same thing as a task?”
No. An Activity instance participates in a task/back stack, while a task represents a user journey/back-stack grouping managed by the system. Launch modes, Intent flags, document tasks and task affinity affect stack behavior. I reason from the actual launch intent and stack state rather than assuming one Activity equals one task.

### “What belongs in saved instance state?”
Small, serializable UI restoration state such as selected item, query or navigation position. Large domain objects, bitmaps and durable business operations belong in repositories/databases or other durable storage. Saved state helps restore a UI after system recreation; it is not a database or a guarantee against every form of data loss.
## 11. Process importance is not an app-controlled priority

Android's process management considers component state and system resource pressure. A visible/resumed Activity generally makes the process more important than a cached process, but the system—not the app—decides when a process is reclaimed. Do not build correctness around a presumed kill order or a guaranteed warning callback.

Distinguish these cases during diagnosis:

- **Configuration change:** Activity instance is recreated; the process normally remains.
- **System process kill:** process memory disappears; Android may later recreate the task using saved state.
- **Force-stop:** package is explicitly stopped; scheduled work and components should not be assumed to run until the user launches it again.
- **Task removal:** user removes the task from Recents; this is not identical to force-stop, and service/worker behavior depends on the API and product design.
- **App data clear/uninstall:** local app data is removed; only remote or separately backed-up data can be recovered.

A robust restoration path does not need to know which exact mechanism happened. It reloads durable domain data, validates the current account and permissions, and treats saved state as optional reconstruction input.

## 12. SavedStateHandle is not a write-ahead log

SavedStateHandle and saved instance state are intended for small values needed to reconstruct UI after system-managed recreation. They are not guaranteed to persist every keystroke synchronously, and they are not a transactional record of business operations. For a user-authored draft that must not be lost, write to durable storage as edits occur (often with debouncing plus a clear flush policy) and test abrupt process termination. Avoid relying on a final lifecycle callback to flush the only copy.

## 13. Task and PendingIntent identity checklist

When a notification or deep link opens the wrong destination, inspect the complete identity used to create the PendingIntent: operation type, request code, component/action/data/type/categories and relevant flags. Extras alone do not participate in PendingIntent matching. Use unique data URIs or request codes for distinct notification targets, and choose mutability only when a platform/API contract requires it. Then test two notifications with different target IDs and both cold and warm task states.


## Related platform deep dives

- [Components, Intents and manifest](14-components-intents-and-manifest.md) — task routing, PendingIntent identity and component entry points.
- [Permissions and app security](11-permissions-and-app-security.md) — exported destinations, deep-link authorization and capability lifecycle.
- [Startup and components](12-startup-components-and-app-initialization.md) — process creation and Application/provider initialization.


## Related platform-depth chapters

[Views and Compose interoperability](08-views-compose-interoperability.md) explains UI-owner recreation across a mixed View/Compose tree; [storage engineering](10-storage-room-files-and-backup.md) covers durable restoration inputs; [background execution on Android 12–16](15-background-execution-android-12-to-16.md) separates process lifetime from scheduler eligibility.
