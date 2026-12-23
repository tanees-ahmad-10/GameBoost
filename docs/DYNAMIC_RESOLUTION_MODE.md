# Dynamic Resolution Mode

## Scope
Optional 75% logical display-resolution scaling for GameBoost. The feature is independent of the existing game-cleanup controller and must not change density, font scale, refresh rate, accessibility settings, partitions, firmware, or boot state.

## Current repository state
At initial integration, the repository contained only README.md. This document defines the integration contract; it does not claim that an Android application or device test already exists.

## Target
- Baseline device: OnePlus 8 IN2019, Android 11.
- Baseline native display: 1080 x 2400, physical density 450 DPI.
- Requested scale: 75%, giving 810 x 1800 for that baseline only.
- Runtime values must be detected. Never hard-code 1080 x 2400 as the native size.

## Architecture
- DisplayConfigurationReader: read physical display size/density and current wm overrides.
- DisplayConfigurationSnapshot: persist the exact pre-activation state before changing anything.
- ResolutionScalingManager: serialize ON/OFF operations and apply or restore only the size override.
- ResolutionRecoveryManager: retain the snapshot across process death/reboot and expose manual recovery.
- ShizukuCommandExecutor: execute supported shell commands only while Shizuku is authorized and connected.
- ResolutionScalingSettings: expose enable toggle, 75% level, detected original/current resolution, status and manual restore.

The module must integrate through interfaces rather than directly depending on GameBoost's game-cleanup implementation.

## Snapshot and apply sequence
1. Acquire a process-safe operation lock.
2. If a valid snapshot already exists, do not replace it.
3. Query wm size and wm density, and query physical display information using supported Android 11 shell output.
4. Parse physical size separately from any override. Record whether a size override existed and its exact value. Record density override state and value for verification/recovery.
5. Persist and flush the snapshot before applying a change.
6. Compute target width and height from detected physical dimensions, using integer rounding and validating positive even dimensions.
7. Verify the command is supported, then issue wm size WIDTHxHEIGHT.
8. Read back the configuration and confirm the size override matches the target. Confirm density did not change.
9. If apply fails or verification fails, attempt rollback from the persisted snapshot and report both errors if rollback also fails.

## Restore sequence
- If there was no original size override, issue wm size reset.
- If an original size override existed, restore that exact saved override with wm size WIDTHxHEIGHT.
- Do not issue a density command when density was not overridden.
- If an original density override existed and the observed density state changed unexpectedly, restore its saved override only as part of recovery.
- Verify the resulting state against the snapshot before deleting it.
- Keep the snapshot if restoration or verification fails so manual recovery remains possible.

## Crash and reboot recovery
Persist the snapshot in app-private durable storage before applying changes. On app startup, detect an outstanding snapshot and show a prominent recovery state. Do not automatically discard it. Offer a manual restore action. A boot receiver may attempt recovery only after Shizuku is available; otherwise retain the snapshot and show the recovery action when the app opens.

Android may reset display overrides during reboot depending on the device/build. Never assume that reboot restored the display; inspect the live state.

## Shizuku handling
- Require Shizuku permission before each operation.
- Handle binder death, service disconnection, permission revocation and command failures.
- Never mark the feature active based only on command exit status; verify the resulting display configuration.
- Do not fall back to root or silently request root.
- Do not run destructive or unrelated shell commands.

## UI states
- Applying resolution...
- Resolution scaling active.
- Restoring original resolution...
- Original resolution restored.
- Failed to apply / restore.
- Recovery required: saved original display configuration is available.

Settings:
- Enable Resolution Scaling: ON/OFF
- Scaling Level: 75% (initial fixed option)
- Original Resolution: dynamically detected
- Current Resolution: live queried configuration
- Restore Original Display: manual recovery action

## Testing checklist
1. Enable scaling and verify logical size.
2. Verify density, font scale, refresh rate and accessibility settings are unchanged.
3. Document UI layout changes caused by logical-size scaling.
4. Disable and verify exact size-override restoration.
5. Repeat ON/OFF cycles.
6. Revoke/disconnect Shizuku during apply and restore.
7. Force-stop the app and verify the persisted recovery path.
8. Reboot and verify recovery behavior.
9. Test while PUBG Mobile is already running.
10. Measure GPU load, frame time, temperature and power before/after; do not claim performance gains without measurements.

## PUBG rendering limitation
wm size changes Android's logical display size. It does not guarantee that PUBG Mobile's internal 3D render resolution becomes 75%. Any FPS, GPU workload, thermal or battery improvement must be measured on-device.