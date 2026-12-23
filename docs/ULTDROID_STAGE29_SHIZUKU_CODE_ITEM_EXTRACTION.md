# UltDroid 1.7 — Stage 29: Shizuku and Binder Code-Item Extraction

## Work performed
Extracted original DEX code_item headers and instruction bytes for the MainActivity Shizuku lifecycle methods using offsets in the Stage 26 method index.

## Methods extracted
- `MainActivity.checkBinderStatus()` — code offset `0x3af5bc`.
- `MainActivity.requestShizukuPermission()` — code offset `0x3b03ec`.
- `MainActivity.showShizukuPermissionDialog()` — code offset `0x3b0484`.
- `MainActivity.startBinderStatusUpdates()` — code offset `0x3b05ec`.
- `MainActivity.updateBinderStatusTextView()` — code offset `0x3b062c`.

The raw code-item dump is included in:
`STAGE28_29_CORE_CODE_ITEMS_RAW.txt`

## What this establishes
These methods have concrete code-item records in the original DEX. Their instruction streams are now available for disassembly and cross-reference resolution.

## What is not yet established
The raw bytecode has not yet been fully disassembled in this stage. Exact Shizuku API calls, permission request codes, binder-state branches, timer intervals and UI messages must be confirmed by resolving DEX invoke and constant operands. No assumption is made that Shizuku grants root; its process runs with the permissions of the shell identity provided by Shizuku.

## Next
Decode the invoke instructions and referenced constants for these methods, then reconstruct the original permission and binder-status state machine. Preserve the user's non-root baseline when documenting device behavior.
