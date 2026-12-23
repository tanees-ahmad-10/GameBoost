# UltDroid 1.7 — Stage 43: Optimize Games Code-Item Extraction

## Direct binary work
Read original `classes.dex` code_item records at offsets from the recovered Stage 26 method index. Extracted actual instruction bytes and metadata for five OptimizeGamesFragment methods.

## Methods extracted

| Method | Code offset | Instruction code units |
|---|---:|---:|
| `isRootAvailable()` | `0x3b2f48` | 10 |
| `checkCommandSupport()` | `0x3b3e24` | 46 |
| `cleanRAM(int, Runnable)` | `0x3b3e90` | 27 |
| `executeGameLaunch()` | `0x3b3f1c` | 161 |
| `executePreRamCommands(Runnable)` | `0x3b4070` | 60 |

The raw instruction stream and code_item metadata are preserved in:
`/mnt/data/STAGE42_43_MANAGE_OPTIMIZE_CODE_ITEMS.txt`

## What this establishes
The actual original code items for root availability, command support, RAM cleanup, game launch and pre-RAM execution are extracted and ready for disassembly. The method bodies have not yet been translated into source-like code in this stage.

## Important boundary
The existence of `isRootAvailable()` is not enough to infer how root is detected. Likewise, the presence of `cleanRAM()` does not establish which apps or processes are affected. Do not implement or execute these methods based only on their names.

## Next
Decode instruction opcodes and resolve all referenced method, field, string and type IDs. Trace root checks, Shizuku use, game package selection, overlay commands, RAM cleanup scope and callback behavior before implementation.