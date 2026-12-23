# UltDroid 1.7 — Stage 28: Core DEX Code-Item Extraction

## Work performed
Read the original `classes.dex` code_item structures at the method offsets recorded in Stage 26. Extracted each code item's register counts, incoming/outgoing register counts, try-block count, debug-info offset, instruction count and raw instruction bytes.

## Methods extracted
- `ShellCommandUtil.runCommand(String)` — 134 code units.
- `ShellCommandUtil.readProcessOutput(Process)` — 53 code units.
- `DashboardFragment.applyPreset(String[], String)` — 12 code units.
- `DashboardFragment.applyPresetWithCooldown(String[], String, CardView[])` — extracted.
- `DashboardFragment.killall()` — 6 code units.

## Key evidence
The code-item records are present at the exact code offsets listed in the Stage 26 method index. The extraction preserves the original 16-bit DEX instruction stream, so subsequent disassembly can resolve invoke instructions, string references and branch targets without relying on method names.

## Deliverable
Raw code-item data saved locally:
`/mnt/data/ultdroid_re/STAGE28_29_CORE_CODE_ITEMS_RAW.txt`

## Important limitation
This stage extracts raw instruction bytes and method metadata. It does not yet provide a complete instruction-by-instruction disassembly or establish the semantic behavior of every branch. Do not treat the presence of a method named `runCommand` as proof of its exact process invocation details until its invoke references are decoded.

## Next
Decode DEX opcodes and resolve method/string/type/field indices for the extracted code items. Prioritize ShellCommandUtil and Shizuku permission methods.
