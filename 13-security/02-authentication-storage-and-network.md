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

## 9. Senior-level interview answers

### “Does Android Keystore encrypt my database?”

No. Keystore protects cryptographic key material and can perform cryptographic operations with hardware-backed protection where supported. The app must still encrypt sensitive database/file contents using a vetted authenticated-encryption design and manage key lifecycle, IV/nonce uniqueness, backup/restore and invalidation. Keystore also does not protect data after a compromised process has legitimately obtained plaintext or requested a decrypt operation.

### “Would you pin the API certificate?”

Only with a threat model that justifies the operational cost. Pinning can reduce exposure to some compromised trust anchors, but it creates outage risk during certificate/key rotation and can fail for legitimate interception/debug environments. I define backup pins, rotation overlap, expiry, monitoring and emergency recovery before enabling it. Platform TLS validation remains mandatory; pinning is not a replacement for hostname verification.

### “What happens if two requests refresh the token concurrently?”

I serialize refresh or use a single-flight mechanism so concurrent callers await one refresh result. I atomically replace the token pair, handle refresh-token rotation, and ensure a late response cannot overwrite a newer credential. On revocation or invalid_grant, I transition the session to reauthentication rather than retry forever. Tests cover simultaneous 401s, process restart and account switching.

### “Can the mobile client decide whether a user is authorized?”

No. Client checks improve UX but are bypassable. The backend derives identity from authenticated credentials and authorizes every resource/action against server-owned policy. It must not trust a client-supplied account ID, role, entitlement or object owner. I also treat deep-link IDs and push payloads as untrusted references.

### “How do you handle logout with offline work?”

I define policy per data sensitivity and product promise. At minimum I revoke/clear local credentials, prevent queued operations from using another account's token, and isolate or delete account-scoped caches. If pending work is retained for the same account, it stays bound to that identity and encrypted at rest. The user is told whether work was cancelled, retained, or needs reauthentication.

## 10. Security precision checklist

- Keystore is a key-protection facility, not automatic file/database encryption.
- TLS hostname and certificate validation must remain enabled; never install trust-all managers.
- Encryption at rest does not protect plaintext from a process already compromised at runtime.
- Pinning requires rotation, backup pins, expiry and recovery ownership.
- Refresh-token rotation introduces races; token storage updates must be atomic and account-scoped.
- Client-side authorization is advisory; server-side authorization is authoritative.
