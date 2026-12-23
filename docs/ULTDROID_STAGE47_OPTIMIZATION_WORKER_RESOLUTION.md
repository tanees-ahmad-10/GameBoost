# UltDroid 1.7 — Stage 47: Optimization Worker Class Resolution

## Direct source evidence
Parsed the original `classes.dex` class definitions, class_data items and method_id table. This resolves the synthetic worker classes that Stage 46 identified by reference.

## Resolved worker methods

| Class | Constructor signature | Constructor code offset | Worker method | Worker code offset |
|---|---|---:|---|---:|
| `j1` | `(int, OptimizeGamesFragment, Runnable)` | `0x3b1db0` | `run()` | `0x3b1dd4` |
| `k1` | `(OptimizeGamesFragment, int)` | `0x3b1f5c` | `run()` | `0x3b1f7c` |
| `p1` | `(OptimizeGamesFragment, String, int)` | `0x3b2284` | `run()` | `0x3b22a8` |
| `s1` | `(OptimizeGamesFragment, int, Runnable, int)` | `0x3b2420` | `run()` | `0x3b2448` |

## Why this matters
Stage 46 showed that `cleanRAM()` constructs `s1` and starts it on a new Thread, while `executePreRamCommands()` constructs `j1` and starts it on a new Thread. Stage 47 now resolves the actual constructor and `run()` code offsets for both workers.

The additional `k1` and `p1` workers are also defined in the same original DEX. `k1` is posted through the main Handler by both wrapper methods. `p1` is instantiated from the game-launch path with the fragment, a string and an integer, then scheduled through a Handler.

## Scope and caveat
This stage identifies class/method structure and exact code offsets. It does not yet decode the worker instructions into behavior. In particular, no claim is made here about which packages are stopped, which shell commands are executed, or what callback values mean.

## Next
Disassemble the four worker `run()` methods and constructors, resolving command strings, invoked methods, fields, branches and callback paths. These workers are required before the optimization subsystem can be faithfully rebuilt.