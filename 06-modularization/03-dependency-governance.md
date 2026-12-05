# Dependency Governance & Module Boundaries

## 1. Make architecture enforceable

Documenting dependency direction is not enough. Enforce allowed dependencies through Gradle convention plugins, dependency analysis, architecture tests, or build validation. Keep rules close to module ownership and make violations actionable.

## 2. Public API discipline

A module's public API should be intentionally small. Prefer implementation dependencies and expose types only when downstream modules need them. Avoid leaking internal database entities, Retrofit DTOs, or feature implementation types.

## 3. Dependency graph review

~~~mermaid
flowchart TD
    A[Module dependency declaration] --> B[Architecture rule check]
    B --> C{Allowed edge?}
    C -->|Yes| D[Compile and test]
    C -->|No| E[Fail with owner and remediation]
~~~

Review cycles, high fan-out modules, and modules that are depended on by many unrelated features. A foundational module with unstable APIs can create organization-wide migration cost.

## 4. Interview scenario

**A shared core module has become a dumping ground.** Identify unrelated ownership domains and dependency pressure. Split by stable capabilities and owners, not by arbitrary file count. Introduce boundaries incrementally, preserve API compatibility, and measure compile fan-out and change lead time.

## Governance checklist

- Allowed dependency graph documented.
- Public API versus implementation use reviewed.
- Cycles rejected.
- Dependency versions centralized and reviewed.
- Module owners named.
- API changes reviewed by consumers.
- Build graph performance measured.
