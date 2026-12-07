# Generative AI Engineering — Senior/Staff Interview Guide

A framework- and vendor-independent track for designing, building, evaluating, securing, and operating production GenAI systems. Use Kotlin, Java, Python, or another language for implementation; keep provider-specific behavior behind adapters.

## Boundary with the mobile track

- [12 — LLM & AI mobile engineering](../12-llm-ai-mobile/README.md) covers Android/mobile client integration: lifecycle, streaming UI, mobile networking, persistence, and device constraints.
- This track covers model behavior, context, retrieval, orchestration, evaluation, security, and backend operations. Cross-link rather than duplicate client implementation material.

## Learning path

1. [Foundations and model behavior](01-foundations-and-model-behavior.md)
2. [Inference, prompting and context engineering](02-inference-prompting-and-context.md)
3. [LLM APIs, structured output, streaming and multimodal](03-apis-structured-output-and-multimodal.md)
4. [RAG and knowledge systems](04-rag-and-knowledge-systems.md)
5. [Search, embeddings and reranking](05-search-embeddings-and-reranking.md)
6. [Fine-tuning and model adaptation](06-fine-tuning-and-model-adaptation.md)
7. [Tools, agents and MCP](07-tools-agents-and-mcp.md)
8. [Evaluation and quality engineering](08-evaluation-and-quality-engineering.md)
9. [Security, privacy and responsible AI](09-security-privacy-and-responsible-ai.md)
10. [Production architecture and operations](10-production-architecture-and-operations.md)
11. [System design interview cases](11-system-design-interview-cases.md)
12. [Hands-on engineering exercises](12-hands-on-engineering-exercises.md)
13. [Senior/Staff interview drills](13-senior-staff-interview-drills.md)

## Competency bar

You should be able to explain probabilistic model behavior; design typed model boundaries; retrieve authorized evidence; build bounded tool execution; evaluate quality by slice; threat-model indirect prompt injection; set latency/cost budgets; and operate canaries, fallbacks, kill switches, and rollback.

## How to study

For every design, state task success criteria, error severity, latency budget, cost ceiling, data classification, and failure behavior. Draw trust boundaries before selecting a model. Build a small vertical slice and test malformed output, timeouts, duplicate tool calls, stale indexes, revoked permissions, partial streams, and provider outages.

## Version policy and validation

Model names, APIs, context limits, pricing, and capabilities change frequently. The deployed provider/model documentation is normative. Record model ID, API version, prompt version, index version, and evaluation dataset for each release. Code snippets are illustrative unless explicitly marked runnable and backed by pinned dependencies and recorded test evidence.
