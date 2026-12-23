# UltDroid 1.7 — Stage 34: Run Shell Commands Button Handlers

## Direct DEX instruction evidence
Decoded the original RunShellCommands listener lambdas and their call targets.

### Run button
The run-button handler:
1. Reads the `commandInput` EditText field.
2. Calls `getText()`.
3. Converts the Editable to String.
4. Calls `trim()`.
5. Checks `String.isEmpty()`.
6. If non-empty, calls `runShellCommand(String)`.

This confirms blank/whitespace-only input is not submitted by this handler.

### Stop button
The stop-button handler calls `stopRunningCommand()`.

### Clear Output button
The clear-output handler calls `clearOutputLines()`.

### Listener registration
`setButtonListeners()` attaches three click listeners to the original fields:
- `runButton`
- `stopButton`
- `clearOutputButton`

## Implementation implications
The reconstruction must preserve the original three controls and their distinct actions. It must trim the command input before execution and avoid dispatching empty commands. Stop and clear are separate operations.

## Scope
This report confirms method call relationships and input handling from DEX instructions. It does not infer the visual labels, exact enabled/disabled state or complete output formatting beyond the separately decoded methods.