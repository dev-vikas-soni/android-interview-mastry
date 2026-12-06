# Mobile Threat Modeling

## 1. Start with assets, actors, and trust boundaries

Identify assets, actors, entry points, trust boundaries, attacker capabilities, and business impact. Typical assets include session/refresh tokens, personal data, payment intents, local databases, device-bound keys, proprietary content, and privileged backend operations.

```mermaid
flowchart LR
 U[User and device] --> APP[Mobile application]
 APP --> OS[Operating system APIs]
 APP --> NET[Network boundary]
 NET --> API[Backend services]
 APP --> SDK[Third-party SDKs]
 SDK --> NET
```

Assume the client can be inspected, instrumented, and modified by a determined attacker. Obfuscation and root/jailbreak detection may raise effort but do not create a trusted execution environment. Client-side checks improve UX; server-side authorization protects assets.

## 2. Threat modeling method

Use STRIDE where useful: spoofing, tampering, repudiation, information disclosure, denial of service, and elevation of privilege. For each threat, record asset, entry point, preconditions, impact, likelihood, mitigation, residual risk, and owner. Prioritize realistic attack paths rather than generating an unranked checklist.

Ask:
- What happens if an attacker controls the device?
- Can exported components or deep links invoke privileged behavior?
- Can one tenant access another tenant's cached or retrieved data?
- What sensitive values appear in logs, backups, clipboard, screenshots, or crash reports?
- What can a compromised third-party SDK access?
- Can replay or duplicate requests cause financial/business harm?

## 3. Mobile attack surface

Review exported Activities/Services/Receivers/Providers, intent filters, deep links, WebView JavaScript bridges, file providers, content URIs, backup rules, notifications, clipboard, screenshots, local storage, network stack, and third-party SDKs. Validate caller identity and resource authorization; obscurity of a route is not access control.

## 4. Controls and limitations

- Use Keystore-backed cryptographic keys where appropriate.
- Minimize sensitive data stored locally and define backup policy.
- Use TLS and platform trust validation; never disable hostname/certificate checks.
- Enforce authorization and business invariants on backend.
- Validate deep links, intents, exported components, and WebView bridges.
- Redact secrets and personal data from logs/analytics/crash breadcrumbs.
- Pin and scan dependencies; review SDK permissions and data collection.
- Define session expiry, revocation, logout, and account-switch cleanup.

Keystore protects key material under platform capabilities; it does not make a compromised app trustworthy or automatically encrypt all app data. Certificate pinning is not universally safer: it creates rotation and outage risk and needs backup pins and operational ownership.

## 5. LLM/agent threat model

Treat prompts, retrieved documents, model output, and tool arguments as untrusted. Threats include prompt injection, data exfiltration, unauthorized tool invocation, cross-tenant retrieval, unsafe rendering, excessive resource use, and model-generated identifiers. Keep authorization deterministic and server-side.

## 6. Risk prioritization

Rank by impact, exploitability, exposure, data sensitivity, and compensating controls. A theoretical issue with no reachable path may be lower priority than a simple exported component exposing a sensitive action. Record accepted risk, owner, and expiry; reassess after architecture or threat changes.

## 7. Interview questions and answer signals

- **Is a mobile app a trusted client?** No; assume reverse engineering and request tampering are possible.
- **What does obfuscation solve?** Raises reverse-engineering cost, not authorization or secret protection.
- **Why validate deep links?** External input can invoke routes with malformed or unauthorized identifiers.
- **Is pinning always required?** No; threat model and rotation/availability costs matter.
- **How assess third-party SDK risk?** Permissions, data collection, network endpoints, update policy, provenance, and runtime access.

## 8. Practice lab

Threat-model a mobile banking-like account screen without implementing financial operations. Draw trust boundaries, enumerate assets and entry points, model deep-link and compromised-client attacks, and map each threat to a test/control. Include residual risk and owner.

## References
- [OWASP MASVS](https://mas.owasp.org/MASVS/)
- [OWASP MASTG](https://mas.owasp.org/MASTG/)
- [Android security best practices](https://developer.android.com/privacy-and-security/security-best-practices)

## Senior-level threat-model answers

### “How do you start a mobile threat model?”
Identify assets, actors, trust boundaries, entry points, data flows and abuse cases. Include a rooted/jailbroken or instrumented client, malicious app, compromised dependency, hostile network, stolen device and backend credential compromise. Rank risks by likelihood and impact, then assign mitigations and owners.

### “Can obfuscation protect a secret embedded in the APK?”
No. Obfuscation raises reverse-engineering effort but does not make client-held secrets confidential. Keep service credentials and authorization policy server-side. Assume attackers can inspect app resources, runtime memory and network behavior.

### “How do you prioritize findings?”
Prioritize exploitability, affected data/actions, privilege required, scale and business impact. A threat model is a living decision record; update it when new SDKs, permissions, deep links, payment flows or data sharing boundaries are introduced.
