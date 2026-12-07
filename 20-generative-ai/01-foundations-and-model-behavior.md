# 1. Foundations and Model Behavior

## Mental model

A language model estimates a probability distribution over the next token given prior tokens and model state. Generation repeatedly selects or samples from that distribution. Fluent output is not proof of factuality. A production feature is more than a model call:

`product = model + instructions + context + tools + policies + evaluation + operations`

Authentication, authorization, persistence, validation, and side effects remain deterministic application responsibilities.

## Tokens and context

Tokens are model-specific units: word fragments, punctuation, or other encoded pieces. Token count differs from character and word count, especially for code, JSON, identifiers, and multilingual text. Context budgets include instructions, conversation, retrieved evidence, tool schemas/results, and generated output according to provider semantics.

A larger context window does not guarantee recall, prioritization, correctness, or low cost. Measure with the deployed tokenizer, reserve headroom, and retrieve relevant context instead of appending entire corpora.

## Embeddings

An embedding maps text or other input into a vector useful for semantic retrieval and clustering. Cosine similarity is:

`cos(a,b) = (a · b) / (||a|| ||b||)`

Similarity is not truth, relevance calibration, or authorization. Scores depend on the model and corpus. Embedding model/dimension must match the index; model migration generally requires re-embedding and index-version management.

## Transformer intuition

Self-attention mixes information across token positions. A simplified scaled dot-product expression is:

`Attention(Q,K,V) = softmax(QKᵀ / sqrt(d_k))V`

Q, K, and V are learned projections. Multi-head attention captures different interaction patterns; feed-forward layers, residual paths, and normalization support deep networks. Attention weights are not faithful explanations of why a model answered as it did.

## Training stages

- Pretraining learns broad statistical structure from large corpora.
- Supervised instruction tuning trains desired task-following behavior from examples.
- Preference optimization adjusts outputs using preference signals and a particular optimization method.

None guarantees factuality, policy compliance, or domain expertise.

## Decoding

Greedy decoding chooses the highest-probability next token. Sampling draws from a distribution. Temperature changes distribution sharpness; top-k and top-p constrain candidate selection differently. Stop sequences and output limits can truncate output. Temperature zero does not promise identical output across all provider infrastructure or model revisions.

## Hallucination and uncertainty

Models can generate plausible unsupported claims. Risk rises when evidence is missing, context is noisy, or the prompt demands an answer regardless. Mitigate with authorized evidence, explicit abstention, deterministic validation, source provenance, and representative evaluation—not by assuming a stronger model eliminates the problem.

## Interview answer

**Is an LLM a database?** No. It is a probabilistic sequence model. For current/private facts I retrieve from authorized systems; for consequential actions deterministic services validate and authorize; I evaluate the end-to-end workflow.

## Exercises

- Explain why token count cannot be inferred reliably from character count.
- Show why embedding similarity must never grant document access.
- Define an abstention behavior when no supporting evidence is retrieved.
