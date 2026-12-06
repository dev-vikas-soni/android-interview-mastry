# Modularization — Interview Scenarios

## 1. Build time increased after splitting modules

Do not assume more modules always means faster builds. Separate configuration time, task graph calculation, compile fan-out, annotation/code generation, resource processing, and cacheability. Compare clean and incremental builds before/after. Inspect high-fanout API dependencies and remove accidental transitive exposure. A smaller graph is not automatically better if it destroys ownership boundaries.

**Follow-ups:** Which metric matters to developers? How would you prove cache misses are caused by module boundaries? What would you revert first?

## 2. Feature modules depend on each other

Identify whether the dependency is navigation, shared domain policy, shared UI, or data access. Replace direct implementation coupling with a stable contract or app-level navigation composition. Avoid a central module that becomes a dumping ground. If two features share only a small type, duplication may be cheaper than a new dependency.

## 3. Two teams need the same business rule

Determine whether the rule is genuinely identical and expected to evolve together, or only superficially similar. Shared ownership needs an API owner, compatibility policy, roadmap, tests, and adoption support. A shared module without an accountable team becomes a coordination bottleneck.

## 4. Monolith migration

Choose a vertical slice with bounded API and low migration risk. Add dependency rules, move code without changing behavior, validate parity, and migrate callers incrementally. Preserve rollback and release cadence. Track build speed, defect rate, and lead time; module count is not the outcome.

## 5. A shared core module becomes a bottleneck

Inspect ownership, release cadence, dependency fan-in, and whether unrelated capabilities were grouped together. Split by cohesive capability only when it reduces change coupling. Define API stability and deprecation so consumers are not forced into synchronized releases unnecessarily.

## 6. Product variants and white-label apps

Clarify which differences are branding/configuration versus behavioral forks. Use build variants or composition points for legitimate product differences, but avoid a forest of flags that makes every module compile every combination. Test supported variant matrix and define ownership of shared versus customer-specific behavior.

## 7. Evaluation rubric

Strong answers discuss customer/team problem, dependency direction, compile fan-out, API stability, build graph cost, migration risk, and evidence. Weak answers prescribe one module per screen/class or claim modularization automatically improves build speed.

## 8. Staff-level practice prompt

A 60-module app has three feature dependency cycles, slow incremental builds, and unclear ownership. Draw the current graph, identify cycle causes and high-fanout modules, propose staged boundary changes, add automated rules, and define success metrics. Explain how you keep feature delivery moving during migration.

## Senior/Staff scenario answers

### “A feature module needs another feature's ViewModel. What do you do?”
I first identify the actual cross-feature contract. A feature should not depend on another feature's UI state holder. Move shared domain behavior into an appropriately owned module, expose a narrow navigation/result contract, or coordinate through the app composition layer. Avoid creating a giant common module as a dumping ground.

### “Build time got worse after modularization. What do you measure?”
Measure configuration time, task graph size, critical path, classpath changes, Kotlin/Android compilation, annotation processing, cache hits and remote cache transfer. Then inspect whether modules create unnecessary ABI/classpath invalidation or duplicate configuration. Do not assume module count itself explains the regression.

### “How do you migrate a monolith safely?”
Establish dependency and ownership maps, choose a vertical slice with a clear boundary, extract contract before implementation, and preserve behavior with characterization/contract tests. Migrate incrementally with a rollback path. Avoid a big-bang package move that changes architecture and behavior simultaneously.
