# External Android Interview Article Review

This file tracks topics discovered in AB nay's public Medium profile and how we use them to improve this handbook.

**Source profile:** https://medium.com/@abhinay212  
**Series index:** https://abhinay212.medium.com/android-interview-prep-complete-index-1a07cfc24b6d

## Second source set: Stackademic 28-part series and Senior Android interview bank

**Senior bank:** [Senior Android Engineer Interview Bank — 10 Years (Kotlin)](https://medium.com/stackademic/senior-android-engineer-interview-bank-10-years-kotlin-76f0262a571a)  
**Series index:** [Android Interview Prep — Complete Index](https://abhinay212.medium.com/android-interview-prep-complete-index-1a07cfc24b6d)  
**Part 1:** [Kotlin Language Fundamentals](https://medium.com/stackademic/part-1-kotlin-language-fundamentals-16f2b0ca8b8e)

The series index advertises 452 topics across 28 parts. This pass opened Parts 2, 3, and 4 individually from the index; the public pages expose the introduction and first topic, while the rest is member-only. Parts 16–20 were also opened through profile links, and searchable excerpts were inspected for Parts 21, 24–28. Part 23 was opened and its public excerpts reviewed. Parts 5–15 and 22 still need article-by-article review. A title or search excerpt is not counted as a full review.

### Verified topic map so far

| Source | Topics visible in public page/search excerpt | Handbook mapping / action | Status |
|---|---|---|---|
| Senior Android Engineer Interview Bank | Section 1: Compose recomposition, snapshot state reads, restart scopes, stability/skipping, positional identity, side effects | 04-compose/01-state-and-recomposition.md and 04-compose/02-stability-and-performance.md already cover the mental model, state reads, skipping, keys, effect APIs, and version caveats. Compare against this bank in a later question-by-question pass. | Section outline and opening question visible; full article is member-only |
| Part 1 — Kotlin Language Fundamentals | val/var, const val, lateinit/lazy, equality, null safety, visibility, open, init, companion/object, data/sealed/value classes, strings, annotations, OOP, generics, Java primitives, parameter passing, exceptions, access modifiers | Added [Kotlin Language Fundamentals interview guide](../01-kotlin-advanced/04-language-fundamentals-interview-guide.md); deeper generics, value-class, and compiler chapters remain linked. | Public outline and substantial excerpts reviewed |
| [Part 2 — Functions, Lambdas & Scope Functions](https://blog.stackademic.com/part-2-functions-lambdas-scope-functions-4c316b7c9d54) | Inline functions and lambda lowering/allocations; title confirms functions, lambdas and scope functions, but only the opening inline-function section is publicly visible | 01-kotlin-advanced/02-inline-value-classes-and-jvm-interop.md and 03-functions-collections-and-compiler.md; added a plain-English comparison of let/run/with/apply/also | Article opened; intro and first topic inspected; remaining topics are member-only |
| [Part 3 — Coroutines: Fundamentals](https://blog.stackademic.com/part-3-coroutines-fundamentals-ddb1f8c38fb6) | Coroutine vs thread, suspension vs blocking; opening example shows ViewModel coroutine suspending without holding Main | 02-coroutines-flow/01-mental-model-and-structured-concurrency.md | Article opened; introduction and first topic inspected; remainder is member-only |
| [Part 4 — Coroutines: Scopes, Jobs & Concurrency](https://blog.stackademic.com/part-4-coroutines-scopes-jobs-concurrency-f9b0ecce0c6c) | Scope, context and Job; ownership, cancellation, concurrency and whiteboard patterns | 02-coroutines-flow/01-mental-model-and-structured-concurrency.md and 03-android-lifecycle-integration.md | Article opened; introduction and first topic inspected; remainder is member-only |
| Part 9 — Networking | Retrofit/OkHttp, interceptors, caching, uploads, serialization, SSE/WebSocket, WebRTC, TLS/network security, REST, pinning, JSON libraries | 02-coroutines-flow/, 05-architecture-system-design/, 13-security/, 18-mobile-system-design/; conduct a dedicated networking gap pass before claiming complete coverage | Search-indexed excerpt reviewed |
| Part 10 — Data Storage & Persistence | DataStore, Room/SQLite, scoped storage, Keystore/encryption, hashing vs encoding, normalization, WAL, database inspection | 05-architecture-system-design/02-offline-first-and-sync.md, 13-security/, and offline-sync labs; dedicated storage gap pass pending | Search-indexed excerpt reviewed |
| Part 14 — Intents & Navigation | Intent anatomy, explicit/implicit intents, PendingIntent mutability, App Links, Navigation Component, back stack | 03-android-internals/ and 04-compose/04-layout-effects-and-navigation.md; dedicated navigation gap pass pending | Search-indexed excerpt reviewed |
| Part 16 — Views & Layouts | Android View hierarchy and layout fundamentals; public page opened | 03-android-internals/ and 04-compose/; compare measurement/layout/drawing and interop coverage | Article title and opening outline inspected |
| Part 17 — RecyclerView | RecyclerView and list performance; public page opened | 04-compose/ and 08-performance/; compare recycling, DiffUtil, stable IDs, pools, payloads, and scroll performance | Article title and opening outline inspected |
| Part 18 — UI Components & Theming | Dialogs, Toasts, UI components, theming and accessibility; public page opened | 04-compose/ and 03-android-internals/; add current platform restrictions and accessibility follow-ups | Article title and opening outline inspected |
| Part 19 — Threading & Concurrency Fundamentals | Thread pools, Looper/Handler, synchronization, wait/notify, volatile, atomics, deadlocks/races, ThreadLocal, concurrency vs parallelism | 02-coroutines-flow/ and 03-android-internals/; cross-check pool queueing/rejection, memory visibility and lock safety | Article opened; opening topic and selected excerpts reviewed |
| Part 20 — Collections & Java Interop | Read-only vs mutable collection interfaces, backing views, Java interop and collection behavior | 01-kotlin-advanced/03-functions-collections-and-compiler.md and new Part 1 guide; compare Java platform types, mutability and collection performance | Article opened; opening topic and selected excerpts reviewed |
| Part 21 — Memory Management | Android heap/Zygote, GC reachability, leaks, bitmap/native memory, image caching, heap dumps and LeakCanary | Added [Android memory management and leak debugging](../08-performance/04-memory-management-and-leak-debugging.md) | Search-indexed article excerpt reviewed; handbook chapter added |
| Part 22 — Performance topic (exact published title still to verify) | Parts 24–25 and 27 cross-reference startup, Baseline Profiles, Android vitals, battery, and performance monitoring; the Part 22 article itself has not yet been located/read | Added [Performance investigation and startup](../08-performance/05-performance-investigation-and-startup.md) as a handbook gap-fill, not as a claim of full Part 22 review | Topic cross-references reviewed; source article pending |
| [Part 23 — Testing](https://medium.com/cross-commit/part-23-testing-de5231c52eba) | ViewModel tests, coroutine test dispatchers/virtual time, fakes vs mocks, Robolectric vs instrumented tests, Compose UI tests; public excerpt includes ViewModel/coroutine testing and Robolectric sections | Added [ViewModel, coroutine and Compose testing](../09-quality-testing/03-viewmodel-coroutine-and-compose-testing.md) | Direct article opened; publicly visible sections reviewed; not a full-text review |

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
| 22 | Performance topic (exact published title still to verify) | 08-performance/ | Startup, frame performance, Baseline Profiles, battery, Android vitals; topic cross-references only so far |
| 24 | Build, Release & Tooling | 10-build-gradle-cicd/, 03-android-internals/ | Lint, Gradle tasks, annotation processing, release pipeline, APK/AAB |
| 25 | Runtime Internals | 03-android-internals/, 08-performance/ | DEX, ART, method references, multidex, startup and runtime behavior |
| 26 | Design Patterns | 05-architecture-system-design/04-android-design-patterns.md | Builder, Factory, Singleton/DI, Adapter, Decorator, Facade, Strategy, Observer, State, Command, and Kotlin alternatives — reviewed and independently expanded |
| 27 | System Design | 18-mobile-system-design/04-image-loading-library.md | Image request pipeline, memory/disk cache, cache keys, decode sizing, target reuse, cancellation, lifecycle, testing, metrics — reviewed and independently expanded |
| 28 | RxJava | 02-coroutines-flow/06-rxjava-for-android-engineers.md | Observable types, subscribeOn/observeOn, operators, backpressure, Disposable, errors, and Flow/coroutine migration — reviewed and independently expanded |

Parts 2–8, 11–13, 15, and 22 still need individual article retrieval and inspection. Part 23 has been opened; only publicly visible excerpts were reviewed, not the full article. Parts 16–20 have been opened through profile links; selected openings and excerpts were reviewed, not every question in full. Parts 21 and 24–28 have searchable outlines or excerpts. Do not treat a search result as a complete article read.

## Other discovered posts

The public profile also groups posts under #Libraries, #firebase, #Debugging, #performance, #CodingGuidelines, #AndroidVersions, #Testing, #AndroidSecurity, #Deployment, #Jetpack Components, #DI, #Coroutines, #Kotlin, #Compose, and #RealWorldProjects. The profile list shows 29 stories in #AllInOneAndroidInterview and additional category lists. Its text view shows list counts and image thumbnails rather than every article title, so this is not yet a complete article inventory. The following individual standalone posts have been located and are now part of the review queue:

| Article | Visible topic | Handbook action |
|---|---|---|
| [The R8 interaction is the Android-specific killer](https://abhinay212.medium.com/the-r8-interaction-is-the-android-specific-killer-b6b318843ae3) | Reflection names can be removed or renamed by R8; keep rules and release-only failures | Map to 03-android-internals/05-runtime-dex-apk-aab.md and 13-security; verify examples and add a production debugging checklist |
| [Static nested vs inner class is the Android-relevant one](https://abhinay212.medium.com/static-nested-vs-inner-class-is-the-android-relevant-one-08725a439e35) | Inner classes hold the outer instance; Activity leak risk | Added as a section in 08-performance/04-memory-management-and-leak-debugging.md |
| [Serialization & deserialization](https://abhinay212.medium.com/serialization-deserialization-0c90b58ed280) | Object graphs become portable bytes/text; Parcelable, Serializable and generated serializers | Map to 01-kotlin-advanced and 03-android-internals; add IPC/versioning trade-offs where missing |
| [Public inline functions can’t access private members](https://abhinay212.medium.com/public-inline-functions-cant-access-private-members-1af19309ec30) | Inline body is copied into external callers; @PublishedApi internal escape hatch | Map to 01-kotlin-advanced/02-inline-value-classes-and-jvm-interop.md; verify public API example |
| [Inline exists to eliminate lambda allocation](https://abhinay212.medium.com/inline-exists-to-eliminate-lambda-allocation-8c4b4ade00cf) | Lambda object allocation and inlining | Map to 01-kotlin-advanced/02-inline-value-classes-and-jvm-interop.md; benchmark and explain limits |
| [Is it possible to force Garbage Collection in Android?](https://abhinay212.medium.com/is-it-possible-to-force-the-garbage-collection-in-android-9227d4029042) | System.gc is a request, not a guarantee | Covered in 08-performance/04-memory-management-and-leak-debugging.md |
| [Android Binder Transaction Size — 1 MB Limit You Should Know](https://abhinay212.medium.com/%EF%B8%8F-android-binder-transaction-size-1-mb-limit-you-should-know-d0886f3acf30) | Binder transaction limits and oversized Bundle/Intent payloads | Map to 03-android-internals and 18-mobile-system-design; verify current limit semantics and safer payload handoff |

Also found the pinned [Clean Architecture in Android: The Complete Interview Guide](https://medium.com/codetodeploy/clean-architecture-in-android-the-complete-interview-guide-35c5e1821d03). Its direct URL is now verified; map its boundaries, dependency direction, use cases, repository role, testing, and trade-offs to 05-architecture-system-design/. Also found a standalone [Android OTT video streaming interview guide](https://abhinay212.medium.com/android-ott-video-streaming-interview-guide-questions-answers-real-implementation-a60a1562d86e), [Kotlin Flow and parallel execution guide](https://medium.com/codetodeploy/android-interview-mastery-15-essential-questions-about-kotlin-flow-and-parallel-execution-32eab8ca3555), and [APK vs AAB guide](https://medium.com/codetodeploy/android-developer-interview-gold-mastering-apk-vs-aab-questions-that-actually-matter-5daf65a8689e). These are mapped above; individual subtopic review remains in progress.

The following three series articles have been opened and their visible topic outlines reviewed in this pass: [Part 26 — Design Patterns](https://abhinay212.medium.com/part-26-design-patterns-ace30c06a007), [Part 27 — System Design](https://abhinay212.medium.com/part-27-system-design-582130163148), and [Part 28 — RxJava](https://abhinay212.medium.com/part-28-rxjava-74630556773b). Their concepts have been independently rewritten in the linked handbook chapters. The publicly visible page excerpts are not the full article text, so this review is limited to the accessible outline and examples.

| Article | Topics to extract | Handbook destination |
|---|---|---|
| [Clean Architecture in Android: The Complete Interview Guide](https://medium.com/codetodeploy/clean-architecture-in-android-the-complete-interview-guide-35c5e1821d03) | Boundaries, dependency direction, use cases, repository role, testing and trade-offs | 05-architecture-system-design/ |
| [Cracking Android Interviews: The Questions That Actually Matter](https://medium.com/codetodeploy/cracking-android-interviews-the-questions-that-actually-matter-with-real-answers-9a29a66cd878) | Practical question selection and interview answer structure | All topic question sections |
| [Android Interview Mastery: Kotlin Flow and Parallel Execution](https://medium.com/codetodeploy/android-interview-mastery-15-essential-questions-about-kotlin-flow-and-parallel-execution-32eab8ca3555) | Flow, concurrency, parallel work, cancellation and ordering | 02-coroutines-flow/ |
| [APK vs AAB interview guide](https://medium.com/codetodeploy/android-developer-interview-gold-mastering-apk-vs-aab-questions-that-actually-matter-5daf65a8689e) | Installable package vs publishing format, device splits, delivery | 03-android-internals/05-runtime-dex-apk-aab.md |
| [StateFlow vs SharedFlow: The Complete Interview Guide Every Android Developer Needs](https://abhinay212.medium.com/) | State vs events, replay, buffering, collector lifecycle | 02-coroutines-flow/02-flow-semantics.md |
| [Kotlin collections: Java vs Kotlin](https://medium.com/codetodeploy/the-android-interview-that-changed-my-perspective-collections-in-java-vs-kotlin-d1b48d4328e7) | Read-only vs mutable interfaces, Java interop, equality and collection behavior | 01-kotlin-advanced/03-functions-collections-and-compiler.md |
| [Room Database with Kotlin Flow](https://abhinay212.medium.com/room-database-with-kotlin-flow-9a9777c3f1a7) | Observable DAO queries, state conversion, local source of truth | 05-architecture-system-design/02-offline-first-and-sync.md |
| [Android OTT Video Streaming Interview Guide](https://abhinay212.medium.com/android-ott-video-streaming-interview-guide-questions-answers-real-implementation-a60a1562d86e) | Media3/ExoPlayer, HLS/DASH, adaptive bitrate, DRM, downloads, playback lifecycle | 18-mobile-system-design/ and a future media chapter |
| [What Does This Print? 70+ Android Interview Puzzles](https://abhinay212.medium.com/what-does-this-print-70-android-interview-puzzles-coroutines-flow-kotlin-compose-19f7f1c81bee) | Output prediction across coroutine scheduling, Flow, Kotlin quirks and Compose | 17-coding-practice/ and topic-specific scenario chapters |

## Initial gaps identified

- [x] Add a plain-English Android runtime and packaging chapter covering DEX, ART, 64K method references, multidex, APK/AAB, D8/R8, desugaring, and release-only failures.
- [x] Add a practical memory-management and leak-debugging chapter covering GC reachability, Activity/Fragment retention, inner classes, bitmap sizing, heap dumps, and allocation churn.
- [ ] Add focused output-prediction exercises from the author's 70+ puzzle article; trace scheduling rather than memorising output.
- [x] Add a plain-English performance investigation chapter covering startup, Baseline Profiles, frame budgets, jank, battery, and production metrics. This fills a handbook gap; it does not count as a review of Part 22.
- [ ] Review R8/reflection, Kotlin inline visibility, serialization/IPC, Binder payload-size, and collection/Java interop standalone posts against existing chapters.
- [ ] Review the full Part 23 Testing article once its individual page can be retrieved; the profile currently confirms only its title.
- [ ] Review Part 22 itself; its performance topics are visible only through cross-references in other articles.
- [ ] Add output-prediction drills with exact traces, including cases where scheduling or Compose behavior depends on assumptions.
- [x] Add an RxJava-to-Flow comparison with disposal/cancellation and scheduler/dispatcher differences.
- [x] Add a design-pattern chapter focused on Android examples and when Kotlin language features make a pattern unnecessary.
- [x] Add an image-loading library system-design case with cache, decode, lifecycle, cancellation, and metrics.
- [x] Add an OTT video streaming design covering HLS/DASH, adaptive bitrate, Media3, DRM, offline downloads, lifecycle, and playback metrics.
- [ ] Audit every discovered standalone article and all remaining series parts, then map each question to an existing chapter or a genuinely new one.
- [x] Add a Kotlin language-fundamentals chapter for the Part 1 topic set.
- [ ] Complete Parts 2–28 one by one; Parts 2–4 are now individually opened but only their public introductions/first topics were accessible. Do not treat this as a full article review.
- [ ] Complete title-by-title review of every story in the profile's category lists (#Libraries, #firebase, #Debugging, #performance, #CodingGuidelines, #AndroidVersions, #Testing, #AndroidSecurity, #Deployment, #DI, #Coroutines, #Kotlin, #Compose, #Jetpack Components, and #RealWorldProjects).
- [ ] Extract the complete Senior Android Engineer Interview Bank question list if full article access is available; current public page only exposes its opening Compose section.

## Quality rules for enrichment

- Keep the existing plain-English standard in WRITING_STYLE.md.
- Prefer official Kotlin, Android, Gradle, and library documentation for behavior and current API details.
- Treat article examples as prompts to verify, not specifications.
- Explain why an answer is correct, not just what to memorise.
- Add realistic follow-ups, failure cases, tests, and spoken interview answers.
- Avoid duplicating an existing explanation; add a cross-link or a focused question instead.
- Keep a review checklist so the handbook never claims an article/topic was audited before it was actually reviewed.


### Latest review update — Part 23

Opened [Part 23 — Testing](https://medium.com/cross-commit/part-23-testing-de5231c52eba). The publicly visible excerpt confirms a ViewModel test setup using InstantTaskExecutorRule and a test Main dispatcher, and includes sections on Robolectric versus instrumented tests. The excerpt is not the full article, so the status is limited to the visible sections.

Added [09-quality-testing/03-viewmodel-coroutine-and-compose-testing.md](../09-quality-testing/03-viewmodel-coroutine-and-compose-testing.md). The new chapter explains ViewModel tests with fakes, replacing Dispatchers.Main, virtual time with kotlinx-coroutines-test, collecting hot Flows, fakes versus mocks, Robolectric versus device tests, Compose UI tests, common flaky-test causes, and interview answers. It is original handbook material, not a reproduction of the source article.


### Latest review update — Flow output-prediction article

Reviewed the publicly indexed [What Does This Print? 70+ Android Interview Puzzles](https://abhinay212.medium.com/what-does-this-print-70-android-interview-puzzles-coroutines-flow-kotlin-compose-19f7f1c81bee), including its Flow examples on cold collection, sequential operator execution, buffer/conflate, collectLatest, StateFlow conflation, SharedFlow replay, flowOn, and catch exception direction. This is a searchable public excerpt, not a claim that all 70+ puzzles or the complete article were read.

Added [Kotlin Flow output-prediction drills](../02-coroutines-flow/07-flow-output-prediction.md), with original exercises and step-by-step traces. The chapter deliberately calls out timing-dependent behavior and distinguishes conflate from collectLatest. It is linked from the Coroutines & Flow index.

Part 5 — Kotlin Flow remains unverified as an individual source page. The existing handbook Flow semantics chapter plus the new drills cover the confirmed Flow topic area, but this does not count as reading Part 5.
