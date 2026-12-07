# 5. Search, Embeddings and Reranking

## Retrieval is ranking, not similarity alone

The objective is to find evidence that helps answer the query, is current, and is authorized. Test retrieval independently from generation.

**Lexical search** (for example BM25) excels at exact IDs, SKUs, error strings, symbols, and rare terms. **Dense retrieval** can bridge vocabulary mismatch. Hybrid search combines both; reciprocal rank fusion is one possible score-agnostic combination. Do not assume raw scores from different systems are comparable.

## Embedding model selection

Evaluate language/domain coverage, query-document behavior, vector dimension, throughput, cost, privacy, and version stability. Index and query vectors must come from compatible embedding spaces. Model changes generally require re-embedding; use versioned indexes and controlled alias swaps.

## Reranking

Retrieve a broad candidate set cheaply, then rerank a smaller set with a stronger model. It may improve relevance at extra latency/cost. Evaluate on labeled queries; measure end-to-end p95 and ensure candidate retrieval does not discard the only relevant item.

## Query transformation

Normalization, expansion, multi-query retrieval, decomposition, and entity extraction can improve recall but can distort intent. Preserve original query, log transformations safely, and compare results. Never let model-generated filters determine access.

## Metrics

- Recall@k: relevant items retrieved in top k.
- Precision@k: top-k proportion judged relevant.
- MRR: reciprocal rank of first relevant item.
- nDCG: graded ranking quality with position discount.
- Coverage: queries with sufficient evidence.

Build labeled sets with hard negatives and slices by language, tenant, document type, freshness, and difficulty.

## Operations

Monitor embedding/retrieval latency, index size, ingestion lag, empty results, filter selectivity, cache hit rate, and cost. Plan reindex, backfill, alias swap, and rollback. Attach index and embedding-model version to each result.

## Interview question

When is hybrid search preferable? When exact lexical signals and semantic matching both matter—such as error codes, legal clauses, product identifiers, and API symbols. Decide using a representative labeled dataset.
