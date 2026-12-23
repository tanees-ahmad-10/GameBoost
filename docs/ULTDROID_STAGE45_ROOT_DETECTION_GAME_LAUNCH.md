# UltDroid 1.7 — Stage 45: Root Detection and Game Launch Command Recovery

## Source and method-level evidence
This report is based on instruction bytes extracted from the original APK's `classes.dex`, then resolving DEX method, field and string references.

### Root availability check
Method: `OptimizeGamesFragment.isRootAvailable()` (code offset `0x3b2f48`).

Resolved string constants and method calls show this sequence:
1. Call `ShellCommandUtil.runCommand("which su")`.
2. Trim the returned string and check whether it is empty.
3. If no path was returned, call `ShellCommandUtil.runCommand("su -c id")`.
4. Check whether the output contains `"uid=0(root)"`.
5. Return the resulting boolean.

**Interpretation:** the app checks for a discoverable `su` executable and then verifies whether invoking `su -c id` yields UID 0. Shizuku shell UID 2000 does not satisfy this check by itself. This method does not grant root; it only probes for it.

### Game launch path
Method: `OptimizeGamesFragment.executeGameLaunch()` (code offset `0x3b3f1c`).

Resolved constants include the original command template:

```sh
/system/bin/cmd device_config put game_overlay "%s" mode=2,downscaleFactor="%s",fps="%.0f":mode=3,downscaleFactor="%s",fps="%.0f" && /system/bin/cmd game mode performance "%s"
```

The same method contains a launch-activity resolution command assembled with the selected package:

```sh
cmd package resolve-activity --brief <selected-package> | tail -n 1
```

If an activity string is returned, the method assembles:

```sh
am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n <resolved-component>
```

The method also contains the failure message: `Failed to resolve game activity!`

**Interpretation:** the method configures Android's game overlay for the selected package (two game modes with downscale/FPS parameters), requests performance game mode, resolves the launch activity, then starts the resolved launcher component. The template is a recovered original string; exact runtime argument values and branch timing should be confirmed by complete control-flow disassembly before reproducing.

## Safety and compatibility notes
- These commands are original app behavior, not a recommendation to run them manually.
- Availability and permissions vary by Android build. A command may fail on Android 11 or on a device without the required privileged access.
- Do not assume Shizuku shell can perform every operation. The root check specifically looks for UID 0.
- Do not apply these commands to a live device as part of reconstruction testing without explicit safeguards.

## Disassembly limitation
The current lightweight decoder resolves key string and method references, but it is not yet a full verifier-grade DEX disassembler. Some control-flow and register details still require a complete opcode-format implementation. This report therefore limits claims to directly resolved strings and referenced calls; it does not claim complete source reconstruction.

## Next
Continue resolving the rest of `executeGameLaunch()`, especially downscale calculation, selected game parameters, launch scheduling and error branches. Then decode `cleanRAM()` and `executePreRamCommands()` before implementing optimization behavior.