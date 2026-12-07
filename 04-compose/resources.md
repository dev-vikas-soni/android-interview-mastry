# Jetpack Compose — Official Resources

Use the guide chapters for the mental model and worked scenarios; use these primary references to confirm exact APIs and version-sensitive behavior.

## Core model, state, and effects
- [Thinking in Compose](https://developer.android.com/develop/ui/compose/mental-model)
- [State in Compose](https://developer.android.com/develop/ui/compose/state)
- [Side effects](https://developer.android.com/develop/ui/compose/side-effects)
- [Save UI state](https://developer.android.com/topic/libraries/architecture/saving-states)
- [Lifecycle in Compose](https://developer.android.com/topic/libraries/architecture/lifecycle)

## Runtime, compiler, stability, and performance
- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Stability](https://developer.android.com/develop/ui/compose/performance/stability)
- [Fix stability issues](https://developer.android.com/develop/ui/compose/performance/stability/fix)
- [Diagnose stability](https://developer.android.com/develop/ui/compose/performance/stability/diagnose)
- [Compose runtime source](https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:compose/runtime/)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview)
- [Perfetto documentation](https://perfetto.dev/docs/)

## Layout, modifiers, input, and graphics
- [Constraints and modifiers](https://developer.android.com/develop/ui/compose/layouts/constraints-modifiers)
- [Custom layouts](https://developer.android.com/develop/ui/compose/layouts/custom)
- [Custom modifiers](https://developer.android.com/develop/ui/compose/custom-modifiers)
- [Pointer input](https://developer.android.com/develop/ui/compose/touch-input/pointer-input)
- [Nested scrolling](https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll)
- [User interactions](https://developer.android.com/develop/ui/compose/touch-input/user-interactions)
- [Graphics](https://developer.android.com/develop/ui/compose/graphics/draw/overview)
- [Animation](https://developer.android.com/develop/ui/compose/animation)

## Navigation, adaptive UI, and multiplatform
- [Navigation in Compose](https://developer.android.com/develop/ui/compose/navigation)
- [Adaptive layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive)
- [Window size classes](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes)
- [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)

## Testing and accessibility
- [Compose testing](https://developer.android.com/develop/ui/compose/testing)
- [Testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)
- [Accessibility in Compose](https://developer.android.com/develop/ui/compose/accessibility)

## Version-sensitive guidance

Compiler inference, strong-skipping defaults, animation APIs, navigation integrations, lifecycle APIs, and Modifier.Node signatures evolve. Check the actual Kotlin, Compose compiler plugin, runtime/UI, Lifecycle, and Navigation versions in the target project before copying version-sensitive code.
