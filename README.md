# GameBoost

Android game utility project. The repository currently contains the initial Dynamic Resolution Mode core and its integration/safety documentation.

## Features in repository

### Dynamic Resolution Mode (core added)
- Calculates a 75% target from detected physical display dimensions.
- Reads the current size and density configuration through allow-listed wm size and wm density queries.
- Persists the original configuration through a host-provided snapshot store before applying a size override.
- Does not issue density-changing commands.
- Restores with wm size reset when no original size override existed, or restores the exact saved override.
- Keeps recovery data when restoration cannot be verified.

**Important:** this is the platform-independent core, not yet a complete installable Android app. The Android host still needs a real Shizuku command adapter, durable snapshot storage, settings UI, lifecycle recovery wiring, Gradle project setup and device testing. No PUBG FPS, GPU, thermal or battery improvement is claimed.

See [Dynamic Resolution Mode design and safety requirements](docs/DYNAMIC_RESOLUTION_MODE.md) and [feature module integration notes](feature-resolution/README.md).