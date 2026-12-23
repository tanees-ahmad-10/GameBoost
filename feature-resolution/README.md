# Dynamic Resolution core

This directory contains the platform-independent resolution state machine for GameBoost.

## Integration still required
The repository did not contain an Android application when this feature was added. The Android host must provide:

1. A Shizuku-backed implementation of ShizukuCommandExecutor.
2. A durable DisplaySnapshotStore (for example DataStore or an atomic app-private file).
3. Settings UI and lifecycle/recovery wiring.
4. Instrumented tests on the target OnePlus 8 IN2019 / Android 11.

Do not wire the feature to a fake executor or in-memory-only snapshot store in production.

## Safety
The manager saves the original configuration before applying the new size, never overwrites an existing snapshot, changes only wm size, verifies density, and retains the snapshot if restore cannot be verified.

The feature changes Android logical display size, not PUBG's guaranteed internal 3D render resolution. Performance claims require device measurements.
