# Prompt Format Comparison Run Log

This file is a recording sheet for the experiment in `Assignment-Compare Prompt.md`. It is not a substitute for the required model runs. Use the same model and settings throughout, paste prompts exactly, and save each actual response before scoring it.

## Main experiment

Use a new chat for each format except format 8; run each format 8 sequence in one chat. Paste each output into the indicated output file or directly into the report.

| Prompt | Task and format | Fresh chat / chain | Output saved at | Words | Relevance | Accuracy | Completeness | Format | Tone | Usability | Total /30 | Edits | Notes |
|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---|---|
| A1 | HR — Zero-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| A2 | HR — Few-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| A3 | HR — Role | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| A4 | HR — Instruction | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| A5 | HR — Chain-of-thought | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| A6 | HR — Contextual | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| A7 | HR — Structured output | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| A8 | HR — Prompt chaining | One chat, four steps |  |  |  |  |  |  |  |  |  |  |  |
| A9 | HR — Constraint / negative | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B1 | Sales — Zero-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B2 | Sales — Few-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B3 | Sales — Role | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B4 | Sales — Instruction | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B5 | Sales — Chain-of-thought | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B6 | Sales — Contextual | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B7 | Sales — Structured output | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| B8 | Sales — Prompt chaining | One chat, four steps |  |  |  |  |  |  |  |  |  |  |  |
| B9 | Sales — Constraint / negative | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C1 | Loan — Zero-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C2 | Loan — Few-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C3 | Loan — Role | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C4 | Loan — Instruction | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C5 | Loan — Chain-of-thought | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C6 | Loan — Contextual | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C7 | Loan — Structured output | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| C8 | Loan — Prompt chaining | One chat, four steps |  |  |  |  |  |  |  |  |  |  |  |
| C9 | Loan — Constraint / negative | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D1 | Appointment — Zero-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D2 | Appointment — Few-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D3 | Appointment — Role | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D4 | Appointment — Instruction | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D5 | Appointment — Chain-of-thought | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D6 | Appointment — Contextual | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D7 | Appointment — Structured output | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| D8 | Appointment — Prompt chaining | One chat, four steps |  |  |  |  |  |  |  |  |  |  |  |
| D9 | Appointment — Constraint / negative | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E1 | Weekend trip — Zero-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E2 | Weekend trip — Few-shot | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E3 | Weekend trip — Role | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E4 | Weekend trip — Instruction | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E5 | Weekend trip — Chain-of-thought | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E6 | Weekend trip — Contextual | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E7 | Weekend trip — Structured output | Fresh |  |  |  |  |  |  |  |  |  |  |  |
| E8 | Weekend trip — Prompt chaining | One chat, four steps |  |  |  |  |  |  |  |  |  |  |  |
| E9 | Weekend trip — Constraint / negative | Fresh |  |  |  |  |  |  |  |  |  |  |  |

## Natural-variation runs

The instructions ask for three fresh runs each of A1 and A7. Keep all six outputs and compare wording, structure, and word count.

| Run | Prompt | Output saved at | Word count | Notes about variation |
|---|---|---|---:|---|
| 1 | A1 |  |  |  |
| 2 | A1 |  |  |  |
| 3 | A1 |  |  |  |
| 1 | A7 |  |  |  |
| 2 | A7 |  |  |  |
| 3 | A7 |  |  |  |

## Analysis report

Answer from the recorded outputs, not from expectations: highest and lowest average format; longest and shortest output; tasks with most and least variation; comparisons for zero-shot/few-shot, role/zero-shot, instruction/structured, chain-of-thought/prompt chaining, and contextual/zero-shot; constraints held or broken; correct loan calculations; safest appointment reminder; best result for effort; and a tested combined prompt.

| Report item | Evidence / response |
|---|---|
| Completed summary matrix |  |
| Combined prompt and test score |  |
| Recommendation by task type |  |
