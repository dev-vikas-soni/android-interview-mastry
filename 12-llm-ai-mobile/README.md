# LLM & AI in Mobile Apps

This section covers how to add AI features to an Android app. It explains how to show streamed answers, call tools safely, search company or user data, and test whether an AI feature is useful.

## Read these chapters
- [Streaming, tool calling, RAG, agents, and MCP](01-streaming-tools-and-rag.md)
- [Agent safety and evaluation](02-agent-safety-and-evaluation.md)

## Important rules
Treat model responses as untrusted text. Check permissions in normal application code; never let the model grant itself access. Put limits on tool calls, time, and cost. Test search quality separately from answer quality. Let users cancel long-running work and show clear progress and errors.