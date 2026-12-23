# UltDroid 1.7 — Stage 26: DEX Class and Method Index Recovery

## Direct binary analysis
Parsed the original `classes.dex` and `classes2.dex` headers and identifier tables, then decoded class_data_item method lists and code offsets. This was performed against the extracted original DEX files, not inferred from strings alone.

## Recovered method anchors

### DashboardFragment
- `applyPreset(String[], String)`
- `applyPresetWithCooldown(String[], String, CardView[])`
- `onCreateView(...)`
- `onViewCreated(...)`
- Generated lambda methods and card callbacks
- Dashboard percentage formatter

### ManageGamesFragment
- `enterSelectionMode()`
- `loadInstalledApps()`
- `onCreateView(...)`
- `onViewCreated(...)`
- App-list loading task with `getLaunchableApps()`, `doInBackground()` and `onPostExecute()`

### OptimizeGamesFragment
- Spinner selection callbacks
- SeekBar progress callbacks
- Battery status enum and `fromLevel(int)`
- Auto-kill receiver
- Optimization UI callbacks and fragment lifecycle methods

### ForceStopAppsFragment
- `loadInstalledApps()`
- `cleanRAM()`
- `getMemoryInfo()`
- `getCombinedExcludePatterns()`
- `getUserExcludePatterns()`
- `addExcludePackage(String)`
- `removeExcludePackage(String)`
- `showAppSelectionDialog(...)`
- `showExcludedPackagesDialog()`
- `showProgressDialog()`
- `showRAMStatsBefore()` and `showRAMStatsAfter()`

### RunShellCommands
- `initializeUI(...)`
- `setButtonListeners()`
- `runShellCommand(String)`
- `stopRunningCommand()`
- `readCommandOutput(Process)`
- `loadSavedCommands(String)`
- `populateCommandsSpinner()`
- `showAppSelectionDialog()`

### ShellCommandUtil
- `runCommand(String)`
- `readProcessOutput(Process)`

### MainActivity
- `onNavigationItemSelected(MenuItem)`
- `checkShizukuInstallation()`
- `checkBinderStatus()`
- `requestShizukuPermission()`
- `showShizukuPermissionDialog()`
- `startBinderStatusUpdates()`
- `stopBinderStatusUpdates()`
- `updateBinderStatusTextView()`

## Deliverable
Full first-pass method index, including class descriptors, method names, prototypes, access flags and code offsets:
`/mnt/data/ultdroid_re/STAGE26_DEX_METHOD_INDEX.txt`

## What this proves
These methods exist in the original DEX class definitions and have associated code items where a nonzero code offset is listed. This is stronger evidence than a DEX string occurrence.

## What this does not prove
A method signature and code offset do not reveal the full method body or prove exact command behavior. The current index is not a Java/Kotlin decompilation. Obfuscated helper methods remain named as in the original binary.

## Next
Decode instruction streams for the core methods and resolve DEX method/string/resource references. Trace click listeners to their targets and command execution path. Continue safety review of any behavior that may access data or communicate externally.

## Status
- DEX identifier tables: parsed.
- Class data and method prototypes: parsed.
- Core method index: recovered.
- Full method-body decompilation: pending.
- Replacement APK: not built; original APK unchanged.
