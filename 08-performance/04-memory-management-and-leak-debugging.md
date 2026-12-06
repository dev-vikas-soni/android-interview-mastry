# Android Memory Management, Garbage Collection & Leak Debugging

## Start with the simple model

An Android app uses memory for objects, images, native code, and graphics. The garbage collector (GC) can free an object only when the app can no longer reach it through a live reference.

A memory leak happens when the app keeps a reference to something it no longer needs. The object stays alive even though the screen or feature that created it is gone.

The useful interview sentence is:

"GC does not know that I am finished with an object. It only knows whether the object is still reachable. If a long-lived object accidentally holds an Activity or View, that screen can stay in memory."

## 1. Where Android memory goes

Think about memory in groups:

- **Java/Kotlin heap:** ordinary objects such as data classes, collections, ViewModels, and many framework objects.
- **Native heap:** memory allocated by native libraries and parts of the platform. Bitmap pixel storage has used native memory since Android 8.
- **Graphics memory:** textures and other resources used by the GPU.
- **Code and stacks:** loaded code and each thread's call stack.

The exact accounting changes by Android version and implementation. Do not assume that the Java heap number in one profiler view represents all memory used by the app.

Each app normally runs in its own process. Android starts app processes from Zygote, which preloads common framework code. Forked processes can initially share memory pages until one process changes a page (copy-on-write).

Useful check:

~~~bash
adb shell dumpsys meminfo com.example.app
~~~

In Android Studio, compare Java/Kotlin, native, graphics, and total process memory. If Java heap looks stable but process memory grows, investigate native allocations, bitmaps, graphics, and libraries too.

## 2. What garbage collection does

The runtime starts from roots such as thread stacks, static references, and active runtime references. It follows references from those roots. Objects it can reach are live; objects it cannot reach can be collected.

GC timing is controlled by the runtime. You can request a collection with System.gc(), but this is only a hint. It does not guarantee that collection happens immediately, and it does not fix a leak.

Do not call System.gc() during normal app work to "clean memory". It can add pauses and hide the real problem. Remove unwanted references and let ART manage collection.

## 3. A common Activity leak

A long-lived object must not keep a short-lived screen alive.

~~~kotlin
object AppCallbacks {
    var listener: (() -> Unit)? = null
}

class DetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCallbacks.listener = { title = "Updated" }
    }
}
~~~

The lambda uses the Activity, so it captures a reference to it. The singleton outlives the Activity and keeps it reachable.

Clear the callback when the owner is finished, or better, design the callback so a process-wide object does not need to retain a screen at all.

Other common leak sources:

- A Handler or executor keeps a delayed Runnable that captures an Activity.
- A singleton stores an Activity or View context.
- A listener is registered but never removed.
- A Fragment keeps a reference to its old view after onDestroyView.
- A coroutine or callback outlives the screen and captures its views.
- An inner class or anonymous object captures the outer Activity.

## 4. Nested and inner classes

Kotlin nested classes are static-like by default. They do not keep an automatic reference to an instance of the outer class. Adding the inner keyword changes that: an inner class has access to the outer instance and holds a reference to it.

~~~kotlin
class CheckoutActivity : AppCompatActivity() {
    class RequestTag // no implicit CheckoutActivity reference

    inner class ActivityBoundCallback {
        fun finishScreen() = finish() // uses the outer Activity
    }
}
~~~

This is not automatically a leak. It becomes a leak when the inner object is stored somewhere that outlives the Activity.

Lambdas and anonymous objects can also capture the outer object when they use it. The important question is not "is this an inner class?" but "who holds this object, and how long does that owner live?"

## 5. Fragment view binding

A Fragment can stay alive after its view is destroyed. Therefore, a binding field must not keep the old view tree alive.

