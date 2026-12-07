# Android Components, Intents, Manifest & Task Routing

**Validation:** D0/D1. Explanatory examples are not compiled. Inspect the merged manifest and test behavior on the app's supported API/target-SDK matrix.

## 1. Components are system entry points

Android's primary app components are Activities, Services, BroadcastReceivers and ContentProviders. They are not simply classes that your code calls. The system creates, binds, starts, routes and may host them in processes according to manifest declarations and runtime rules.

| Component | Main contract | Design concern |
|---|---|---|
| Activity | User-facing entry/navigation destination | Task stack, recreation, saved state, exported entry points |
| Service | Started or bound component for work/IPC | Not a thread; background start restrictions; process death |
| BroadcastReceiver | Respond to a broadcast event | Short execution window; untrusted input; schedule longer work |
| ContentProvider | Structured URI-based data access | Caller identity, permissions, URI grants, transaction/data boundaries |

A component declaration is part of the app's externally observable API and security surface.

## 2. Explicit versus implicit Intents

An explicit Intent names the target component. An implicit Intent describes an action/data/type and asks Android to resolve a matching component.

Use explicit Intents for internal navigation and service calls where the target is known. Use implicit Intents when intentionally handing work to another app/system handler, such as sharing content or opening a document.

Never assume an implicit Intent resolves to a trusted or unique app. Handle no-handler and multiple-handler behavior, and avoid sending secrets in extras to arbitrary handlers.

For external entry points, validate:
- action and data URI;
- scheme, normalized host, port and path;
- MIME type and payload size;
- required extras, types and version;
- authentication and authorization for the referenced resource.

## 3. Task stack and Back behavior

A task is a user journey's Activity back stack, not an app process. Launch mode, task affinity, Intent flags and existing task state influence where a destination appears.

Design Back behavior first, then select launch flags/modes. Test cold launch, warm launch, existing task, notification entry, deep link, document-style entry and multi-window as applicable. Avoid choosing singleTask or clearing flags merely to hide a navigation bug.

## 4. PendingIntent identity and mutability

A PendingIntent is a token the system or another app can use later on the creator's behalf. It is not equivalent to a normal Intent.

Identity depends on the PendingIntent type and matching fields; extras alone do not provide a safe uniqueness boundary. Use distinct request codes and/or Intent data/action/component where separate tokens are required. Update/cancel flags affect token reuse.

Prefer immutable PendingIntents unless the receiver must fill in or modify specific fields. If mutable is required, constrain the target and validate all fill-in data. Do not place secrets in a token that another component can trigger.

A notification bug where every row opens the same item often comes from token identity collisions. Test two different IDs and verify each PendingIntent routes to its own resource.

## 5. BroadcastReceiver execution

A receiver's onReceive callback normally runs on the main thread and must return quickly. Do not launch unowned asynchronous work and assume the process will remain alive after returning.

For longer work, hand off to a supported scheduler such as WorkManager or a qualifying foreground service, following current background execution rules. Use goAsync only for bounded asynchronous completion within the receiver's allowed execution window; it is not a durable job scheduler.

Treat broadcasts as untrusted input unless the sender/permission contract proves otherwise. Validate extras and protect custom broadcasts with appropriate permissions or explicit package/component targeting.

## 6. Started and bound Services

A started Service remains started until stopped, subject to system process management and current background restrictions. A bound Service exists while clients are bound, but client binding does not make the service/process immortal.

A Service callback runs on the main thread by default. Move blocking work to an owned executor/coroutine scope. Define start/stop, bind/unbind, foreground notification, cancellation and process-death behavior explicitly.

A local Binder can execute in-process; a remote Binder crosses a process boundary and introduces marshalling, threading and death semantics. Do not let a local-only implementation assumption leak into the public contract.

Foreground services are restricted to qualifying user-visible work and require the correct service type/permissions/notification behavior for the target platform. They are not a generic way to keep background work alive.

## 7. ContentProvider boundaries

Providers expose data through content URIs and may be called by other processes/apps. Design:
- exported status and read/write permissions;
- path-level access rules and URI grants;
- caller identity and per-record authorization;
- projection/selection validation;
- cursor/file-descriptor lifetime;
- cancellation and concurrent query behavior;
- process initialization cost.

