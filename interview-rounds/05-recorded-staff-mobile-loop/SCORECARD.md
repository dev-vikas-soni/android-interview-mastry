# Senior/Staff mobile interview scorecard

Score each dimension from 1 to 5. Multiply by the weight. A 3 means competent Senior-level evidence; a 4 means strong Senior and emerging Staff evidence; a 5 requires repeated, specific Staff-level evidence.

| Dimension | Weight | 1 — weak | 3 — solid | 5 — exceptional |
|---|---:|---|---|---|
| Problem framing | 10 | Jumps to solution | Clarifies core constraints | Surfaces hidden constraints, aligns scope and success metrics |
| Technical correctness | 20 | Incorrect or hand-wavy | Correct core design/code | Precise invariants, edge cases, platform/runtime details |
| Trade-offs | 15 | One solution, no alternatives | Compares viable options | Quantifies trade-offs and explains reversibility |
| Reliability and operations | 15 | Happy path only | Handles common failures | Designs detection, mitigation, recovery, rollout and learning |
| Ownership and influence | 15 | Task-focused | Coordinates delivery | Aligns teams, resolves ambiguity, creates leverage beyond own code |
| Evidence and outcomes | 10 | Unsupported claims | Gives examples/metrics | Clear baseline, measured outcome, attribution and caveats |
| Communication | 10 | Unstructured | Understandable and paced | Concise top-down narrative; adapts to interviewer signals |
| Testing and quality | 5 | No test strategy | Covers unit/integration tests | Risk-based test pyramid, observability and release gates |

**Calculation:** `sum(score / 5 * weight)`, maximum 100.

## Calibration

- **Below 60:** material gaps; revisit fundamentals and re-run with a narrower prompt.
- **60–69:** not yet consistent Senior signal.
- **70–79:** Senior-ready signal when technical correctness is at least 3.
- **80–89:** strong Senior; possible Staff signal if ownership, trade-offs, and evidence are each at least 4.
- **90–100:** strong Staff signal only when no critical correctness gap exists and the evidence is specific and attributable.

A total score never overrides a critical technical correctness or integrity issue. A confident but incorrect answer is not a high score.

## Critical fail flags

Mark any that apply:
- Claims exactly-once delivery without an end-to-end idempotency/deduplication contract.
- Ignores cancellation, lifecycle, data loss, or security boundaries.
- Cannot explain how the system is tested or observed in production.
- Makes unsupported claims about personal ownership or business impact.
- Proposes a risky migration/rollout without rollback or blast-radius controls.

## Feedback format

1. **Keep:** one behavior to preserve.
2. **Change:** the highest-impact gap, with an example.
3. **Add:** one missing dimension (metric, failure mode, trade-off, or test).
4. **Next rep:** one focused re-recording task with a measurable success criterion.
