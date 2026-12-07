# Recorded Senior/Staff Mobile Engineer mock loop

A repeatable five-session interview loop for Senior/Staff Android and KMP roles. Each session is timed, recorded locally by the candidate, transcribed, and scored against an explicit rubric.

## How to run it

1. Schedule one 60-minute session per day (or two per week). Do not read the evaluation rubric until after the first attempt.
2. Start a local audio recording on your phone/desktop. State the prompt and date at the start. Use video only if you want to evaluate whiteboarding and communication.
3. Keep raw recordings on your own device or private storage. **Do not commit audio/video, employer-confidential material, or personal transcripts to this public repository.**
4. After the session, transcribe the key answer (or use your own speech-to-text tool), then copy the template in [SESSION-TEMPLATE.md](SESSION-TEMPLATE.md).
5. Score with [SCORECARD.md](SCORECARD.md). Write a concise evaluation, identify the two highest-impact gaps, and re-record only the weak segment within 48 hours.
6. For an external evaluation, upload the audio/video or a redacted transcript in this ChatGPT project and ask for a scorecard review. Request timestamped evidence for each criticism; do not upload confidential employer/customer information. The evaluator should distinguish what is directly audible from inferences and should not invent missing context.
7. Keep an evaluation log in your private copy of the template. Compare the same dimensions across sessions rather than optimizing only the total score.
8. Repeat the same prompt after 7–10 days. Compare the scores and answer quality, not just speaking speed.

## Five sessions

| Session | Format | Main signal |
|---|---|---|
| 1. Architecture deep dive | 45 min answer + 15 min review | Ownership, architecture trade-offs, modularization, migration |
| 2. Mobile system design | 45 min design + 15 min review | Requirements, scale, failure modes, consistency, rollout |
| 3. Android/Kotlin coding | 40 min implementation + 20 min review | Correctness, tests, complexity, idiomatic Kotlin |
| 4. Production incident | 35 min incident response + 25 min review | Triage, mitigation, observability, learning |
| 5. KMP + leadership | 45 min technical/behavioral + 15 min review | Platform boundaries, influence, decisions, measurable outcomes |

## Interviewer rules

- Ask only the prompt first. Let the candidate clarify.
- Do not rescue the candidate with hints for the first 10 minutes.
- Ask at least three follow-ups, including one failure scenario and one trade-off.
- Challenge unsupported claims: ask for a metric, test, production example, or explicit assumption.
- Score evidence, not confidence or vocabulary.
- Record one strength, one correctness gap, one missing trade-off, and one concrete next action.

## Privacy and recording

The repository contains prompts and evaluation templates only. Recording and transcription happen outside ChatGPT/GitHub. Obtain consent before recording another person. Redact company names, customer data, credentials, and confidential architecture before sharing a transcript for evaluation.

## Definition of done

A session is complete only when its recording exists in private storage, a transcript/summary is captured in a private copy of the template, a score is assigned with evidence, and a re-record date is set.
