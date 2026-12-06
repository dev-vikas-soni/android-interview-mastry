# Design an Android Image Loading Library

## In simple terms

An image loader takes an image request from a screen, finds or downloads the image, decodes it to the right size, and shows it on the screen. A good design avoids downloading the same image repeatedly, avoids using too much memory, and stops work when the screen no longer needs it.

This is a common mobile system-design question because it touches networking, caching, threads, memory, UI lifecycle, and testing.

## 1. Start with requirements

Ask these questions before drawing boxes:

- Which sources are supported: HTTP, local files, content URIs, or resources?
- Do callers need placeholders, error images, transformations, and rounded corners?
- Can the same URL be requested at different sizes?
- Should images be available offline?
- How large can images be, and which formats are supported?
- Does the app need authentication headers?
- What happens when a row scrolls off screen or a request is replaced?

Separate functional requirements from quality requirements. A basic feed may only need URL loading and caching. A photo editor may need transformations, large images, and memory-sensitive decoding.

## 2. Public API

Keep the caller API small. For example:

~~~kotlin
imageLoader.load(ImageRequest(url))
    .placeholder(R.drawable.placeholder)
    .error(R.drawable.error)
    .size(widthPx, heightPx)
    .into(imageView)
~~~

The API should describe what the caller wants, not expose cache or HTTP implementation details.

For Compose, expose a state or painter integration rather than requiring an ImageView. Keep the request pipeline reusable across UI toolkits.

## 3. Main architecture

~~~text
UI request
   |
   v
Request manager ---- cancel previous request for same target
   |
   v
Build stable cache key
   |
   v
Memory cache? ---- hit ----> deliver on Main
   |
  miss
   v
Disk cache? ------- hit ----> decode
   |
  miss
   v
Network fetch ------> write compressed bytes to disk cache
   |
   v
Decode near target size
   |
   v
Transform (crop / round / blur)
   |
   v
Memory cache
   |
   v
Deliver result on Main if request is still current
~~~

Split the responsibilities so each can be tested separately:

- Request manager: tracks requests and cancellation.
- Fetcher: gets bytes from HTTP or local sources.
- Disk cache: stores encoded bytes.
- Decoder: creates a bitmap near the required display size.
- Transformation engine: crops or changes decoded pixels.
- Memory cache: stores decoded images.
- Target: receives success, placeholder, or error.

## 4. Cache design

Use two caches because they store different things.

| Cache | Stores | Main benefit | Main cost |
|---|---|---|---|
| Memory cache | Decoded bitmap/image | Very fast display | Uses RAM |
| Disk cache | Encoded/compressed bytes | Avoids network download | Disk I/O and storage |

### Cache key

A URL alone is often not enough. The same image requested at 100x100 and 1000x1000 should not necessarily share the same decoded bitmap.

A cache key may include:

- Normalized URL or source identity.
- Requested width and height or a size bucket.
- Crop/fit mode.
- Transformation names and parameters.
- Relevant authentication/account partition.
- Content version or server-provided validator when available.

Do not put raw access tokens into cache keys or logs. Use a safe account partition identifier if private images must not be shared between accounts.

### Eviction

Use a size-aware LRU cache for memory: when the cache exceeds its budget, remove least-recently-used entries. Set the budget based on available memory and app needs, not an arbitrary fixed number for every device.

Disk cache needs a maximum size, cleanup policy, and rules for stale content. Respect HTTP caching headers where appropriate, and avoid caching private data beyond its security policy.

## 5. Prevent wrong images in recycled rows

A common bug happens in a scrolling list:

1. Row A starts loading image A.
2. The user scrolls.
3. The same view is reused for row B.
4. Image A finishes after B is now displayed.
5. Image A appears in row B.

Prevent this with request identity:

- Give each target a request token or tag.
- When a new request starts, cancel or replace the previous request for that target.
- Before delivering a result, check that the target still expects the same request.
- Clear the target's old request when it is detached or rebound, according to the UI integration.

Cancellation saves work, but the final identity check is still important because a fetch may already have completed.

## 6. Threading and decoding

Do not download or decode large images on the main thread.

- Network fetch runs on an IO-capable executor/dispatcher.
- Disk reads and writes run off the main thread.
- Bitmap decoding and transformations use a bounded worker pool.
- Final UI updates run on the main thread.

Do not create an unlimited number of decode threads. Large image decoding can use substantial memory. Bound concurrency and consider request priority so visible images are handled before far-offscreen prefetches.

## 7. Decode at the size you need

