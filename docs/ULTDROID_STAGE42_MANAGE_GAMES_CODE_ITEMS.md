# UltDroid 1.7 — Stage 42: Manage Games Code-Item Extraction

## Direct binary work
Read the original `classes.dex` code_item records at offsets from the recovered Stage 26 method index. Extracted the actual instruction bytes and method metadata for seven ManageGamesFragment methods.

## Methods extracted

| Method | Code offset | Instruction code units |
|---|---:|---:|
| `getAddedGamesFromPreferences()` | `0x3b0c9c` | 53 |
| `isGameAlreadyAdded(String)` | `0x3b0bec` | 32 |
| `enterSelectionMode()` | `0x3b0f3c` | 39 |
| `exitSelectionMode()` | `0x3b0f9c` | 26 |
| `handleAppSelection(AppModel)` | `0x3b0fe0` | 80 |
| `loadAddedGames()` | `0x3b15c4` | 27 |
| `loadInstalledApps()` | `0x3b160c` | 13 |

The extraction preserves register counts, incoming/outgoing register counts, try counts, debug-info offsets, instruction counts and raw 16-bit instruction code units.

## Deliverable
Raw code-item bytes:
`/mnt/data/STAGE42_43_MANAGE_OPTIMIZE_CODE_ITEMS.txt`

## What this establishes
These are the original code-item instruction streams for the listed methods, not merely string matches. They are now ready for DEX opcode disassembly and method/string/field reference resolution.

## What it does not establish
This stage does not claim a semantic disassembly. It does not yet establish the exact SharedPreferences file/key, JSON format, package filtering, selection-state field updates or UI transitions. Those details must be read from the instruction operands and resolved references.

## Next
Disassemble these methods and resolve their invoke, string, field and branch operands. Then trace the app-loading task and add/remove persistence methods.