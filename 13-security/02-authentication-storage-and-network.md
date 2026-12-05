# Authentication, Storage & Network Security

## 1. Authentication versus authorization

Authentication establishes who the caller is. Authorization decides what that identity may do to a particular resource. The mobile app can improve UX by hiding unavailable actions, but the backend must enforce authorization for every sensitive operation.

## 2. Token lifecycle

Use short-lived access tokens and an appropriately protected refresh mechanism. Handle expiry, revocation, account switching, logout, device compromise signals, and concurrent refresh races. Avoid writing tokens to logs, analytics, crash reports, clipboard, or insecure preferences.

## 3. Android Keystore

Keystore can protect cryptographic key material and, where supported, bind keys to secure hardware. It does not automatically encrypt application data by itself: use keys with an appropriate cryptographic construction and manage IVs/nonces, authentication, backup, key rotation, and failure recovery correctly.

## 4. Network security

Use TLS with platform validation. Do not install permissive trust managers or hostname verifiers in production. Certificate pinning can reduce some trust risks but introduces operational failure modes during certificate rotation; only adopt it with a robust backup/rotation plan and threat model.

## 5. Deep links and exported components

Treat external intents and deep-link parameters as untrusted. Validate schemes, hosts, paths, identifiers, and authorization. Do not rely on an obscure URL or hidden UI as an access-control mechanism.

## 6. Interview questions

- Where should a mobile app store refresh credentials?
- What does Android Keystore protect and what does it not protect?
- Is certificate pinning always safer?
- Why must authorization be enforced on the backend?
- How do you secure a deep link that triggers a payment or account change?

## References
- [Android security best practices](https://developer.android.com/privacy-and-security/security-best-practices)
- [Android Keystore system](https://developer.android.com/privacy-and-security/keystore)
- [Network security configuration](https://developer.android.com/privacy-and-security/security-config)
- [OWASP MASVS](https://mas.owasp.org/MASVS/)
