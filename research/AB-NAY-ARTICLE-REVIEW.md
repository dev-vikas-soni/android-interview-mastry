# External Android Interview Article Review

This file tracks topics discovered in AB nay's public Medium profile and how we use them to improve this handbook.

**Source profile:** https://medium.com/@abhinay212  
**Series index:** https://abhinay212.medium.com/android-interview-prep-complete-index-1a07cfc24b6d

## Second source set: Stackademic 28-part series and Senior Android interview bank

**Senior bank:** [Senior Android Engineer Interview Bank — 10 Years (Kotlin)](https://medium.com/stackademic/senior-android-engineer-interview-bank-10-years-kotlin-76f0262a571a)  
**Series index:** [Android Interview Prep — Complete Index](https://abhinay212.medium.com/android-interview-prep-complete-index-1a07cfc24b6d)  
**Part 1:** [Kotlin Language Fundamentals](https://medium.com/stackademic/part-1-kotlin-language-fundamentals-16f2b0ca8b8e)

The index states that the series has 452 topics across 28 parts. The public index response currently exposes working links and titles for Parts 1–4, then truncates after the Part 5 heading. Search indexing independently exposes selected later articles, including Parts 9, 10, 14, 19, and 21. I will not invent the missing titles or mark the 28-part series fully reviewed until each individual article can be found and inspected.

### Verified topic map so far

| Source | Topics visible in public page/search excerpt | Handbook mapping / action | Status |
|---|---|---|---|
| Senior Android Engineer Interview Bank | Section 1: Compose recomposition, snapshot state reads, restart scopes, stability/skipping, positional identity, side effects | 04-compose/01-state-and-recomposition.md and 04-compose/02-stability-and-performance.md already cover the mental model, state reads, skipping, keys, effect APIs, and version caveats. Compare against this bank in a later question-by-question pass. | Section outline and opening question visible; full article is member-only |
| Part 1 — Kotlin Language Fundamentals | val/var, const val, lateinit/lazy, equality, null safety, visibility, open, init, companion/object, data/sealed/value classes, strings, annotations, OOP, generics, Java primitives, parameter passing, exceptions, access modifiers | Added [Kotlin Language Fundamentals interview guide](../01-kotlin-advanced/04-language-fundamentals-interview-guide.md); deeper generics, value-class, and compiler chapters remain linked. | Public outline and substantial excerpts reviewed |
| Part 2 — Functions, Lambdas & Scope Functions | Inline functions and lambda lowering/allocations; article continues beyond the visible excerpt | 01-kotlin-advanced/02-inline-value-classes-and-jvm-interop.md and 03-functions-collections-and-compiler.md | Opening outline/example inspected; full topic inventory pending |
| Part 3 — Coroutines: Fundamentals | Title and series position confirmed | 02-coroutines-flow/ | Title confirmed; full article not yet reviewed |
| Part 4 — Coroutines: Scopes, Jobs & Concurrency | Title and series position confirmed | 02-coroutines-flow/ | Title confirmed; full article not yet reviewed |
| Part 9 — Networking | Retrofit/OkHttp, interceptors, caching, uploads, serialization, SSE/WebSocket, WebRTC, TLS/network security, REST, pinning, JSON libraries | 02-coroutines-flow/, 05-architecture-system-design/, 13-security/, 18-mobile-system-design/; conduct a dedicated networking gap pass before claiming complete coverage | Search-indexed excerpt reviewed |
| Part 10 — Data Storage & Persistence | DataStore, Room/SQLite, scoped storage, Keystore/encryption, hashing vs encoding, normalization, WAL, database inspection | 05-architecture-system-design/02-offline-first-and-sync.md, 13-security/, and offline-sync labs; dedicated storage gap pass pending | Search-indexed excerpt reviewed |
| Part 14 — Intents & Navigation | Intent anatomy, explicit/implicit intents, PendingIntent mutability, App Links, Navigation Component, back stack | 03-android-internals/ and 04-compose/04-layout-effects-and-navigation.md; dedicated navigation gap pass pending | Search-indexed excerpt reviewed |
| Part 19 — Threading & Concurrency Fundamentals | Thread pools, Looper/Handler, synchronization, wait/notify, volatile, atomics, deadlocks/races, ThreadLocal, concurrency vs parallelism | 02-coroutines-flow/ and 03-android-internals/; add missing JVM thread primitives and diagnostics where needed | Search-indexed excerpt reviewed |
| Part 21 — Memory Management | Android heap/Zygote, GC reachability, leaks, bitmap/native memory, image caching, heap dumps and LeakCanary | 08-performance/, 03-android-internals/, and 19-production-debugging/; verify detailed coverage and add gaps | Search-indexed excerpt reviewed |

### Review limits

Medium marks the senior bank as a member-only story. The publicly visible page exposes the opening Compose question and a short excerpt, not the complete question bank. The series index is also only partially exposed in the current public page extraction. Search excerpts are useful for topic discovery, but are not equivalent to reading every full article. Continue the 28-part audit using individually discoverable public pages and record the evidence per part.

## How we use these articles

The articles are a discovery checklist for interview topics and question styles. This handbook does not copy their explanations or assume every claim is correct. Each topic is rewritten in original plain English, checked against platform/language documentation where behavior is version-sensitive, and expanded with practical examples, trade-offs, tests, and debugging guidance.

The author describes the main series as 452 topics across 28 parts. The public profile's AllInOneAndroidInterview list currently shows 29 stories, with additional category lists for libraries, debugging, performance, coding guidelines, Android versions, testing, security, deployment, and Jetpack components. The list page exposes category counts and story thumbnails, but not a stable, complete title/link inventory in its text. This inventory is therefore a working review log, not a claim that every post has already been read.

## Main 28-part series — review map

The series index explicitly identifies these early parts:

| Part | Published topic label visible in index | Handbook destination |
|---|---|---|
| 1 | Kotlin Language Fundamentals | 01-kotlin-advanced/ |
| 2 | Functions, Lambdas & Scope Functions | 01-kotlin-advanced/ |
| 3 | Coroutines: Fundamentals | 02-coroutines-flow/ |
| 4 | Coroutines: Scopes, Jobs & Concurrency | 02-coroutines-flow/ |
| 5 | Kotlin Flow | 02-coroutines-flow/ |

Later parts found through the author's profile and indexed articles:

| Part | Topic | Handbook destination | Review focus |
|---|---|---|---|
| 23 | Testing | 09-quality-testing/, 04-compose/ | Unit vs UI vs integration tests, coroutine/Flow testing, test doubles, reliability |
| 24 | Build, Release & Tooling | 10-build-gradle-cicd/, 03-android-internals/ | Lint, Gradle tasks, annotation processing, release pipeline, APK/AAB |
| 25 | Runtime Internals | 03-android-internals/, 08-performance/ | DEX, ART, method references, multidex, startup and runtime behavior |
| 26 | Design Patterns | 05-architecture-system-design/04-android-design-patterns.md | Builder, Factory, Singleton/DI, Adapter, Decorator, Facade, Strategy, Observer, State, Command, and Kotlin alternatives — reviewed and independently expanded |
| 27 | System Design | 18-mobile-system-design/04-image-loading-library.md | Image request pipeline, memory/disk cache, cache keys, decode sizing, target reuse, cancellation, lifecycle, testing, metrics — reviewed and independently expanded |
| 28 | RxJava | 02-coroutines-flow/06-rxjava-for-android-engineers.md | Observable types, subscribeOn/observeOn, operators, backpressure, Disposable, errors, and Flow/coroutine migration — reviewed and independently expanded |

Parts 6–22 still need to be checked against the series index/profile as their article pages become discoverable. Do not infer their titles from numbering. Parts 26–28 have now been opened and their topic outlines reviewed; this does not mean every sub-question in the full articles has been exhaustively audited.

## Other discovered posts

The public profile also groups posts under #Libraries, #firebase, #Debugging, #performance, #CodingGuidelines, #AndroidVersions, #Testing, #AndroidSecurity, #Deployment, and #Jetpack Components. These categories are now included in the audit scope. Their individual stories still need title-by-title discovery and review; the category count alone is not treated as evidence that a topic has been covered.

The following three series articles have been opened and their visible topic outlines reviewed in this pass: [Part 26 — Design Patterns](https://abhinay212.medium.com/part-26-design-patterns-ace30c06a007), [Part 27 — System Design](https://abhinay212.medium.com/part-27-system-design-582130163148), and [Part 28 — RxJava](https://abhinay212.medium.com/part-28-rxjava-74630556773b). Their concepts have been independently rewritten in the linked handbook chapters. The publicly visible page excerpts are not the full article text, so this review is limited to the accessible outline and examples.

| Article | Topics to extract | Handbook destination |
|---|---|---|
| [Clean Architecture in Android: The Complete Interview Guide](https://medium.com/codetodeploy/the-complete-interview-guide-35c5e1821d03) | Boundaries, dependency direction, use cases, repository role, testing and trade-offs | 05-architecture-system-design/ |
| [Cracking Android Interviews: The Questions That Actually Matter](https://medium.com/codetodeploy/cracking-android-interviews-the-questions-that-actually-matter-with-real-answers-9a29a66cd878) | Practical question selection and interview answer structure | All topic question sections |
| [Android Interview Mastery: Kotlin Flow and Parallel Execution](https://medium.com/codetodeploy/android-interview-mastery-15-essential-questions-about-kotlin-flow-and-parallel-execution-32eab8ca3555) | Flow, concurrency, parallel work, cancellation and ordering | 02-coroutines-flow/ |
| [APK vs AAB interview guide](https://medium.com/codetodeploy/android-developer-interview-gold-mastering-apk-vs-aab-questions-that-actually-matter-5daf65a8689e) | Installable package vs publishing format, device splits, delivery | 03-android-internals/05-runtime-dex-apk-aab.md |
| [StateFlow vs SharedFlow](https://abhinay212.medium.com/) | State vs events, replay, buffering, collector lifecycle | 02-coroutines-flow/02-flow-semantics.md |
| [Kotlin collections: Java vs Kotlin](https://medium.com/codetodeploy/the-android-interview-that-changed-my-perspective-collections-in-java-vs-kotlin-d1b48d4328e7) | Read-only vs mutable interfaces, Java interop, equality and collection behavior | 01-kotlin-advanced/03-functions-collections-and-compiler.md |
| [Room Database with Kotlin Flow](https://abhinay212.medium.com/room-database-with-kotlin-flow-9a9777c3f1a7) | Observable DAO queries, state conversion, local source of truth | 05-architecture-system-design/02-offline-first-and-sync.md |
| [Android OTT Video Streaming Interview Guide](https://abhinay212.medium.com/android-ott-video-streaming-interview-guide-questions-answers-real-implementation-a60a1562d86e) | Media3/ExoPlayer, HLS/DASH, adaptive bitrate, DRM, downloads, playback lifecycle | 18-mobile-system-design/ and a future media chapter |
| [What Does This Print? 70+ Android Interview Puzzles](https://abhinay212.medium.com/what-does-this-print-70-android-interview-puzzles-coroutines-flow-kotlin-compose-19f7f1c81bee) | Output prediction across coroutine scheduling, Flow, Kotlin quirks and Compose | 17-coding-practice/ and topic-specific scenario chapters |

## Initial gaps identified

- [x] Add a plain-English Android runtime and packaging chapter covering DEX, ART, 64K method references, multidex, APK/AAB, D8/R8, desugaring, and release-only failures.
- [ ] Add output-prediction drills with exact traces, including cases where scheduling or Compose behavior depends on assumptions.
- [x] Add an RxJava-to-Flow comparison with disposal/cancellation and scheduler/dispatcher differences.
- [x] Add a design-pattern chapter focused on Android examples and when Kotlin language features make a pattern unnecessary.
- [x] Add an image-loading library system-design case with cache, decode, lifecycle, cancellation, and metrics.
- [x] Add an OTT video streaming design covering HLS/DASH, adaptive bitrate, Media3, DRM, offline downloads, lifecycle, and playback metrics.
- [ ] Audit every discovered standalone article and all remaining series parts, then map each question to an existing chapter or a genuinely new one.
- [x] Add a Kotlin language-fundamentals chapter for the Part 1 topic set.
- [ ] Complete Parts 2–28 one by one; do not treat title discovery or search snippets as a full article review.
- [ ] Extract the complete Senior Android Engineer Interview Bank question list if full article access is available; current public page only exposes its opening Compose section.

## Quality rules for enrichment

- Keep the existing plain-English standard in WRITING_STYLE.md.
- Prefer official Kotlin, Android, Gradle, and library documentation for behavior and current API details.
- Treat article examples as prompts to verify, not specifications.
- Explain why an answer is correct, not just what to memorise.
- Add realistic follow-ups, failure cases, tests, and spoken interview answers.
- Avoid duplicating an existing explanation; add a cross-link or a focused question instead.
- Keep a review checklist so the handbook never claims an article/topic was audited before it was actually reviewed.
