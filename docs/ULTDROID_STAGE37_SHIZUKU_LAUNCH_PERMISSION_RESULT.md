# UltDroid 1.7 — Stage 37: Shizuku Launch and Permission Result Handling

## Launch behavior
Decoded `MainActivity.launchShizukuApp()`:
- Obtains PackageManager.
- Requests a launch Intent for `moe.shizuku.privileged.api`.
- Starts the activity if an Intent is available.
- If the package is absent, shows `Shizuku app is not installed.`
- Logs a launch failure with tag `ShizukuLauncher` and message `Failed to launch Shizuku app`.

## Permission-result behavior
Decoded `MainActivity.onRequestPermissionResult(int, int)` references:
- `Tap wifi square again to check permission`
- `Shizuku permission denied`
- `changeFabIcon()`

The method branches on its integer arguments and updates the UI/feedback. The precise numeric request code and all branch semantics must be read alongside the original Shizuku wrapper and callback registration; they are not assumed here.

## Reconstruction implications
- Keep the original Shizuku package ID.
- Do not silently redirect to another manager package.
- Preserve the permission-denied feedback and the prompt to tap the status/FAB control again.
- Keep manager installation, binder connection and runtime permission as separate states.

## Limits
This stage does not claim the complete permission callback contract or numeric request code has been recovered.