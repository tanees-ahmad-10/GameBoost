# UltDroid 1.7 — Stage 46: RAM Cleanup and Pre-RAM Execution Trace

## Evidence inspected
This stage examines the extracted original DEX instruction listings in `STAGE45_46_DISASSEMBLY.txt`, specifically:
- `OptimizeGamesFragment.cleanRAM(int, Runnable)`
- `OptimizeGamesFragment.executePreRamCommands(Runnable)`

The listing resolves the invoked class constructors and Android threading calls, but its lightweight decoder does not correctly decode every instruction format. Findings below are therefore limited to references and call structure that are explicitly resolved in the listing.

## cleanRAM(int, Runnable): verified call structure
The method:
1. Reads the fragment's `mainHandler` field.
2. Constructs an instance of synthetic class `k1` with the fragment and an integer argument.
3. Posts that object to the main Handler using `Handler.post(Runnable)`.
4. Constructs an instance of synthetic class `s1` with the fragment, an integer argument, the supplied `Runnable`, and another integer argument.
5. Wraps the `s1` object in a `Thread`, then calls `Thread.start()`.

### What can be concluded
The method dispatches work through a main-thread Handler and a separately started worker thread. The worker's implementation is not present in this method body; it is delegated to synthetic class `s1`.

### What cannot yet be concluded
The method body alone does not identify the shell commands, which processes are targeted, whether exclusions are applied, whether the integer arguments represent modes or progress values, or whether the supplied callback is called on success/failure.

## executePreRamCommands(Runnable): verified call structure
The method:
1. Reads `mainHandler`.
2. Constructs synthetic class `k1` with the fragment and an integer argument.
3. Posts it through `Handler.post(Runnable)`.
4. Constructs synthetic class `j1` with an integer argument, the fragment and the supplied callback.
5. Wraps the `j1` instance in a `Thread` and starts it.

### What can be concluded
Pre-RAM work is delegated to a separate worker class `j1`, with a Handler-posted UI-side task and a worker thread. The method itself does not contain the actual pre-RAM command strings.

## Reconstruction decision
Do not implement RAM cleanup or pre-RAM commands from these wrapper methods alone. Reproducing only the visible wrapper would omit the behavior delegated to `s1` and `j1`.

## Decoder limitation and next step
The current listing contains malformed interpretations of some multi-unit DEX instructions, so it is not suitable for inferring complete control flow or register values. Next work must locate and extract the code items for synthetic classes `s1`, `j1` and `k1`, then disassemble their constructors and `run()` methods with correct opcode widths and reference resolution. Only then can the exact RAM/pre-RAM command sequence and callback behavior be established.