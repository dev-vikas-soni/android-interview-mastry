# Authentication, Storage & Network Security

## 1. Authentication and authorization

Authentication establishes caller identity; authorization decides whether that identity may perform an action on a resource. The app can hide unavailable actions for UX, but the backend must enforce authorization on every sensitive request. Never trust a user ID, account ID, role, or entitlement supplied only by the client.

## 2. Token lifecycle

Use short-lived access tokens and a protected refresh mechanism appropriate to the identity provider. Handle expiry, revocation, account switching, logout, concurrent refresh races, clock skew, and device compromise signals. Serialize refresh where needed so simultaneous requests do not invalidate one another's token state.

Never put credentials in logs, analytics, crash reports, clipboard, screenshots, or insecure preferences. Clear or isolate account-scoped caches and queued work on logout. Define behavior when refresh fails: pause work, require reauthentication, and avoid infinite retry.

## 3. Android Keystore and local data

Keystore can protect cryptographic key material and may bind keys to secure hardware. It does not encrypt application data by itself. Use an authenticated encryption scheme through well-maintained platform/library APIs, manage nonce/IV uniqueness, authentication tags, key rotation, backup/restore, and recovery when keys are invalidated.

Do not invent cryptography or reuse nonces. Minimize local sensitive data and retention. Decide whether data may enter Android backup, screenshots, recents thumbnails, notifications, or external storage. Protect database files and exports according to threat model.

## 4. Network security

Use TLS with platform certificate and hostname validation. Never ship permissive trust managers or hostname verifiers. Certificate pinning can reduce some trust risks but creates certificate rotation and outage failure modes; use only with a documented threat model, backup pins, expiry/rotation process, and emergency recovery.

Avoid leaking secrets in URLs, referrers, analytics, or verbose HTTP logs. Validate server responses and handle redirects deliberately. Use appropriate timeouts, request signing only when the protocol requires it, and replay protection for sensitive operations.

## 5. Deep links and exported components

Treat external intents and deep-link parameters as untrusted. Validate scheme, host, path, identifier format, and authorization. Use explicit exported settings and permission protection where applicable. A valid deep-link token/ID is not proof the caller may access the referenced resource.

WebView bridges should expose the smallest possible API, validate origins and messages, and avoid exposing privileged native methods to arbitrary content.

## 6. Secure coding and operational controls

Keep secrets out of source and build logs. Restrict CI credentials, rotate signing keys, scan dependencies, review SDK permissions, and generate dependency inventory where required. Redact sensitive data from logs and crash breadcrumbs. Security controls need an owner, monitoring, and incident playbook.

## 7. Interview questions and answer signals

- **Where store refresh credentials?** Protected storage with Keystore-backed cryptographic design and minimal exposure; follow identity-provider guidance.
- **What does Keystore protect?** Key material/operations under platform capabilities, not arbitrary app data or a compromised process.
- **Is pinning always safer?** No; rotation and outage risks require operational design.
- **Why backend authorization?** Client can be modified and requests replayed/tampered.
- **What happens on logout?** Revoke/clear credentials, isolate/delete account data and queued work per policy.

## 8. Practice lab

Build a threat-modelled token repository using a test identity provider. Simulate concurrent refresh, expiry, revocation, logout, account switch, and offline queued requests. Add tests proving no request for account A is sent with account B's credentials. Review logs and crash breadcrumbs for accidental token leakage.

## References
- [Android Keystore system](https://developer.android.com/privacy-and-security/keystore)
- [Network security configuration](https://developer.android.com/privacy-and-security/security-config)
- [OWASP MASVS](https://mas.owasp.org/MASVS/)
