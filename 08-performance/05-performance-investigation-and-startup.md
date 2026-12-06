# Android Performance Investigation and Startup

Performance is not about making every line of code faster. It is about finding the part that makes a real user wait, fixing that part, and proving the change helped.

This chapter gives you a repeatable way to answer performance questions in a Senior Android interview.

## 1. Start with the user-visible problem

Do not begin by saying “I would use a background thread” or “I would add caching”. First ask what the user sees.

Examples:

- The app takes too long to show the first screen.
- Scrolling drops frames.
- A button takes a long time to respond.
- The app becomes slow after staying open for a while.
- The battery drains while the app is in the background.
- Network requests finish, but the UI still updates late.

Pick a measurement that matches the problem. Startup time does not explain scrolling jank. A memory graph does not prove that a tap is responsive.

## 2. Understand startup

Android startup is commonly discussed in three forms:

- **Cold start:** the app process is not running. Android must create it and start the app.
- **Warm start:** the process exists, but the Activity must be recreated or brought back.
- **Hot start:** the existing Activity is brought to the foreground.

A cold start has more work. Android creates the process, creates the Application, creates the Activity, runs initialization, builds the first screen, and draws the first frame.

The user does not care how many classes you initialized. The user cares when the screen becomes usable.

### What to investigate

1. Measure startup on a real device or a repeatable benchmark.
2. Separate time spent before the first frame from time spent loading content after it.
3. Check Application and Activity initialization.
4. Look for disk reads, network calls, dependency graph creation, and large object creation on the main thread.
5. Move work out of startup only when it is not needed for the first screen.
6. Measure again on the same device and build type.

Do not move everything to background threads. Work needed to show the first screen still has to finish. The goal is to delay optional work, not hide required work behind a spinner.

### Baseline Profiles

A Baseline Profile tells Android which important code paths should be compiled ahead of time for a better first run.

A simple way to explain it:

- Without a profile, the runtime may need to learn which code paths are used often.
- A Baseline Profile records important journeys, such as opening the home screen or scrolling a feed.
- Android can use that information to prepare those paths earlier.
- The result can be faster startup and smoother early interactions.

A profile is not a substitute for fixing slow initialization, excessive layout work, or blocking I/O. Measure the same user journeys before and after adding it.

## 3. Investigate scrolling and jank

A screen that targets 60 frames per second has about 16.7 ms for each frame. At 90 Hz the budget is about 11.1 ms; at 120 Hz it is about 8.3 ms.

If a frame misses its deadline, the user may see a hitch.

Common causes include:

- Doing disk or network work on the main thread.
- Decoding large images while scrolling.
- Rebuilding expensive UI content unnecessarily.
- Running heavy calculations during layout or composition.
- Loading too many list items at once.
- Allocating many short-lived objects on every scroll event.

### A practical investigation

1. Reproduce the exact screen and scroll gesture.
2. Record a trace with Perfetto or Android Studio's system trace tools.
3. Check whether the main thread is busy, blocked, or waiting.
4. Check RenderThread and GPU work if the main thread is not the bottleneck.
5. Inspect image decode, list binding, layout, and allocation activity.
6. Change one cause and repeat the same trace.

For RecyclerView, check item binding, DiffUtil usage, image request cancellation, and view recycling.

For Compose, check which state reads cause recomposition, whether expensive work runs during composition, and whether stable inputs allow useful skipping. Do not treat recomposition count alone as a performance score. A recomposition can be cheap; a single expensive one can be slow.

## 4. Measure memory and allocation pressure

A growing memory graph does not always mean a leak. Some memory is cached and can be released when the system needs it.

Look for these different patterns:

- **Leak:** an object stays reachable after the app no longer needs it.
- **Allocation churn:** the app creates and discards many objects, causing extra garbage collection.
- **Large working set:** the app genuinely needs a lot of memory for the current screen.
- **Native or graphics memory:** memory use may grow outside the Java/Kotlin heap.

Use a heap dump to find objects that remain reachable and inspect their reference paths. Use allocation recording to find repeated object creation. Use LeakCanary to catch common Android lifecycle leaks.

For image-heavy screens, decode close to the displayed size. A compressed image file can be small on disk but much larger after decoding.

See [Memory management and leak debugging](04-memory-management-and-leak-debugging.md) for the full investigation workflow.

## 5. Reduce battery and background work

Battery problems often come from work that runs too often or for too long.

Examples:

- Polling a server when push or scheduled sync would work.
- Keeping a high-accuracy location request active when the screen is not using it.
- Repeatedly retrying a failed request without backoff.
- Holding a network connection open while the app is in the background.
- Scheduling many small jobs instead of batching work.

Choose the tool based on the work:

- Use WorkManager for persistent, deferrable work that the system schedules under constraints. It improves execution reliability across process death, but does not guarantee an exact start time or completion under every condition (for example, force-stop and policy restrictions).
- Use a foreground service only for work that is noticeable to the user and meets current platform rules.
- Use location updates only while the feature needs them, with the least accuracy that still works.
- Use exponential backoff with a cap and jitter for retries.

A battery-friendly design is also a more reliable design: it avoids unnecessary work and handles interruptions as normal.

## 6. Use production data, not only a developer phone

A fast flagship device does not represent every user.

Compare performance across:

- Low-memory and older devices.
- Different refresh rates and screen sizes.
- Slow and unstable networks.
- Fresh installs and returning users.
- Debug and release builds.
- Different app versions and rollout groups.

Useful signals include startup time, slow frames, frozen frames, ANR rate, crash rate, memory use, network latency, and battery-related behavior.

Use Android vitals and your crash/performance monitoring system to find real user problems. Add custom traces around important journeys such as login, search, checkout, and media playback.

Do not set a target from one run. Establish a baseline, collect enough samples, and compare like with like.

## 7. A simple performance decision process

| Symptom | First place to look | Useful evidence |
|---|---|---|
| Slow first screen | Startup initialization and main-thread work | Startup trace, time to first frame |
| Choppy list | Binding/composition, images, layout, allocations | Frame timeline, system trace |
| Slow button response | Main-thread blocking and synchronous work | Main-thread trace |
| Memory rises over time | Retained objects and allocation churn | Heap dump, allocation recording |
| Battery drains in background | Location, polling, jobs, retries, services | Battery stats, background traces |
| Slow API-driven screen | Network latency, payload size, parsing, cache | Network trace and custom timing |

## 8. Interview answer: “How would you improve a slow Android app?”

“I would first find out what feels slow to users: startup, scrolling, taps, network-driven screens, or background behavior. Then I would reproduce that journey and collect a baseline on a representative device.

For startup, I would inspect initialization and main-thread work. For jank, I would inspect frame traces and check layout, image decoding, and expensive UI work. For memory, I would separate leaks from normal caching and allocation churn. For battery, I would look for unnecessary polling, location updates, and retries.

I would fix the largest measured bottleneck first, add a regression benchmark or test where possible, and compare the same journey after the change. I would also watch production metrics during a gradual rollout. That way I can show both that the change improved the user experience and that it did not create a new problem.”

## 9. Practical exercise

Take one screen from an app and write down:

1. The user journey you want to improve.
2. The metric that represents the problem.
3. The device and network conditions for a repeatable test.
4. The trace or profiler evidence you collected.
5. The bottleneck you found.
6. The smallest change that addresses it.
7. The before/after result.
8. The production metric you would monitor after release.

If you cannot explain what you measured and what changed, you have not finished the performance investigation.
