# Android Platform Compatibility & Testing Matrix

**Validation:** D0/D1 planning guide. Fill in the app's actual SDK levels, AndroidX versions, device fleet and policy requirements. This is not a claim that illustrative chapters have been device-tested.

## 1. Compatibility is a product contract

Define minSdk, targetSdk policy, compileSdk/AGP baseline, Kotlin/AndroidX/Compose/Room/WorkManager/OkHttp versions, supported device classes/ABIs, OEM behavior, accessibility/locale/font/window coverage, and enterprise/multi-user needs.

Target SDK upgrades can change permission, background execution, notification, storage and component behavior. Treat them as behavior migrations with release tests, not only build configuration changes.

## 2. Capability matrix

| Capability | Compatibility questions | Negative tests |
|---|---|---|
| Runtime permissions | OS/target behavior, one-time/approximate access | Denied, revoked, partial, Settings changed |
| Notifications | Runtime permission, channels | Permission denied, channel blocked |
| Background work | Quotas, constraints, FGS start rules | Force-stop, process death, network loss |
| Storage | Scoped storage, URI grants, backup | URI revoked, storage full, restore |
| Deep links | App Links, task/back behavior | Malformed, expired, unauthorized |
| Media/camera | Codec, camera capability, thermal/lifecycle | Permission revoked, device unavailable |
| Windowing | Insets, rotation, foldable/resizable, font scale | RTL, small/large window, large text |
| Runtime/package | ABI splits, R8, desugaring, dynamic features | Minified release, split install, upgrade |
| Security | Exported components, TLS, Keystore | Untrusted caller, invalid cert, key invalidation |

### Current platform-change regression set

Keep a target-SDK upgrade test list alongside the general device matrix:

- Android 12 / target 31: background FGS start denial, explicit exported attributes for manifest components with intent filters, PendingIntent mutability declaration, exact-alarm access.
- Android 13 / target 33: notification permission granted/denied, media permission split, notification-channel disabled state.
- Android 14 / target 34: FGS type/type-specific permission validation, partial photo-library access, dynamic receiver export flags, implicit Intent and mutable PendingIntent restrictions.
- Android 15 / target 35: dataSync/mediaProcessing FGS timeout and BOOT_COMPLETED launch restrictions.
- Android 16 / API 36: job quota behavior while an FGS is active (this OS behavior applies regardless of target SDK), stop-reason diagnostics and UIDT suitability. See the [Android 12–16 background execution matrix](15-background-execution-android-12-to-16.md).

Run each test against both the relevant OS version and target-SDK behavior. A device upgrade and an app target-SDK upgrade are different migrations; test both.

## 3. Test layers and what they prove

- JVM unit: deterministic business logic, parsers, reducers and retry policy.
- Robolectric/local framework: selected framework behavior under its simulation; not a real device.
- Instrumentation: app/framework integration on emulator/device.
- Physical device: hardware, OEM, sensor, camera, thermal and radio behavior.
- Macrobenchmark/Perfetto: measured scenario on a defined device/build.
- Manual accessibility: TalkBack, switch access, keyboard, focus and real interaction.
- Release artifact: R8, resources, merged manifest, APK splits, signing and install/upgrade.

Do not substitute one layer for another without stating the gap.

## 4. Minimum release matrix

A broad consumer app might start with minimum supported API, current target API, previous major API, lower-tier physical device, mainstream physical device, large-screen/foldable if supported, RTL/large font scale, and minified release installed through the delivery split mechanism.

Derive the actual matrix from analytics, support data, business risk and policy—not a fixed device count.

## 5. Upgrade and migration testing

Test fresh install; supported old DB schemas; upgrade while work queued; upgrade during partial upload/download; account switch/logout; permission state changes across OS update; backup restore to new device; and rollback/feature-disable path where supported.

The question is not only whether the new version launches, but whether it preserves user/server invariants across transitions.

## 6. Production readiness record

For each platform feature record API contract/version behavior, owner/lifetime, permission/security boundary, failure/retry semantics, observability, automated/manual test level, rollout guardrail, rollback and unsupported combinations.

## Interview answer

“I define support as an explicit compatibility matrix across API levels, target-SDK behavior, device classes, form factors and release artifacts. I use unit tests for logic, instrumentation for framework integration, physical devices for hardware/OEM behavior, and benchmarks for measured performance. Upgrade, permission revocation, process death and account changes are first-class test scenarios.”

## Staff-level follow-ups

- How do you decide which API/device combinations deserve physical-device coverage based on fleet risk?
- How do you coordinate target-SDK upgrades across product teams and SDK dependencies?
- Which compatibility failures block rollout, and who owns exception approval?

A strong Staff answer describes data-driven fleet selection, staged upgrades, ownership, risk acceptance and rollback signals.

## Official references

- [Android versions and API levels](https://developer.android.com/tools/releases/platforms)
- [Behavior changes](https://developer.android.com/about/versions)
- [App compatibility](https://developer.android.com/guide/app-compatibility)
- [Testing fundamentals](https://developer.android.com/training/testing/fundamentals)
- [Adaptive layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive)
