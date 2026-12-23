# UltDroid 1.7 — Stage 27: Screen Behavior Anchors from DEX Method Signatures

## Evidence
This mapping is based on method definitions recovered from original DEX class_data_item records in Stage 26. It identifies behavior areas for targeted code-item analysis; it is not a claim that every method body has already been decompiled.

## Screen-to-method anchors

| Screen / component | Original class | Method anchors | What the signatures establish |
|---|---|---|---|
| Dashboard | `DashboardFragment` | `applyPreset`, `applyPresetWithCooldown`, `onCreateView`, `onViewCreated` | Preset application methods and fragment lifecycle code exist |
| Manage Games | `ManageGamesFragment` | `enterSelectionMode`, `loadInstalledApps`, app-loading task methods | Selection mode and installed/launchable app loading code exist |
| Optimize Games | `OptimizeGamesFragment` | spinner and SeekBar callbacks, battery status enum, auto-kill receiver | User-selectable settings, progress changes, battery state and receiver logic exist |
| Force Stop Apps | `ForceStopAppsFragment` | `cleanRAM`, exclusion methods, memory info, app selection dialogs | RAM cleanup, exclusion management, memory reporting and app-selection logic exist |
| Shell Commands | `RunShellCommands` | `runShellCommand`, `stopRunningCommand`, output reader, saved command loader | Interactive command execution, stopping and output handling code exist |
| Shell utility | `ShellCommandUtil` | `runCommand`, `readProcessOutput` | Shared process execution/output helper exists |
| Main / Shizuku | `MainActivity` | `checkShizukuInstallation`, `checkBinderStatus`, `requestShizukuPermission`, binder status updates | Shizuku setup, permission and binder status flows exist |

## Key architecture implication
The application has separate UI fragments and helper methods for game management, optimization, force-stopping apps and shell execution. This supports a modular reconstruction rather than merging unrelated features into one screen.

## Important implementation boundary
The exact control-to-method relationships, command strings, permission checks and error handling must be established by decoding each method's DEX instructions. Do not implement a method based only on its name. Do not assume Shizuku shell UID is root.

## Next
1. Decode method code items for MainActivity Shizuku setup and ShellCommandUtil first.
2. Decode ManageGamesFragment and OptimizeGamesFragment event flows.
3. Decode ForceStopAppsFragment cleanup and exclusion logic.
4. Decode Dashboard preset methods and navigation callbacks.
5. Reconstruct each feature using the original behavior and safe boundaries.

## Status
- Screen-to-method anchor map: complete for listed classes.
- Exact method-body behavior: pending.
- Original command-to-handler trace: pending.
- Full app implementation and testing: pending.
