# UltDroid 1.7 — Stage 31: Shell Command Execution Path

## Confirmed call chain

Original DEX instructions establish this path:

1. `ShellCommandUtil.runCommand(String)` builds a shell argument array using `sh`, `-c`, and the supplied command.
2. It passes the argument array to `f0.f.a(String[])`.
3. That helper returns `rikka.shizuku.ShizukuRemoteProcess`.
4. A worker thread is started to collect process output.
5. The caller waits for the remote process with `waitFor()` and waits for the worker thread with `join()`.
6. The remote process is destroyed on completion and exceptional paths.
7. The method returns accumulated output or a generated error string.

## Output collection

`ShellCommandUtil.readProcessOutput(Process)` uses:
- `Process.getInputStream()`
- `InputStreamReader`
- `BufferedReader.readLine()`
- `StringBuilder`

It appends newline separators and closes the reader. The decoded method specifically reads standard output; stderr handling is not established by this method.

## Error handling evidence

The method's string references and invokes show handling for:
- Non-zero exit code: `Command failed with exit code: `
- General failure: `Error: `
- Thread interruption: `Thread interrupted: `

It interrupts the current thread when interrupted and destroys the remote process in cleanup paths.

## Safety / compatibility implications

- This execution path requires an active Shizuku service and an authorized Shizuku permission grant.
- It is not a root shell by default. On the target OnePlus 8 IN2019, Shizuku running under shell UID 2000 remains shell-level access unless the service itself has a separately elevated identity.
- A reconstruction must preserve the original permission gate and must not silently replace Shizuku execution with unrestricted root execution.
- Long-running command cancellation and process cleanup must be preserved.

## Remaining unknowns
- The internals of obfuscated helper `f0.f.a(String[])`.
- The worker lambda's exact output stream and error stream behavior.
- Whether command timeout or additional process flags are set in the helper.
- Exact mapping of UI command buttons to this utility.

## Next
Decode the obfuscated Shizuku process helper and worker lambda, then trace the command manager and run-shell screen handlers.