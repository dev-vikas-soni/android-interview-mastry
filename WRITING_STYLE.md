# Writing Style Guide — Plain English

This handbook is for engineers who need to understand a topic and explain it clearly in an interview. Keep the technical depth, but use simple language.

## The rule

Write like a senior engineer explaining the idea to a teammate at a whiteboard. Do not write like a textbook, research paper, or marketing page.

## How every explanation should work

1. **Start with the simple meaning.** Explain the idea in one or two everyday sentences.
2. **Explain why it matters.** Connect it to a real Android app or a problem a user can see.
3. **Show a small example.** Prefer Kotlin or a short flow over a long abstract description.
4. **Walk through what happens.** Explain the steps in the order they happen.
5. **Explain the trade-off.** Say when the approach is useful and when it is not.
6. **Show what can go wrong.** Include a realistic bug or failure and how to find it.
7. **Show how to test it.** Give a test that proves the behavior.
8. **Give an interview-ready answer.** Write a short answer that a candidate can say naturally, then add likely follow-up questions.

## Language rules

- Use short sentences. Aim for one main idea per sentence.
- Prefer common words: say "use" instead of "utilize", "start" instead of "initiate", and "help" instead of "facilitate".
- Explain a technical term the first time it appears. Example: "Idempotency means sending the same request twice has the same result as sending it once."
- Keep standard technical names such as Coroutine, Flow, recomposition, ABI, ANR, and WorkManager. Explain them; do not replace them with vague words.
- Avoid stacking many technical terms in one sentence.
- Avoid phrases such as "resource-lifetime design", "failure semantics", "operational ownership", or "dependency governance" unless you explain them in plain words.
- Use active voice: "The repository saves the change" rather than "The change is persisted by the repository".
- Use a real example before listing abstract rules.
- Explain acronyms the first time: "Application Not Responding (ANR)".
- Do not assume the reader already knows why a design choice matters.
- Keep code comments and headings as clear as the surrounding explanation.
- Do not remove important technical detail just to make the text shorter.

## Interview answer style

Answers should sound natural when spoken. Prefer:

"I would save the order in Room first. The screen reads from Room, so it can show the order even when the network is down. A background worker sends the change later. Each change has a unique ID, so retrying it does not create a second order."

Avoid dense wording such as:

"Use a durable local source of truth with an idempotent outbox and eventual server reconciliation."

The technical terms can still appear after the simple explanation, with their meaning made clear.

## Quick review checklist

Before publishing a chapter, ask:

- Can an Android developer understand the first paragraph without looking up another term?
- Does each new technical term get explained?
- Is there a concrete example?
- Can the reader explain the idea aloud in their own words?
- Are the trade-offs and failure cases clear?
- Does the chapter say how to test the behavior?
- Is the technical detail accurate and version-aware?

Plain English does not mean shallow content. Keep the detail; make the explanation easier to follow.
