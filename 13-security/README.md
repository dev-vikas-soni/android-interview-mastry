# Android Security & Privacy

Security starts by asking what data we need to protect, who might try to access it, and what could go wrong. A mobile client can be inspected or modified, so sensitive authorization and business rules must be enforced by trusted backend systems.

## Learning path

1. [Threat modelling for mobile apps](01-mobile-threat-modeling.md) — assets, attackers, trust boundaries, STRIDE, exported components, deep links and third-party SDKs.
2. [Authentication, storage and network security](02-authentication-storage-and-network.md) — token lifecycle, Keystore, encryption, TLS, account isolation and secure logging.
3. [Security testing and incident response](03-mobile-security-testing-and-response.md) — negative tests, account-switch tests, release validation, third-party SDK review and response to leaked data.

## Questions to practise

- Which assets are sensitive, and where are the trust boundaries?
- What can an attacker do with a modified client?
- Which checks must happen on the server?
- What does Keystore protect, and what does it not protect?
- How do you test account isolation and token refresh races?
- What data must never appear in logs or crash reports?
- How do you respond if credentials may have leaked?

Explain the control, its limitation, and the residual risk. Do not claim that obfuscation, root detection, or certificate pinning makes a mobile app fully trusted.
## Integrated practice
- [Refresh-token exposure incident](04-mobile-security-incident-case.md) — containment, credential rotation, telemetry redaction, account isolation, and negative tests.
