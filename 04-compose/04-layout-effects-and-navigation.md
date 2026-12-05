# Compose Layout, Effects & Navigation

## 1. Layout phases

Compose layout follows composition, measurement, placement, and drawing. Modifiers participate in this pipeline and their order can change behavior. A modifier chain is not merely a set of unordered styles.

## 2. Custom layout mental model

A custom Layout measures children with constraints and places measured children within its own bounds. Avoid measuring the same child more times than the API contract permits. Use SubcomposeLayout only when composition genuinely depends on measurement or constraints; it has additional complexity.

## 3. Effect selection

| Need | API |
|---|---|
| Launch suspend work tied to composition identity | LaunchedEffect |
| Launch from user callback | rememberCoroutineScope |
| Register and dispose listener/resource | DisposableEffect |
| Publish committed state externally | SideEffect |
| Keep latest callback in long-running effect | rememberUpdatedState |
| Run cleanup when composition leaves | DisposableEffect/onDispose |

Effects are not business-logic containers. Keep use cases and repository orchestration outside composable bodies.

## 4. Navigation

A navigation destination should receive stable identifiers and reconstruct its state from a state holder/repository. Avoid passing large mutable object graphs through navigation. Deep links are external inputs and require validation and authorization.

## 5. Accessibility

Use semantic roles, labels, state descriptions, and meaningful focus order. Custom drawing does not automatically create accessible semantics. Test with TalkBack and automated semantics assertions, and support font scaling and larger display sizes.

## Interview questions

- How do modifier order and constraints affect layout?
- When is SubcomposeLayout appropriate?
- How do you prevent stale callback captures in LaunchedEffect?
- How do you model deep links safely?
- How do you test accessibility semantics in Compose?
