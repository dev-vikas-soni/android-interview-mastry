# Jetpack Compose — Talks and Learning Strategy

Prefer official Android Developers talks and source-backed documentation for version-sensitive behavior. Use talks to learn investigation workflows; verify exact API/compiler behavior against the current documentation and the project's dependency versions.

## Curated starting points

- [Android Developers YouTube](https://www.youtube.com/@AndroidDevelopers) — search for Compose performance, runtime, animation, accessibility, and adaptive UI sessions.
- [Android Dev Summit](https://developer.android.com/events/dev-summit) — official event sessions and technical talks.
- [Now in Android](https://github.com/android/nowinandroid) — production-oriented sample architecture and Compose usage.
- [Compose samples](https://github.com/android/compose-samples) — focused examples of Compose UI patterns.

## How to study a talk

1. Write down the problem and the measurement used.
2. Identify the exact Compose/Kotlin versions in the demonstration.
3. Reproduce the smallest relevant example.
4. Compare the explanation with official API documentation and source when necessary.
5. Record limitations and cases where the technique is inappropriate.

Avoid memorizing conference snippets as universal rules. In particular, stability inference, strong skipping, animation/navigation APIs, and Modifier.Node signatures are version-sensitive.
