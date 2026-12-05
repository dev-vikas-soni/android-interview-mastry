# Mobile Threat Modeling

## 1. Start with assets and trust boundaries

Identify sensitive assets, actors, entry points, trust boundaries, and attacker capabilities. Common mobile assets include session tokens, personal data, payment intents, local databases, device-bound keys, and privileged backend operations.

~~~mermaid
flowchart LR
    U[User / device] --> APP[Mobile application]
    APP --> OS[Operating system APIs]
    APP --> NET[Network boundary]
    NET --> API[Backend service]
    APP --> EXT[Third-party SDKs]
    EXT --> NET
~~~

Assume the client can be inspected and modified by a determined attacker. Client-side checks improve UX but do not replace server-side authorization.

## 2. Threat categories

Use a structured method such as STRIDE where it helps: spoofing, tampering, repudiation, information disclosure, denial of service, and elevation of privilege. Map each threat to an asset and a realistic control.

## 3. Control examples

- Store cryptographic keys using Android Keystore where suitable.
- Minimize sensitive data persisted on device.
- Define backup/export behavior for sensitive storage.
- Use TLS and platform network security configuration; do not disable certificate validation.
- Enforce authorization and business rules on the server.
- Validate deep links, intents, WebView bridges, and exported components.
- Protect secrets in CI and audit dependencies.
- Redact sensitive values from logs, analytics, and crash breadcrumbs.

## 4. LLM feature threat model

Treat prompts, retrieved documents, model output, and tool arguments as untrusted. Defend against prompt injection, data exfiltration, unauthorized tool invocation, cross-tenant retrieval, unsafe output rendering, and excessive resource consumption. Tool authorization must remain deterministic and server-enforced.

## 5. Interview scenario

**A team proposes embedding a long-lived API secret in the Android app.** Explain that a distributed client cannot keep a shared secret confidential. Move privileged credentials to a backend, issue scoped short-lived user tokens, enforce authorization server-side, and use rate limits/attestation signals as defense-in-depth rather than sole trust.

## References
- [Android security best practices](https://developer.android.com/privacy-and-security/security-best-practices)
- [Android Keystore system](https://developer.android.com/privacy-and-security/keystore)
- [Network security configuration](https://developer.android.com/privacy-and-security/security-config)
- [OWASP MASVS](https://mas.owasp.org/MASVS/)
