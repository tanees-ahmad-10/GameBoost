# UltDroid 1.7 — Stage 44: App Loader and Optimization Callback Code-Item Extraction

## Direct binary work
Extracted original DEX code_item records for the Manage Games app loader and Optimize Games selection callbacks from `classes.dex`.

## Methods extracted

| Class | Method | Code offset | Instruction code units |
|---|---|---:|---:|
| `ManageGamesFragment$LoadAppsTask` | `getLaunchableApps()` | `0x3b09e4` | extracted |
| `ManageGamesFragment$LoadAppsTask` | `doInBackground(Void[])` | `0x3b09c8` | extracted |
| `ManageGamesFragment$LoadAppsTask` | `onPostExecute(ArrayList)` | `0x3b0ad0` | extracted |
| `OptimizeGamesFragment$1` | `onItemSelected(...)` | `0x3b24b8` | extracted |
| `OptimizeGamesFragment$3` | `onProgressChanged(...)` | `0x3b25c8` | extracted |
| `OptimizeGamesFragment$4` | `onItemSelected(...)` | `0x3b26ac` | extracted |
| `OptimizeGamesFragment$AutoKillReceiver` | `onReceive(...)` | `0x3b2810` | extracted |

The extraction records each method's code-item metadata and raw 16-bit instruction stream.

## Deliverable
Raw code-item bytes:
`/mnt/data/STAGE44_OPTIMIZE_CALLBACKS_AND_APP_LOADER.txt`

## What this establishes
The actual original method bodies for the app-loader worker, its UI completion callback, two optimization selection callbacks, the SeekBar callback and the AutoKill receiver are available for disassembly.

## What it does not establish
This is raw code-item extraction, not semantic disassembly. It does not yet prove which packages are filtered, what values are persisted by each callback, how the auto-kill receiver is scheduled, or which optimization command is run.

## Next
Decode these instruction streams and resolve method, field, string and constant operands. Correlate callback behavior with the original UI controls and preferences before implementation.