~~~kotlin
class ProfileFragment : Fragment(R.layout.fragment_profile) {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentProfileBinding.bind(view)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
~~~

Collect UI flows with the view lifecycle, usually using viewLifecycleOwner and repeatOnLifecycle. A Fragment-scoped coroutine can outlive the view; a view-scoped collector should stop when the view is stopped or destroyed.

## 6. Bitmap memory: file size is not decoded size

A compressed image file can be small but use a lot of memory after decoding.

For a bitmap, a useful estimate is:

width × height × bytes per pixel

For ARGB_8888, use about 4 bytes per pixel. A 4000 × 3000 image is roughly 48 MB of pixel data before extra overhead. A 2 MB JPEG can therefore become a much larger in-memory bitmap.

Decode close to the size that will be displayed. Use Coil or Glide for normal app image loading; they manage caching, request cancellation, downsampling, and reuse.

If asked how downsampling works, explain the two-step idea: read the image dimensions first without decoding all pixels, calculate a sample size, then decode a smaller bitmap.

## 7. Bitmap pools and allocation churn

A leak means memory stays reachable when it should not. Allocation churn is different: the app repeatedly creates and discards many short-lived objects.

Fast scrolling through a feed can allocate many bitmaps. Even if each old bitmap is eventually collected, repeated large allocations can trigger GC work and cause jank.

Image libraries may reuse bitmap allocations through pools. This reduces repeated large allocations. In practice, prefer a maintained image library rather than writing a bitmap pool yourself.

Do not call Bitmap.recycle() on an image that may still be in use. Modern Android manages bitmap pixel memory differently than older versions, and recycling a bitmap still being drawn can cause errors.

## 8. Responding to memory pressure

Android may tell an app that memory is tight. Release things that can be rebuilt, such as:

- Large screen-only image caches.
- Temporary decoded images.
- Expensive in-memory results that are already persisted.
- Resources belonging to UI that is no longer visible.

Do not discard the only copy of user data that has not been saved. Memory cleanup must not become data loss.

The exact callback and trim levels have changed across Android releases. Use the current lifecycle and memory callbacks supported by the app's minSdk and target SDK rather than memorising old trim-level tables.

## 9. How to investigate a suspected leak

Use a repeatable test:

1. Open the screen.
2. Navigate away so it should be destroyed.
3. Repeat the same action several times.
4. Capture a heap dump after the screen should be gone.
5. Search for instances of the Activity, Fragment, or View that should no longer exist.
6. Follow the reference path back to a GC root. That path shows who is keeping the object alive.
7. Fix the owner or clear the reference, then repeat the test.

LeakCanary can detect many retained objects automatically in debug builds. Android Studio's Memory Profiler and heap dumps help investigate leaks that need more detail.

Also record allocations when the app is slow. A high allocation rate can cause GC pressure even if no object is leaked.

## 10. Senior-level follow-up questions

**Can we force garbage collection?**

"No. System.gc() is a request, not a command. ART chooses when to collect. If memory keeps growing, I look for retained references and allocation patterns rather than adding manual GC calls."

**Why can a static or singleton object leak an Activity?**

"Because the singleton lives much longer than the Activity. If it stores the Activity or a callback that captures it, the Activity remains reachable and cannot be collected."

**Why does a bitmap cause OOM even when the downloaded file is small?**

"The file is compressed. Once decoded, memory depends on pixel width, height, and pixel format. I decode near the display size and use an image-loading library."

**How do you tell a leak from normal caching?**

"I repeat the same navigation flow and inspect retained instances and reference paths. A cache may intentionally hold objects and should have a size limit or eviction policy. A leak is an unintended reference with no valid owner or cleanup path."

**What is the difference between a leak and allocation churn?**

"A leak keeps objects alive. Churn creates many short-lived objects. Both can hurt performance, but the profiler evidence and fixes are different."

## 11. Interview exercise

A feed screen is opened and closed ten times. Memory grows after each visit. What do you do?

A strong answer:

- Confirm the growth on the same device and build.
- Separate Java/Kotlin, native, and graphics memory.
- Repeat the navigation flow and take a heap dump.
- Check whether old Activity, Fragment, Adapter, or View instances remain.
- Follow references to the GC root; inspect singleton callbacks, Handler messages, listeners, and coroutines.
- Check image caches and allocation rate separately.
- Fix the owner or cleanup path, then repeat the same test to prove the retained instances no longer grow.

## References

- [Android memory management](https://developer.android.com/topic/performance/memory)
- [Android Studio Memory Profiler](https://developer.android.com/studio/profile/memory-profiler)
- [LeakCanary](https://square.github.io/leakcanary/)
- [Android graphics and bitmap memory](https://developer.android.com/topic/performance/graphics)

## Senior-level memory answers

### “Is a large heap always a leak?”
No. It may be a deliberate cache, high transient allocation, native memory or retained objects. A leak is memory retained beyond its intended lifetime. I compare heap growth across repeated equivalent journeys, inspect dominator/retainer paths, and correlate Java heap with native/PSS metrics.

### “Why can a Fragment leak after onDestroyView?”
The Fragment may remain alive while its View lifecycle ends. A binding, adapter callback, listener or coroutine retaining the old view tree can keep it reachable. I clear view references at onDestroyView, unregister listeners, and bind collection to viewLifecycleOwner.

### “Does WeakReference fix a leak?”
Not necessarily. It can hide ownership problems and introduce unexpected disappearance. I fix the retaining reference and lifecycle ownership first; weak references are appropriate only when the relationship is genuinely non-owning.
