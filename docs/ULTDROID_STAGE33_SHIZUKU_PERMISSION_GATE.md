# UltDroid 1.7 — Stage 33: Shizuku Permission Gate and Binder Status Logic

## MainActivity permission gate — confirmed original behavior
The decoded `requestShizukuPermission()` method:
1. Checks whether the Shizuku manager package `moe.shizuku.privileged.api` is installed.
2. Reads the app's `shizukuRequired` boolean field.
3. Checks the runtime permission `moe.shizuku.manager.permission.API_V23` with `Context.checkSelfPermission()`.
4. If the permission is already granted, shows a toast: `Permission is already granted`.
5. If the app is not installed, invokes the Shizuku installation-check flow and displays: `Please install Shizuku first to proceed.`
6. Otherwise, proceeds to the custom Shizuku permission dialog.

## Binder status — confirmed original behavior
- `checkBinderStatus()` calls `IBinder.pingBinder()` on the stored Shizuku binder.
- `startBinderStatusUpdates()` posts the stored status Runnable to the stored Handler.
- `updateBinderStatusTextView()` updates the app-bar status view and FAB/icon appearance.
- The non-running state displays `Shizuku is not running`.

## Important distinction
The permission gate, binder liveness and command execution are three different states:
- Manager app installed.
- Shizuku permission granted.
- Binder connected/alive.

A reconstruction must not collapse these into one boolean or imply that binder liveness means root access. The Shizuku shell process runs with the service's granted identity.

## Not yet recovered
- The exact API call used by the dialog's request button.
- The request code and callback handling.
- Binder status update interval and stop/remove callback details.
- All user-facing dialog text and button wiring.

## Next
Decode the Shizuku dialog button listeners and `onRequestPermissionResult`, then trace the Run Shell Commands screen's command controls.