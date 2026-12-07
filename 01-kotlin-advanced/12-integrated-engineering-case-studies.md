
# Kotlin Advanced — Integrated Engineering Case Studies

This chapter connects language features that are often studied separately. Each case starts with a product constraint, shows a small implementation, explains what the code does **not** guarantee, and gives a verification task. The examples are Kotlin/JVM-oriented; Android-specific APIs are called out separately.

## Case 1 — Normalize untrusted API data into a domain model

A catalogue endpoint may return blank IDs, missing titles, or negative prices. Keep uncertainty in the transport model and normalize it once.

```kotlin
@JvmInline
value class ProductId(val value: String)

data class Product(
    val id: ProductId,
    val title: String,
    val priceMinor: Long
)

data class ProductDto(
    val id: String?,
    val title: String?,
    val priceMinor: Long?
)

fun ProductDto.toDomain(): Product? {
    val safeId = id?.takeIf(String::isNotBlank) ?: return null
    val safeTitle = title?.trim()?.takeIf(String::isNotEmpty) ?: return null
    val safePrice = priceMinor?.takeIf { it >= 0 } ?: return null
    return Product(ProductId(safeId), safeTitle, safePrice)
}
```

The mapper is the trust boundary. DTO optionality reflects an unreliable wire contract; domain non-nullability reflects validated invariants. Decide whether an invalid row is dropped, reported, or fails the whole response. That is a product decision.

**Interview follow-up:** Why not pass DTOs to the UI? Because every consumer would repeat validation and become coupled to server naming. Why not use a forced non-null assertion? It moves failure away from the boundary and loses useful context.

## Case 2 — Use variance to make an API safe

A producer only returns values; a consumer only accepts values.

```kotlin
interface Source<out T> {
    fun next(): T
}

interface Sink<in T> {
    fun accept(value: T)
}

open class Animal
class Dog : Animal()

fun inspect(source: Source<Animal>) { /* read animals */ }
fun deliver(sink: Sink<Dog>, dog: Dog) { sink.accept(dog) }
```

A Source of Dogs can be used where a Source of Animals is expected. A Sink of Animals can be used where a Sink of Dogs is expected. If the same abstraction both reads and writes T, it generally cannot be declared covariant or contravariant.

**Verification:** write assignment examples that should compile and examples that must be rejected. Do not rely only on prose; variance is a compile-time substitutability rule.

## Case 3 — A Kotlin SDK must work for Java consumers

Kotlin source ergonomics do not prove Java API ergonomics. Value classes can introduce mangled JVM method names; suspend functions have continuation-based JVM signatures; default parameters do not automatically become ordinary Java overloads.

```kotlin
@JvmInline
value class AccountId(val value: String)

interface AccountRepository {
    suspend fun fetch(id: AccountId): Account
}
```

For a Java-facing SDK, decide whether to expose a conventional facade using String IDs, callbacks, futures, or another explicit adapter. Document threading, cancellation, and error behavior. Do not add a blocking wrapper without explaining that it must not run on Android Main and defining timeout/cancellation semantics.

**Compatibility experiment:**
1. Publish version 1 and compile a small Kotlin and Java consumer.
2. Change a public signature in version 2.
3. Run the old compiled consumer against version 2 without recompiling.
4. Recompile the consumer and compare the result.
5. Inspect generated methods with `javap -p -s`.

Repeat with a public inline function and `const val`. Their implementation/value may already be embedded in consumer bytecode. This distinguishes source compatibility from binary compatibility.

## Case 4 — A feed pipeline must preserve product semantics

Requirement: return the first 30 visible events after filtering deleted and blocked records.

```kotlin
data class Event(
    val id: Long,
    val deleted: Boolean,
    val blocked: Boolean,
    val title: String
)

data class Row(val id: Long, val title: String)

fun rows(events: List<Event>): List<Row> =
    events.asSequence()
        .filterNot { it.deleted || it.blocked }
        .take(30)
        .map { Row(it.id, it.title) }
        .toList()
```

The position of take matters. Here it means up to 30 visible events. Moving it before the filter means inspect only the first 30 source events and may return fewer rows. That is a behavior change, not an optimization.

