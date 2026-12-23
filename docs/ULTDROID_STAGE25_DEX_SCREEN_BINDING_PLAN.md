# UltDroid 1.7 — Stage 25: Screen Binding and Behavior Recovery Plan

## Original screen classes found in DEX string inventory
The original DEX string inventory contains these named Fragment classes:
- `DashboardFragment`
- `ManageGamesFragment`
- `OptimizeGamesFragment`
- `PerformanceFragment`
- `BatterySaverFragment`
- `CacheCleanerFragment`
- `PreloaderFragment`
- `ForceStopAppsFragment`
- `DriverChangerFragment`
- `ChangeRendererFragment`
- `ChangeResolutionFragment`
- `CommandManagerFragment`
- `ExtrasFragment`
- `HowEverythingWorksFragment`
- `RunShellCommands`

The DEX inventory also includes generated data-binding classes for the corresponding layouts, including:
- `FragmentManageGamesBinding`
- `FragmentOptimizeGamesBinding`
- `FragmentPerformanceBinding`
- `FragmentForceStopAppsBinding`
- `FragmentRunShellCommandsBinding`

## What this establishes
The APK contains named Fragment and data-binding class identifiers corresponding to the recovered layout resource inventory. These provide reliable anchors for the next DEX method analysis.

## What is not yet recovered
A list of class names does not reveal method bodies. This stage does not claim to recover listener implementations, navigation graphs, command arguments, Shizuku permission flow, or state transitions. Those require decoding DEX class data and code items.

## Next
1. Recover the DEX class definition indices for the named Fragment and binding classes.
2. Decode method tables, prototypes, field references and code items.
3. Trace each screen's view-binding setup and event handlers.
4. Link click handlers to original command strings and Shizuku execution paths.
5. Reconstruct behavior only where supported by method-level evidence.
