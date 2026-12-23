# UltDroid 1.7 — Stage 30: DEX Reference Resolution for Shell and Shizuku

## Directly decoded from original classes.dex
Decoded method, field and string references used by the code-item instruction streams extracted in Stages 28–29.

## ShellCommandUtil.runCommand(String)

Confirmed references:
- Creates a `StringBuilder` for accumulated output/errors.
- Constructs a shell command argument array containing the strings `sh` and `-c`.
- Calls obfuscated helper `Lf0/f;.a([Ljava/lang/String;)`, whose return type is `rikka.shizuku.ShizukuRemoteProcess`.
- Starts a worker `Thread`.
- Calls `ShizukuRemoteProcess.waitFor()`.
- Calls `Thread.join()`.
- Reads the output builder.
- Calls `ShizukuRemoteProcess.destroy()` on normal and exceptional paths.
- On interruption, calls `Thread.currentThread().interrupt()`.
- Builds error text using strings:
  - `Command failed with exit code: `
  - `Error: `
  - `Thread interrupted: `

This establishes that the command utility launches a Shizuku remote process using a shell command array and waits for process/thread completion. The exact helper internals and command output stream wiring require decoding the helper and worker lambda methods.

## ShellCommandUtil.readProcessOutput(Process)

Confirmed references:
- `Process.getInputStream()`
- `InputStreamReader`
- `BufferedReader`
- `BufferedReader.readLine()`
- `StringBuilder.append()`
- Appends newline separators.
- Closes the BufferedReader, including a suppressed-exception cleanup path.

This method reads the process standard output stream line by line. This code-item does not show a corresponding stderr stream read in this method.

## MainActivity.checkBinderStatus()

Confirmed reference:
- Reads field `Lf0/f;.a` of type `android.os.IBinder`.
- Calls `IBinder.pingBinder()`.
- Returns the boolean result through the method's boolean return type.

This is a binder liveness check, not a root check.

## MainActivity.requestShizukuPermission()

Confirmed references:
- Checks whether package `moe.shizuku.privileged.api` is installed.
- Checks permission string `moe.shizuku.manager.permission.API_V23` using `Context.checkSelfPermission()`.
- If the permission is already granted, shows `Permission is already granted`.
- If Shizuku is not installed, shows `Please install Shizuku first to proceed.` and calls the Shizuku installation-check flow.
- Invokes `showShizukuPermissionDialog()` in the branch that proceeds to the permission dialog.

The permission request itself and the dialog's user-facing instructions are in separate methods and need further code-item decoding.

## MainActivity.updateBinderStatusTextView()

Confirmed references:
- Finds view ID `binder_status_appbartext`.
- Calls `checkBinderStatus()`.
- Updates view visibility and FAB icon/background tint.
- Uses status string `Shizuku is not running` in the non-running branch.
- Applies original color resources `orangered`, `white`, and `neon_orange`.

## MainActivity.startBinderStatusUpdates()

Confirmed references:
- Reads `handler` and `binderStatusRunnable`.
- Calls `Handler.post(Runnable)`.

## Boundaries
- Shizuku's binder liveness is distinct from permission state.
- Shizuku remote process execution is not proof of root. It uses the identity granted by the Shizuku service.
- The obfuscated helper `f0.f.a(String[])` still needs its own implementation decoded.
- No assumptions are made about the command worker's stderr handling or exact exit-code formatting beyond referenced strings and calls.

## Next
Decode `f0.f.a(String[])`, the worker lambda, the permission dialog's request method, and the periodic binder-status runnable.