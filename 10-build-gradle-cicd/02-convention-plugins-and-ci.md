# Convention Plugins & CI Engineering

## 1. Why convention plugins

Convention plugins encode build policy once: Kotlin/compiler settings, Android defaults, test conventions, publishing, lint, and quality checks. They reduce drift and give the organization one place to evolve standards. They should express intentional module roles, not become a giant plugin with dozens of unrelated booleans.

For substantial build logic, an included build such as build-logic is often preferable to buildSrc because it isolates build logic and supports explicit plugin development. Keep plugin IDs and extension APIs stable enough for consuming build scripts.

## 2. Plugin architecture

- Apply only plugins needed by a module role.
- Expose typed extension properties for deliberate customization.
- Register tasks lazily and wire with Providers.
- Avoid reaching across projects to mutate other projects' tasks.
- Keep task actions isolated and declare inputs/outputs.
- Test behavior with Gradle TestKit.
- Document supported Gradle, AGP, Kotlin, and JDK versions.

Use convention plugins for shared policy and binary plugins for reusable tasks/integrations with meaningful lifecycle. Avoid a plugin for a few lines of configuration that have no expected reuse.

## 3. CI pipeline

```mermaid
flowchart TD
 A[Pull request] --> B[Toolchain and dependency verification]
 B --> C[Static checks and compilation]
 C --> D[Unit tests]
 D --> E[Integration / contract tests]
 E --> F[Artifact and consumer validation]
 F --> G[Reports and merge gate]
 G --> H[Protected release workflow]
 H --> I[Staged rollout and monitoring]
```

Run cheap deterministic checks early. Parallelize independent work, but avoid excessive concurrency that causes memory pressure or cache contention. Use affected-module analysis only when dependency tracking is reliable; retain periodic full validation.

## 4. CI trust boundaries

Remote caches and build artifacts are supply-chain inputs. Do not let untrusted pull requests publish cache entries consumed by privileged release jobs. Protect signing/publishing credentials with least privilege, short-lived credentials where supported, protected environments, and audit logs. Avoid printing secrets or injecting them into arbitrary build scripts.

Pin action/plugin versions and toolchains. Treat dependency repositories and build scripts as executable code. Validate artifact provenance before publishing.

## 5. Test and report quality

Publish test reports, build scans, dependency reports, and artifact metadata. Classify infrastructure failures separately from code failures. Retry only known transient infrastructure errors; repeated automatic retries can hide flakiness and waste feedback time.

## 6. Developer experience metrics

Track CI queue time, execution time, cache hit rate, flaky failure rate, PR-to-feedback latency, build failure recovery time, and percentage of changes requiring full rebuild. A faster pipeline that skips meaningful validation is not an improvement.

## 7. Interview questions and answer signals

- **Convention plugin vs copy-paste?** Centralized policy, typed extension, consistent evolution.
- **buildSrc vs included build?** Isolation and explicit build-logic boundary often favor included build at scale.
- **How protect remote cache?** Separate trust domains for untrusted PRs and privileged release workflows.
- **How optimize CI?** Profile queue/execution, parallelize independent tasks, cache safely, and preserve validation.
- **How prevent flaky retry masking?** Track retry rate, classify failures, and require ownership/expiry for quarantine.

## 8. Staff scenario

A 45-minute Android CI pipeline blocks multiple teams. Break down queue, configuration, compile, tests, packaging, and cache costs. Identify high-fanout modules and redundant validation. Propose phased changes with correctness gates and report developer feedback time before/after. Include security boundaries for remote cache and signing.

## 9. Practice lab

Create convention plugins for Android library, feature, and KMP modules. Add a TestKit fixture for each, enable configuration cache, and create CI jobs with separate untrusted PR and protected release permissions. Measure a clean and incremental pipeline.

## 10. Staff-level CI design drills

### “A convention plugin makes builds slower after adoption. How do you investigate?”
I compare configuration and execution phases before and after adoption, inspect task realization, plugin application cost, provider usage, dependency resolution and configuration-cache reuse. I check whether a broad plugin eagerly configures tasks that most modules do not need. I split opt-in capabilities, use lazy registration and typed extensions, then validate configuration-cache reuse and task outcomes. I do not remove useful validation merely to improve a headline duration.

### “How do you secure a remote build cache?”
Treat cache entries as build inputs that can influence shipped artifacts. Separate trust domains for untrusted pull requests and protected release jobs; do not let untrusted jobs write entries consumed by privileged release builds. Restrict credentials, use immutable/controlled cache namespaces, and validate provenance. A cache hit is not evidence that the artifact came from a trusted producer.

### “What is the right retry policy for CI?”
Retry only classified transient infrastructure failures, preserve the original failure and retry count, and make flaky tests visible. Never retry compilation/test assertion failures indiscriminately. Quarantined tests need an owner, reason, expiry and issue; otherwise quarantine becomes permanent silent coverage loss.