A 4000x3000 image decoded into a bitmap can use a lot of memory even if it is shown in a 100x75 view. Decode close to the target dimensions, while respecting aspect ratio and crop mode.

For an ARGB_8888 bitmap, a rough memory estimate is:

width × height × 4 bytes

For example, a 1000x750 bitmap is roughly 3 MB before additional overhead. Multiple copies and transformations can increase peak memory.

Use bounds decoding or platform image APIs to determine dimensions before allocating the final bitmap. Handle EXIF orientation and very large or malformed images.

## 8. Cancellation and lifecycle

A request should stop when it is no longer useful:

- A new request replaces an old request for the same target.
- A screen leaving composition or being destroyed cancels screen-owned requests.
- A shared in-flight fetch may continue if another visible target still needs the same source.
- Prefetch work should have lower priority and be easy to cancel.

If two targets request the same resource, deduplicate the network fetch where practical. Each target still has its own delivery/cancellation state.

For Compose, tie request collection to the composable's lifecycle and stable request key. Avoid starting a new request on every recomposition.

## 9. Failure handling

Handle failures separately:

- Network unavailable: use disk cache if policy permits.
- HTTP 404: show an error; repeated retry is unlikely to help.
- HTTP 5xx or connection reset: consider bounded retry with backoff and jitter.
- Decode failure: discard corrupt cache entry and report a decode error.
- Out of memory: reduce decode size/concurrency and inspect cache budgets.
- Authentication expired: refresh credentials through the app's auth policy, not by infinite retries.

Do not silently show stale private images across account changes.

## 10. Testing strategy

- Unit test cache-key generation, LRU eviction, and request replacement.
- Use a fake fetcher to test cache hits, errors, and cancellation.
- Verify two targets can share one in-flight fetch.
- Verify an old response cannot overwrite a newer target request.
- Test decode dimensions and transformations.
- Use instrumentation tests for actual UI integration and scrolling.
- Use benchmarks for scroll jank, memory use, cache hit rate, and first-image latency.

Useful metrics:

- Memory and disk cache hit rates.
- Network bytes downloaded per session.
- Time to first visible image.
- Decode duration and queue wait time.
- Cancelled request count.
- Decode failures and out-of-memory events.
- Scroll frame time / jank.

## 11. Trade-offs interviewers may ask about

**Why two caches?** Decoded images are fast to display but expensive in memory. Encoded bytes are smaller on disk but must be decoded again.

**Why include size in the key?** A small thumbnail should not force the UI to stretch a tiny decoded bitmap into a large hero image.

**Why deduplicate in-flight requests?** Several rows may request the same avatar at once. One fetch can serve several consumers, provided cancellation is reference-counted or otherwise safe.

**Why not retry every failure?** Some errors are permanent. Retrying them wastes battery, bandwidth, and server capacity.

**Why decode off the main thread?** Decoding can take long enough to block input and drawing, causing frozen frames.

## 12. A clear interview answer

"I would start with a small request API and split the implementation into request management, fetching, disk cache, decoding, transformations, and memory cache. I would check memory first, then disk, then network. Network and decode work would run on bounded background executors, while UI delivery would happen on the main thread. Each target would have a request identity so an old response cannot overwrite a reused row. The cache key would include source, size, and transformations. I would test cache behavior, cancellation, duplicate requests, decode failures, and scrolling, then monitor cache hit rate, first-image latency, memory, and jank."

## References

- [Android graphics and bitmap guidance](https://developer.android.com/topic/performance/graphics)
- [Android memory management](https://developer.android.com/topic/performance/memory)
- [Coil documentation](https://coil-kt.github.io/coil/)
- [Glide documentation](https://bumptech.github.io/glide/)
- [OkHttp documentation](https://square.github.io/okhttp/)

## Senior-level image pipeline answers

### “What belongs in an image cache key?”
Every input that changes the rendered result: source identity/version, requested dimensions, transformation/crop, decode config, and relevant account/privacy scope. A URL alone may be insufficient if content changes behind a stable URL or authorization differs by account.

### “Why not decode the full image and scale in Compose?”
Large decoded bitmaps consume substantial memory and can trigger GC/jank. Decode near target dimensions, account for density and transformations, and bound memory/disk caches. Measure decode time, cache hit rate, memory and scroll frame metrics.

### “How do you prevent stale image results in a recycled/list item?”
Associate requests with stable item identity and cancel obsolete work when the target changes. Ensure completion is applied only to the current request/key. Stable lazy-list keys and request identity solve different parts of the problem.