Do not expose raw filesystem paths. A URI grant should be scoped to the required content and duration.

## 8. Manifest merge and release review

The final manifest is the result of merging app, library and build-variant manifests. Inspect the merged release manifest—not only the source manifest.

Review exported attributes, intent filters, permissions, process names, providers, authorities, service types, backup/data-extraction rules and deep-link verification. A transitive library can contribute a component or permission that changes the app's surface.

Keep manifest merge reports in release debugging artifacts when a change unexpectedly adds an exported component or provider.

## 9. Target-SDK security changes to know

| Version / target | Behavior | What to audit |
|---|---|---|
| Android 12 / target 31+ | Components with intent filters must explicitly declare android:exported | Merged manifests from app and libraries; exported status must match the intended caller contract |
| Android 12 / target 31+ | Every created PendingIntent must explicitly declare immutable or mutable | Prefer immutable; mutable only for a concrete fill-in use case |
| Android 14 / target 34+ | Context-registered receivers must specify RECEIVER_EXPORTED or RECEIVER_NOT_EXPORTED, except receivers only for system broadcasts | Register the narrowest receiver visibility; validate custom broadcast senders |
| Android 14 / target 34+ | Implicit Intents are delivered only to exported components; mutable PendingIntents cannot wrap an implicit Intent without a component or package | Use explicit internal Intents and explicit base Intents for mutable tokens |
| Android 14 / target 34+ | Background Activity launch privileges are more tightly controlled | Do not use a receiver/service as a notification trampoline; route notification taps directly through an Activity PendingIntent |

For an app-internal component, prefer an explicit Intent rather than marking it exported merely to make implicit routing work. For a mutable PendingIntent, set a concrete component/package and constrain the fields a sender can fill in. Avoid opting out of platform protections as a compatibility shortcut.

## 10. Testing checklist

- Launch explicit internal Activity and validate task/back behavior.
- Resolve implicit share/open Intents with no handler and multiple handlers.
- Test notification PendingIntent identity for multiple records.
- Invoke exported entry points with malformed and unauthorized data.
- Verify receiver work is handed off and survives process death where required.
- Test started/bound service lifecycle and remote process death.
- Test provider URI grants, denied callers and revoked grants.
- Inspect merged manifests for debug and minified release variants.
- Test deep links with app absent, task present, expired session and wrong account.

## Senior interview answer

“I treat components as system-managed entry points with explicit contracts. I choose explicit versus implicit Intents based on trust and routing, design task/Back behavior before flags, give PendingIntents unique identity and minimum mutability, keep receiver callbacks bounded, and treat Services as components rather than threads. Providers and exported components are IPC/security boundaries. I inspect the merged release manifest and test cold/warm task behavior plus unauthorized callers.”

## Staff-level follow-ups

- How do you prevent a transitive SDK from silently adding an exported component or permission?
- How would you create a manifest/component security gate that scales across many app modules?
- How do you evolve a deep-link contract while old app versions and external senders remain active?

A strong Staff answer covers merged-manifest diffs, policy-as-code, compatibility windows, telemetry and incident containment.

## Official references

- [App fundamentals](https://developer.android.com/guide/components/fundamentals)\n- [Android 12 behavior changes: exported components and PendingIntent mutability](https://developer.android.com/about/versions/12/behavior-changes-12)\n- [Android 14 behavior changes: implicit Intents and dynamic receivers](https://developer.android.com/about/versions/14/behavior-changes-14)\n- [PendingIntent security risks](https://developer.android.com/privacy-and-security/risks/pending-intent)
- [Intents and intent filters](https://developer.android.com/guide/components/intents-filters)
- [Tasks and back stack](https://developer.android.com/guide/components/activities/tasks-and-back-stack)
- [PendingIntent](https://developer.android.com/reference/android/app/PendingIntent)
- [Broadcasts](https://developer.android.com/develop/background-work/background-tasks/broadcasts)
- [Services](https://developer.android.com/develop/background-work/services)
- [Content providers](https://developer.android.com/guide/topics/providers/content-providers)
