# UltDroid 1.7 — Stage 36: Shizuku Permission Dialog Action

## Direct DEX instruction evidence
Decoded `MainActivity.lambda$showShizukuPermissionDialog$10(AlertDialog, View)`, the positive action handler associated with the Shizuku permission dialog.

### Binder transaction path
The handler:
- Reads the Shizuku service wrapper/binder reference from the original helper field.
- Obtains two Android Parcel instances.
- Writes the interface token `moe.shizuku.server.IShizukuService`.
- Writes an integer argument to the request Parcel.
- Calls `IBinder.transact()` using the service wrapper's stored transaction code.
- Reads the reply exception state.
- Recycles both Parcel instances on normal and exceptional paths.
- Dismisses the dialog on successful transaction.
- If the binder has not been received, throws/handles the message `binder haven't been received`.
- In the inactive/error path, shows `Shizuku is not activated. Please activate Shizuku and try again.` and calls `launchShizukuApp()`.

## Important distinction
This is an explicit Binder IPC transaction to the Shizuku service, not a call that independently elevates the app to root. The integer argument and transaction code are sourced from wrapper fields; they should be resolved from the helper class before documenting their numeric values.

## Limits
The helper wrapper fields and service transaction constants are not yet fully decoded. Do not hardcode an assumed permission request code in a reconstruction until those values and the companion callback path are recovered.