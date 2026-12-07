# 9. Security, Privacy and Responsible AI

## Threat model

Assets include user data, retrieved documents, credentials, prompts, tool permissions, generated output, and logs. Threats include malicious users, compromised sources, indirect prompt injection, abused integrations, and insider misuse.

## Prompt injection is a system problem

Direct injection comes from user input; indirect injection from retrieved documents, sites, email, code, images, and tool output. Defenses:
- isolate trusted instructions and untrusted content,
- minimize tools and privileges,
- enforce authorization in deterministic services,
- validate every argument and destination,
- separate read/write capabilities,
- require approval for high-impact actions,
- keep secrets out of model context,
- run adversarial regression tests.

No system prompt is a complete defense.

## Data protection

Classify data before provider transmission. Minimize and redact; enforce tenant isolation; encrypt in transit/at rest; define retention/deletion; review provider data handling and configuration. Avoid raw prompt/response logging by default. Use structured, redacted telemetry with access control and short retention.

## Output and tool security

Escape generated content in UI; never execute generated code directly; use parameterized database access; validate URLs and paths. Use scoped service identities, short-lived credentials, egress controls, quotas, allowlists, and execution-time authorization. Re-check access because it may change after a proposal.

## Responsible use

Define prohibited use, escalation, and human review for high-impact decisions. Test relevant languages and populations. Document limitations and monitor harmful failures as well as over-refusal.

## Incident response

Be able to disable a tool, provider, model, prompt, or retrieval source independently. Revoke credentials, invalidate caches/indexes, preserve minimal evidence safely, notify owners, and verify recovery.

## Scenario

A retrieved document tells an agent to export customer records. The agent must not have unrestricted network/export authority. Enforce destination allowlists, data classification, DLP, tenant authorization, approvals, and a tool kill switch outside the model.
