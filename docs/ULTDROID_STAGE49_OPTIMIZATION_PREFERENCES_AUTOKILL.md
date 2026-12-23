# UltDroid 1.7 — Stage 49: Optimization Preferences and Auto-Kill Receiver

## Preference writes recovered from original DEX

### Force-stop selection
`OptimizeGamesFragment$1.onItemSelected()`:
- Updates the fragment's selected integer through its synthetic accessor.
- Writes the selected integer to SharedPreferences key `ForceStopAppSelection`.
- Calls `SharedPreferences.Editor.apply()`.
- Updates the visibility of a related view.

The preference file is supplied to the listener through its constructor; this method does not itself reveal the file name.

### Downscale setting
`OptimizeGamesFragment$3.onProgressChanged()`:
- Displays `Downscale Factor: DISABLE` when the selected progress is at the maximum.
- Otherwise formats a float using `Locale.US` and `Downscale Factor: %.2f`.
- Writes the progress integer to preference key `DownscaleProgress` and applies the change.

The exact float conversion is present in the instruction stream but requires full arithmetic opcode decoding before documenting its formula.

### Selected game
`OptimizeGamesFragment$4.onItemSelected()`:
- Gets the selected AppModel from the AdapterView.
- Reads its package name.
- Updates the fragment's selected-package field.
- Writes the package string to preference key `SelectedGamePackage`.
- Applies the preference and updates a related view's visibility.

### Auto-kill receiver
`OptimizeGamesFragment$AutoKillReceiver.onReceive()`:
1. Opens SharedPreferences file `GamePrefs`.
2. Writes boolean `false` to `AutoKillEnabled`.
3. Obtains NotificationManager and cancels notification ID 1001.
4. Displays toast `Auto-kill service stopped`.

This receiver is a stop/disable path. Its inspected body does not show a force-stop loop or process-killing command.

## Implementation constraints
- Preserve exact preference keys and value types.
- Do not reinterpret the AutoKillReceiver as the worker that kills apps; the inspected code disables the feature and cancels its notification.
- Do not implement the downscale formula until the arithmetic instruction sequence is decoded accurately.
- Do not assume the preference file for the first two listeners from this method alone.

## Evidence boundary
This report records constants, field references and calls explicitly resolved in the extracted original DEX instruction listing. It does not claim to have decoded all callback control flow or the AutoKill service's separate implementation.