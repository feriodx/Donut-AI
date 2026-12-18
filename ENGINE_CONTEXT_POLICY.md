# Donut — Context Window and Conversation Memory Policy

**Status:** Engineering specification only. Not implemented in the Android app yet.

## Goals
1. Keep inference memory and prompt-processing work bounded.
2. Avoid carrying an indefinitely growing transcript into every request.
3. Preserve only the minimum useful continuity when a context is refreshed.
4. Never claim that a context reset guarantees low temperature or a fixed battery percentage.

## Initial conservative profile
- Begin testing with a 1,024-token context on constrained devices; allow 2,048 only after device tests show acceptable memory and thermal behavior.
- Keep one active inference at a time.
- Start with 1–2 CPU threads and conservative batch/ubatch values supported by the runtime.
- Set a bounded output-token limit appropriate to concise emergency answers.
- Do not automatically increase context, threads, batch size, or output length based on available RAM alone.
- These are starting test values, not universal guarantees. Verify the actual model, runtime, tokenizer, KV-cache format, and memory use.

## Context rollover policy
- Do not wait until the context window is completely full.
- Track the actual token count of the complete prompt: system prompt, carry-over summary, chat history, and the next user message.
- Start a rollover when the prompt reaches about 60–70% of the configured context capacity, or earlier if measured memory/thermal conditions require it.
- Finish or safely cancel the current generation before changing sessions. Never clear memory while inference is actively using it.
- Create a compact carry-over summary, then start a fresh inference context containing only:
  1. the system prompt,
  2. the compact carry-over summary,
  3. the most recent user message (if it is not already represented).
- Do not resend the full old transcript after rollover.
- Clear/release the old KV cache and temporary inference state using the runtime's supported API.
- If summarization fails, preserve only a small, clearly bounded number of recent turns or start clean and tell the user that earlier details may not be available. Never silently pretend to remember lost details.

## Carry-over summary format
Keep the summary factual, short, and structured. Suggested fields:
- Current task / situation
- Safety-critical facts and constraints
- Actions already taken
- Important user preferences relevant to this task
- Unresolved question / next step
- Language to use

Do not store passwords, authentication codes, payment details, or unnecessary sensitive information. Do not invent facts. Mark uncertainty explicitly. Keep the summary to a small configured token budget (initial target: 100–200 tokens, to be tuned by tests).

## New conversation behavior
- When the user explicitly starts a new chat, begin with a fresh context.
- Carry over only a compact summary when the product's memory design and user controls explicitly allow it; otherwise do not import the previous chat.
- The user must be able to start completely fresh and clear stored summaries.
- Do not merge unrelated topics into one summary. For an emergency, prioritize only facts relevant to the current emergency.
- A conversation reset is not the same as deleting stored conversation history. Make those controls distinct and explain them accurately.

## Thermal and battery safeguards
- A shorter context can reduce KV-cache memory and prompt-prefill work, but context length alone does not guarantee low heating or low battery use.
- Measure actual RAM, CPU time, generation duration, battery impact, and Android thermal status on target devices.
- Pause/cancel inference on severe thermal status, low-memory callbacks, app backgrounding, or user cancellation.
- Release KV cache and temporary tensors after rollover or model unload, as supported by the runtime.
- Never run inference continuously in the background.
- Do not claim a 5% CPU/RAM limit or zero heating unless a measurable, device-specific test proves that exact claim.

## Important implementation boundary
The system prompt cannot perform token counting, summarize/persist memory, reset the context, clear KV cache, or enforce resource limits. Implement this policy in the Android/native conversation manager and inference runtime. Test rollover, cancellation, low-memory recovery, backgrounding, and long conversations on real phones before release.
