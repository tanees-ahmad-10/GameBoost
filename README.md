# GameBoost

Android game utility project. The repository now contains an Android application host, a first Clear RAM bulk force-stop implementation, and the Dynamic Resolution Mode feature foundation.

## Clear RAM (first feature)
- Scans installed packages through Shizuku shell access.
- Lets the user choose a launchable app/game to protect.
- Force-stops other eligible packages for Android user 0.
- Protects GameBoost, Shizuku Manager, the selected app, Android core services, and all `com.oneplus.`, `com.qualcomm.`, and `com.qti.` packages.
- Checks whether the selected app already has a process; launches it after cleanup only when it was not running.
- This is package force-stop, not a guaranteed RAM-freeing operation. Force-stop can interrupt notifications, background sync, alarms, VPNs, and other app work. The current implementation does not yet include a Quick Settings tile.

## Dynamic Resolution Mode
- Optional 75% logical display-size scaling calculated from detected physical display dimensions.
- Shizuku UserService command adapter restricted to display size/density queries and size apply/reset.
- Durable app-private snapshot storage, written before applying a display override.
- Exact size override restoration, with verification of original density state.
- Recovery snapshot is retained if Shizuku disconnects or restoration cannot be verified.
- Settings screen with enable toggle, detected original/current resolution, status and manual restore.
- Unit tests for 75% sizing, no-override reset, pre-existing override restoration and repeated activation.

## Build status
GitHub Actions runs unit tests and builds a debug APK. Check the Actions tab for the current result and download the APK artifact from a successful run.

## Important limitations
- The repository is an early app foundation, not yet a full GameBoost release or tested on the OnePlus 8 IN2019.
- Recovery after reboot requires Shizuku to be started again on non-root ADB-backed setups; the saved snapshot remains in app storage until restoration is verified.
- wm size changes Android logical display dimensions. It does not guarantee that PUBG Mobile renders its 3D scene at 75%. No FPS, GPU, temperature or battery improvement is claimed without device measurements.
- Density is queried for verification but never changed by this feature.

See [Dynamic Resolution Mode design and safety requirements](docs/DYNAMIC_RESOLUTION_MODE.md).