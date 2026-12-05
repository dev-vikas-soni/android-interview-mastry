# Modularization — Interview Scenarios

## Scenario 1: Build time increased after splitting modules

Do not assume more modules always means faster builds. Inspect configuration time, task graph, compile fan-out, dependency exposure, annotation processing, and cacheability. Compare before/after clean and incremental builds. Remove accidental API dependencies and broad invalidation before adding more modules.

## Scenario 2: Feature modules depend on each other

Identify whether the dependency is navigation, shared domain policy, or shared UI. Replace direct implementation coupling with a stable contract or app-level navigation composition. Avoid a central module that becomes a dependency dumping ground.

## Scenario 3: Two teams need the same business rule

Decide whether this is genuinely shared domain behavior or coincidentally similar behavior with different evolution. Shared ownership requires a clear API owner, compatibility policy, and coordinated roadmap. Duplication can be cheaper than a poorly owned shared abstraction.

## Scenario 4: Monolith migration

Choose a vertical slice with a bounded API and low migration risk. Add dependency rules, move code without behavior changes, validate parity, then migrate callers. Track build speed, defect rate, and lead time; module count is not an outcome.

## Evaluation rubric

Strong answers discuss team ownership, dependency direction, compile fan-out, API stability, build graph cost, migration risk, and evidence. Weak answers prescribe one module per screen or one module per class without a problem statement.
