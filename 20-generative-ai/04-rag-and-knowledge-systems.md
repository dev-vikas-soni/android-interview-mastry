# 4. RAG and Knowledge Systems

## What RAG does—and does not do

Retrieval-augmented generation supplies external evidence at inference time for private, current, or domain-specific knowledge. It does not guarantee correctness: retrieval may miss, mis-rank, expose stale/unauthorized content, or generation may misinterpret evidence.

## Architecture

```mermaid
flowchart TD
 A[Source systems] --> B[Ingest and change capture]
 B --> C[Parse and normalize]
 C --> D[Chunk and attach ACL metadata]
 D --> E[Embed and index]
 Q[User query] --> F[Authenticate and authorize]
 F --> G[Query and filters]
 G --> H[Retrieve candidates]
 E --> H
 H --> I[Deduplicate and rerank]
 I --> J[Select evidence]
 J --> K[Grounded generation]
 K --> L[Validate citations and policy]
 L --> M[Answer or abstain]
```

Keep offline ingestion separate from online retrieval. Ingestion needs throughput, retries, parser observability, and backfills; online retrieval needs low latency and strict authorization.

## Ingestion and chunking

Track stable document/version IDs, parser status, source offsets, tenant/ACL metadata, content hashes, timestamps, deletions, and dead-letter states. Do not silently index partial extraction as complete.

Chunk by semantic boundaries where possible. Tiny chunks lose context; large chunks dilute relevance and consume context; overlap preserves boundaries but adds duplicate tokens. Keep parent/section relationships for expansion. Tables and code need structure-aware extraction.

## Retrieval and authorization

Combine lexical search for exact IDs/names/error strings with vector search for semantic similarity. Apply tenant, user, resource, and classification filters in the retrieval service before content reaches the model. Missing or unverifiable ACL metadata should fail closed. Never trust model-generated tenant IDs.

## Grounded generation

Pass compact evidence with stable source IDs, titles, timestamps, and text. Require citations to retrieved IDs and validate membership/authorization. Citation presence is not proof of entailment; evaluate claim-to-evidence support. Surface contradictory or stale sources rather than inventing reconciliation.

## Freshness and deletion

Define freshness objectives. Propagate source deletion and ACL revocation to indexes and caches. Use versioned ingestion, tombstones, index generation tracking, and cache invalidation. Test revocation as a security requirement.

## Evaluation

Measure parse completeness, retrieval recall@k/precision@k, MRR/nDCG, answer correctness/faithfulness, citation support, abstention quality, freshness lag, latency, and access-control leakage (must be zero).

## Scenario

An assistant cites an obsolete policy. Trace source version, change capture, index lag, cache, filters, reranker, and prompt context. A prompt saying “use the latest policy” cannot fix an index containing only old data.
