# Mobile Security Testing & Incident Response

Security controls need tests. A design document that says “we use Keystore and TLS” does not prove secrets are handled safely, exported components are protected, or account data is isolated.

## 1. Turn threats into test cases

For each threat, write:
- Asset and user impact.
- Entry point and attacker-controlled input.
- Required attacker capability.
- Expected authorization/control.
- Negative test that must fail.
- Evidence to collect without exposing sensitive data.
- Owner and severity if the test fails.

Prioritize reachable attack paths and sensitive operations. Do not treat a long checklist as a threat model.

## 2. Test deep links and exported components

Test malformed schemes/hosts/paths, encoded traversal strings, missing identifiers, oversized values, unexpected MIME types, and unauthorized resource IDs. Verify exported component settings and permission requirements for every supported build variant.

A deep link may identify a resource, but the backend must still authorize access to it. Test account A attempting to open account B's resource.

## 3. Test local data and backup behavior

Inspect what enters app-private storage, external/shared storage, logs, notifications, screenshots, recents thumbnails, and Android backup. Verify account-scoped data is cleared or isolated after logout according to product policy.

For encrypted data, test key invalidation, restore to a different device, app reinstall, key rotation, and corrupted ciphertext. Keystore protects key operations under platform capabilities; the application still needs a safe data lifecycle and recovery plan.

## 4. Test network security

Use a controlled test environment to verify TLS validation, hostname validation, redirect handling, timeout behavior, and safe logging. Confirm no permissive trust manager or debug-only bypass can ship in release. If certificate pinning is used, test backup pins and planned certificate rotation, including recovery from a pinning mistake.

Never test against production users or weaken production trust settings to make a test pass.

## 5. Test authentication lifecycle

Cover:
- Access-token expiry while requests are in flight.
- Several requests attempting refresh at once.
- Refresh-token revocation.
- Logout during an upload.
- Account switch while queued work exists.
- Offline app restart with expired credentials.
- Server-side authorization denial.
- Device clock skew and retry loops.

The key invariant is that data queued for one account must never be sent with another account's credentials.

## 6. Third-party SDK review

For each SDK, record owner, purpose, permissions, data collected, endpoints, storage, update cadence, transitive dependencies, and incident contact. Recheck after upgrades because an SDK can change behavior without a change in your own source code.

Use dependency scanning and runtime network inspection where appropriate. Do not assume a vendor's privacy statement proves the app's actual behavior.

## 7. Security regression suite

A practical suite includes:
- Static checks and dependency vulnerability review.
- Manifest/exported-component checks.
- Deep-link input validation tests.
- Account-isolation tests.
- Token redaction tests for logs and crash breadcrumbs.
- Release build inspection for debug trust bypasses.
- R8/minification integration tests.
- Backup/restore and logout lifecycle tests.
- API authorization tests at the server boundary.

Automate deterministic checks in CI and keep manual penetration testing for higher-risk flows and changing attack surfaces.

## 8. Incident response

If a secret or sensitive data may have leaked:
1. Preserve evidence and identify the affected app versions/cohorts.
2. Determine what data was exposed, where, and for how long.
3. Revoke or rotate credentials/keys where possible.
4. Disable the vulnerable path using a safe control if available.
5. Coordinate legal/privacy/security response under the organization's process.
6. Notify affected users/partners when required.
7. Ship a fix and verify the exposure has stopped.
8. Add a regression test and review similar paths.

Do not delete logs or evidence before the incident owner has preserved what is needed. Do not put exposed secrets into the incident ticket.

## 9. Interview questions

- How do you test that a deep link cannot bypass authorization?
- What happens to queued work during account switch?
- How do you verify a release build does not contain a debug TLS bypass?
- What is the difference between Keystore and encryption of stored data?
- How would you respond to a leaked refresh token?
- How do you evaluate a third-party SDK update?

## 10. Practice lab

Create a test app with a deep link to an account resource, token refresh, local cache, and queued background operation. Add tests for cross-account access, logout during work, invalid deep links, token expiry, and log redaction. Document which guarantees are enforced by the client and which must be enforced by the backend.

## References
- [OWASP MASVS](https://mas.owasp.org/MASVS/)
- [OWASP MASTG](https://mas.owasp.org/MASTG/)
- [Android security best practices](https://developer.android.com/privacy-and-security/security-best-practices)

## Senior-level security validation answers

### “What is the difference between static and dynamic mobile testing?”
Static analysis inspects source, dependencies and artifacts without executing the app. Dynamic testing exercises runtime behavior such as storage, network trust, exported components, WebView bridges, authentication and tampering. Neither alone proves security; combine both with threat-model-driven tests and backend authorization checks.

### “What do you do after a credential leak?”
Contain first: revoke/rotate the credential, disable affected integration if needed, assess access logs and blast radius, and prevent further distribution. Preserve evidence, notify incident owners, remove the secret from source/history where feasible, and add secret scanning plus least-privilege controls. Deleting the visible string alone does not invalidate a leaked credential.

## 11. Incident-response drills

### “A refresh token appears in crash breadcrumbs. What do you do first?”
Treat it as compromised: revoke or rotate it server-side, assess affected sessions and access logs, stop further collection/distribution, and coordinate incident response. Then remove/redact the logging path and validate the fix in release builds. Cleaning the breadcrumb or deleting a log does not invalidate the credential. Preserve required evidence under the incident process without copying the token into tickets or chat.

### “Can certificate pinning stop a compromised device from accessing the backend?”
No. Pinning can reduce exposure to some network interception scenarios, but a rooted/instrumented client can alter runtime behavior, extract data after decryption or invoke APIs directly. Backend authentication, authorization, abuse controls and server-side risk decisions remain mandatory. Pinning also introduces rotation and availability failure modes that must be planned.
