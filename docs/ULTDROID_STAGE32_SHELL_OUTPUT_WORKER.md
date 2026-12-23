# UltDroid 1.7 — Stage 32: Shell Output Worker Recovery

## Original DEX methods decoded
- `ShellCommandUtil.a(StringBuilder, ShizukuRemoteProcess)`
- `ShellCommandUtil.lambda$runCommand$0(StringBuilder, Process)`

## Confirmed worker behavior
The worker lambda:
1. Receives the shared output StringBuilder and a Process object.
2. Calls `ShellCommandUtil.readProcessOutput(Process)`.
3. Appends the returned text to the shared StringBuilder.
4. Catches an exception from output reading.
5. On failure, appends the text `Error reading process output: ` and the exception message.

The small synthetic method `ShellCommandUtil.a(StringBuilder, ShizukuRemoteProcess)` delegates to the worker lambda using the Shizuku remote process as a Process-compatible object.

## Consequence for reconstruction
The command executor's output collection is performed on a separate worker thread while the caller waits for process completion. A faithful implementation needs to preserve this worker/output relationship and exception reporting. The output reader reads standard output only; this worker does not establish separate stderr collection.

## Boundaries
- This is method-level DEX reference and call-flow recovery.
- Exact register-level control flow and all exception-table ranges are not represented in this summary.
- No claim is made that the process helper's internals have been recovered.

## Next
Trace the Shizuku process helper and the Run Shell Commands UI's button listeners, saved-command behavior and stop action.