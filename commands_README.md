# UltDroid 1.7 — Command Reference

This file accompanies [`commands.txt`](./commands.txt), which preserves the recovered command strings and templates found during inspection of the uploaded UltDroid 1.7 APK.

## Scope

The command inventory is grouped into:
- Game overlay and game mode
- Display size and density
- Power and performance modes
- Thermal service
- Battery and power saver
- Device idle and looper statistics
- Cache, RAM and application process management
- Package listing and management
- Graphics, HWUI and SurfaceFlinger properties
- Root/shell fragments and the bundled vmtouch utility

## Evidence limitations

The inventory was compiled from extracted DEX strings and prior native-asset inspection. A string appearing in DEX does not prove that the command is executed. Some entries may be templates, fragments, library strings, dead code, or conditional paths. Dynamic placeholders such as `%s` are not resolved.

The exact command dispatch sequence, arguments, stdout/stderr handling, and screen/button mapping have not yet been verified by method-level decompilation.

## Safety

**Do not execute `commands.txt` as a script or run its contents as a batch.** It is a preservation/reference file, not an optimization recipe.

In particular:
- Thermal override commands do not cool the device and may interfere with thermal reporting/protection.
- Disabling Google Play services or Safety Core can break system functionality and security features.
- Many `setprop debug.*` properties may be ignored or restricted.
- Shizuku shell access is not equivalent to root.

Compatibility must be checked against the target Android version and vendor build. The user's target device is OnePlus 8 IN2019 running Android 11.

## Verification status

| Item | Status |
|---|---|
| DEX string presence | Recorded from prior extraction |
| Complete execution paths | Not yet verified |
| Dynamic arguments | Partially unknown |
| UI/button mapping | Not yet verified |
| vmtouch binary presence | Previously confirmed |
| Exact vmtouch invocation | Not yet verified |
| Packet SDK network behavior | Not yet verified |

Update these files only when further APK evidence confirms additional commands or execution paths.
