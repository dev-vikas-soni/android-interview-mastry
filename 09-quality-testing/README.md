# Quality, Testing & Production Confidence

This section explains how to choose the right tests and how to know whether an app is safe to release. A good test should catch a real risk and give a result that developers can trust.

## Read these chapters
- [Test strategy](01-test-strategy.md)
- [ViewModel, coroutine and Compose testing](03-viewmodel-coroutine-and-compose-testing.md) — practical fakes, test dispatchers, virtual time, hot Flow collection, Robolectric, and UI tests.
- [Release quality and monitoring](02-release-quality-and-observability.md)

## Interview questions
Which behavior belongs in a unit test, an integration test, or a UI test? How do you make tests reliable? What do you do when a test is flaky? Which checks must pass before release? How do crashes and user reports change your test plan?

Explain the risk each test covers, what it does not cover, and how you would investigate a failure.
## Integrated practice
- [Safe offline checkout release](04-quality-engineering-case-study.md) — derive tests from invariants, prove server contracts, control coroutine time, and define release gates.
