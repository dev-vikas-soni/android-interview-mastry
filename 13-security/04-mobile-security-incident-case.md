# Security Case Study — Refresh Token Exposure and Account Isolation

## Incident framing
A crash-report breadcrumb contains an authorization header for a subset of users. Assume the token may be exposed until evidence proves otherwise. Identify affected app versions, telemetry destinations, retention, access scope, token lifetime, and whether refresh tokens or only short-lived access tokens were captured. Preserve evidence without copying secrets into tickets or chat.

## First response
1. Declare an incident owner and restrict access to affected telemetry.
2. Stop further collection of sensitive headers by shipping/configuring redaction or disabling the offending breadcrumb.
3. Work with identity/backend owners to revoke or rotate exposed credentials according to blast radius.
4. Assess whether logs were exported, queried, or retained by third parties; follow privacy/legal escalation policy.
5. Notify affected users/regulators where required by policy and jurisdiction.
6. Verify remediation using synthetic credentials and negative tests.

Do not assume deleting a log entry removes all replicas, exports, backups, or downstream copies.

## Root-cause investigation
Trace the header from HTTP interceptor through logging, crash breadcrumbs, analytics, debug logging, and support exports. Search for all secret-bearing fields, not only the exact header name. Check whether URL query parameters, request bodies, deep links, or exception messages leak equivalent credentials.

## Durable controls
- Central redaction at the telemetry boundary, with allowlisted fields rather than denylist-only masking.
- Tests that inject sentinel secrets and assert they never appear in logs/crash events.
- Short-lived scoped tokens, rotation/revocation, and serialized refresh.
- Account-scoped local caches and pending operations; old-account work must never use new-account credentials.
- Server-side authorization for every resource/action; client role checks are UX only.
- Least-privilege telemetry access, retention limits, audit trails, and vendor review.
- Release scanning and security review for new logging/interceptor code.

## Threat-model exercise
For a deep link carrying an order ID, enumerate attacker-controlled inputs, exported component entry points, authentication state, server authorization, and cross-account access. A valid identifier is not proof of permission.

## Interview answer
"I would treat the credential as compromised until scoped. First stop further leakage and restrict telemetry, then coordinate revocation based on token type and exposure, assess downstream copies, and communicate through the incident process. The permanent fix includes allowlisted redaction, sentinel-secret tests, least-privilege telemetry and server-side authorization."

## Validation
This is an incident-response exercise, not a penetration test or review of an actual telemetry pipeline.