A Sequence is a candidate because it can stop after 30 matches and avoid intermediate lists. It is not automatically faster. Benchmark eager and lazy implementations with equivalent semantics, realistic match density, and the actual terminal operation.

**Verification:** test empty input, fewer than 30 matches, and a case where the first 30 source records are all filtered out.

## Case 5 — Fragment view lifetime and delegated properties

A Fragment can remain on the back stack after its view is destroyed. A property that caches the first binding can retain an obsolete view tree.

```kotlin
class ProfileFragment : Fragment(R.layout.profile) {
    private var _binding: ProfileBinding? = null
    private val binding: ProfileBinding
        get() = checkNotNull(_binding) {
            "Binding accessed outside the view lifecycle"
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = ProfileBinding.bind(view)
        binding.retryButton.setOnClickListener { /* handle retry */ }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
```

This assumes View Binding is enabled and the layout is named profile. Also clear adapters/listeners or other objects that retain the view when they are not automatically detached. A ViewModel must not retain an Activity, Fragment, View, or binding.

Delegated properties execute code: a getter can read disk, perform IPC, or acquire a lock. Review delegates for thread safety, initialization, caching, exceptions, and lifecycle semantics. Property syntax does not imply a cheap read.

## Case 6 — Diagnose a release-only SDK crash

A Kotlin SDK works in a debug sample but a customer sees a missing-class error after minification.

1. Capture exact artifact, app variant, AGP/R8 versions, and full exception.
2. Reproduce using the published artifact in a clean host app, not a project dependency.
3. Determine whether the class is generated, loaded reflectively, referenced through annotation metadata, or supplied by a transitive dependency.
4. Inspect R8 mapping and usage outputs.
5. Verify runtime dependencies and consumer rules are packaged in the artifact.
6. Add the narrowest rule or replace dynamic discovery with explicit/generated registration.
7. Add a minified consumer smoke test.

A missing class due to an undeclared runtime dependency is not fixed by a keep rule. A class removed because reflection was invisible to R8 is a different failure. Identify which occurred before changing configuration.

## Case 7 — Migrate KAPT to KSP without destabilizing the build

Do not replace KAPT globally just because KSP is available. Inventory processors:

| Processor status | Decision |
|---|---|
| Official KSP implementation available | Pilot migration and compare generated API |
| KAPT only | Keep until a supported replacement exists |
| No longer needed | Remove dependency and plugin |
| Experimental KSP support | Pilot in a non-critical module |

Migrate one module at a time. Compare generated source, runtime behavior, incremental correctness, clean build time, and incremental build time. Verify each Android variant and KMP source set the module claims to support. KSP generates code from symbols; it does not generally rewrite existing source declarations.

## Senior interview answer structure

For each case, answer in this order:

1. **Requirement/invariant:** what must remain true?
2. **Language rule:** which Kotlin guarantee helps?
3. **Boundary:** where does that guarantee stop (Java, JVM ABI, process death, concurrency, network, compiler version)?
4. **Implementation:** what is the smallest clear design?
5. **Failure mode:** what naïve implementation breaks?
6. **Evidence:** what compile test, runtime test, bytecode inspection, benchmark, or production signal proves the claim?
7. **Trade-off:** what cost does the design introduce?

## Practical assessment

A candidate is ready when they can complete all of these without relying on memorized definitions:

- Predict variance assignments and explain compiler rejection.
- Normalize a nullable DTO into a non-null domain model.
- Explain Java signatures for a value-class and suspend API.
- Distinguish source, binary, and behavioral compatibility.
- Explain why moving take before filter changes semantics.
- Fix a Fragment binding lifetime issue.
- Distinguish R8 reachability from a missing transitive dependency.
- Plan a measured, incremental KAPT-to-KSP migration.

## Validation status

These are focused teaching examples, not a single executable application. The Fragment snippet requires an Android module with View Binding and the named layout. The SDK/ABI experiments require a Kotlin/JVM library plus Java consumer fixtures. The KSP exercise requires a real processor and pinned toolchain. Do not treat this chapter as evidence that these snippets have been compiled in this repository.
