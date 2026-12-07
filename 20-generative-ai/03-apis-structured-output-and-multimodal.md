# 3. APIs, Structured Output, Streaming and Multimodal

## Provider adapter

Keep provider-specific request/response types out of domain code. Define an internal capability contract for generation, streaming, embeddings, structured extraction, and tools. Adapters map provider behavior and expose unsupported capabilities explicitly.

Carry output, finish reason, model/provider ID, usage, correlation ID, refusal metadata, and typed error category where available. Providers differ in schema enforcement, event formats, tool semantics, and modality support.

## Structured output

Use constrained JSON/schema output when available, but still validate locally: required fields, enum values, bounds, lengths, cross-field invariants, and domain rules. Syntactically valid JSON can be semantically wrong. Model-supplied confidence is not calibrated probability without labeled evaluation.

Example conceptual schema:

```json
{
  "type": "object",
  "required": ["category", "evidence_ids"],
  "properties": {
    "category": {"type": "string", "enum": ["billing", "delivery", "other"]},
    "evidence_ids": {"type": "array", "items": {"type": "string"}}
  },
  "additionalProperties": false
}
```

## Streaming

Network chunks may split UTF-8, event delimiters, JSON, or tool arguments. Parse framing incrementally. Distinguish text deltas, tool-call deltas, usage, refusal, completion, and errors. Handle cancellation, disconnects, output caps, and incomplete streams. Do not assume one chunk equals one token/event.

## Retries and idempotency

Retry only bounded transient failures with exponential backoff/jitter and provider hints. Do not retry authentication/validation errors or policy refusals. A generation request without side effects may be repeatable; a tool action requires durable idempotency and status reconciliation.

## Multimodal systems

For images/audio/video, validate type, size, duration, and authorization; minimize metadata; account for OCR/transcription uncertainty; retain provenance; and do not assume interpretation is exhaustive. Exact modalities, limits, and output behavior are model-specific.

## Error taxonomy

Separate caller validation, authentication, rate limits, quota, provider timeout/outage, malformed output, refusal, parser defects, and downstream tool failure. This drives retry, fallback, user messaging, and alerting.

## Interview exercise

Design a streaming assistant API: identity and conversation ownership, idempotency, input/output caps, event envelope, cancellation, provider abstraction, and error contract. The server owns provider credentials and authorization.
