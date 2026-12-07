# Android Permissions, App Security & Privacy Boundaries

**Validation:** D0/D1. This is not a penetration test or security approval. Guidance is API/version-sensitive; verify current platform and distribution policy before shipping.

## 1. Threat-model the capability

For every sensitive capability ask: what user goal needs it; can a picker or narrower capability work; is access one-time, foreground or background; what data is collected and retained; what happens on denial/revocation; and what degraded experience remains?

Permission granted is not a durable entitlement. Re-check when the operation occurs. Do not infer authorization from a previously displayed UI state.

## 2. Runtime permissions and partial access

On supported Android versions, dangerous permissions are requested at runtime. The exact permission set and dialog depend on OS version, target SDK and feature. Prefer narrow system pickers where they meet the requirement.

A sound flow explains the feature at point of need, requests minimum access, handles grant/denial/restriction, offers Settings only when appropriate, re-evaluates on return, and keeps unrelated functionality available. Do not repeatedly prompt after denial.

## 3. Location and background access

Location has precision and lifetime dimensions. Approximate may be enough for discovery; precise needs justification. Background location is a separate sensitive capability and its availability/review requirements vary by platform and distribution policy.

Design for approximate/precise results, one-time grant and revocation, background-use explanation, sampling/battery budget, foreground-service requirements, retention/deletion, and stopping collection after logout/disablement. A foreground service does not bypass permission or background-start restrictions.

## 4. Notifications and alarms

Notification permission and channel settings affect visibility. Successful posting does not prove the user saw it. Do not make a notification the only durable record of an event.

Exact alarms are for genuinely time-sensitive user-facing behavior and may require special access depending on OS/version/use case. WorkManager is not an exact alarm mechanism. Justify the timing contract.

## 5. Exported components and Intent validation

Review the merged manifest for every Activity, Service, BroadcastReceiver and ContentProvider:
- exported status and reachable callers;
- component permission and caller checks;
- URI grants and their scope/lifetime;
- validation of extras, type, size, version and ownership;
- deep-link authentication and authorization after routing.

A deep link is untrusted input. Validate scheme/host/path and parameters, prevent open redirects, and load data through an authorization-enforcing repository. Hiding a button is not access control.

For PendingIntent, choose mutability intentionally and scope identity/request code/Intent data to avoid collisions. Immutable is the default unless mutation is required by the integration.

## 6. ContentProvider and URI security

A provider is an IPC surface. Enforce read/write permissions, path-level authorization, URI-grant behavior and input validation. Avoid arbitrary filesystem path exposure. A caller-supplied ID is not proof of ownership or tenant membership.

## 7. WebView and JavaScript bridges

Treat WebView as an embedded browser. Load only intended origins, avoid JavaScript unless needed, never expose privileged bridges to untrusted content, validate navigation/external intents, avoid mixed content/unsafe file access, and keep components patched. Do not put long-lived credentials in URLs or JavaScript-accessible storage.

An origin allowlist must validate normalized scheme/host/port and redirects, not substring-match a hostname.

## 8. TLS and certificate pinning

Use platform TLS validation and Network Security Configuration. Never ship trust-all TrustManagers or hostname verifiers. Pinning adds rotation and recovery risk: backup pins, emergency recovery and app-update lag need explicit design. Pinning does not replace TLS correctness, authorization or server abuse prevention.

## 9. Keystore, secrets and local data

Keystore can keep key material non-exportable and perform crypto operations. It does not automatically encrypt every app file or protect a compromised process from invoking an authorized key.

Threat-model device lock state, user-auth requirements, key invalidation, backup/restore, runtime compromise, token rotation and log/crash/analytics leakage. Client-side encryption does not stop an attacker controlling the running app from invoking decryption.

## 10. Privacy-safe observability

Use telemetry allowlists. Redact access/refresh tokens, authorization headers, signed URLs, precise location, payment data and user-authored content. Use pseudonymous correlation IDs with retention and access controls. Breadcrumbs should describe transitions without copying secrets.

## 11. Security review checklist

- [ ] Merged release manifest exported components reviewed.
- [ ] Deep links tested with malformed, expired and unauthorized input.
- [ ] PendingIntent mutability and identity reviewed.
- [ ] Provider paths and URI grants constrained.
- [ ] Permission denial/revocation/partial access tested.
- [ ] Background location, notification and exact-alarm use justified.
- [ ] WebView origins/navigation/JS bridge threat-modeled.
- [ ] TLS validation enabled; no trust-all fallback.
- [ ] Secrets excluded from logs, backup and analytics.
- [ ] Logout/account switch invalidates credentials and isolates local data.
- [ ] Negative/unauthorized regression tests exist.

## Senior interview answer

“I treat permissions and exported components as capability boundaries. I request narrow access at point of need, handle denial/revocation as normal states, and enforce authorization at the data boundary rather than in UI. I review the merged manifest, deep links, PendingIntents, providers, WebViews, TLS, Keystore lifecycle, backup and telemetry. I test unauthorized and revoked paths, not only happy paths.”

## Staff-level follow-ups

- How do you create a permission-minimization standard that feature teams can apply without blocking delivery?
- How do you respond when a platform or store-policy change invalidates an existing background capability?
- How do you prove privacy-safe telemetry across SDKs owned by multiple teams?

A strong Staff answer connects threat modeling to design review, shared platform guardrails, incident response, audit evidence and accountable data retention.

## Official references

- [Request app permissions](https://developer.android.com/training/permissions/requesting)
- [Permission best practices](https://developer.android.com/training/permissions/usage-notes)
- [Background location](https://developer.android.com/develop/sensors-and-location/location/permissions/background)
- [Notification runtime permission](https://developer.android.com/develop/ui/views/notifications/notification-permission)
- [App manifest](https://developer.android.com/guide/topics/manifest/manifest-intro)
- [Android App Links](https://developer.android.com/training/app-links)
- [WebView cross-app scripting risks](https://developer.android.com/privacy-and-security/risks/cross-app-scripting)
- [Network Security Configuration](https://developer.android.com/privacy-and-security/security-config)
- [Keystore](https://developer.android.com/privacy-and-security/keystore)
