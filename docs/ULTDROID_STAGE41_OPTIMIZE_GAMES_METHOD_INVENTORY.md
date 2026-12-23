# UltDroid 1.7 — Stage 41: Optimize Games Method Inventory

## Direct source
Original `classes.dex` method-definition index at `STAGE26_DEX_METHOD_INDEX.txt`, cross-checked against original DEX string identifiers.

## Confirmed OptimizeGamesFragment methods

### Game launch and optimization flow
- `executeGameLaunch()`
- `executePreRamCommands(Runnable)`
- `handleCancellation(Runnable)`
- `handleInvalidSelection(Runnable)`
- `checkCommandSupport()`
- `cleanRAM(int, Runnable)`

### Exclusion and device capability
- `getCombinedExcludePatterns()`
- `getUserExcludePatterns()`
- `getHighestRefreshRate()`
- `isRootAvailable()`

### UI and state helpers
- `createNotificationChannel()`
- `blendColors(int, int, float)`
- `getInterpolatedColor(int)`
- Additional generated callback methods for views, toggles, runnable completion and progress updates.

## Verified string constants in original DEX
- `SelectedGamePackage`
- `Downscale Factor: %.2f`
- `Downscale Factor: DISABLE`

These constants show that the optimization component includes a selected-game preference identifier and user-facing downscale-factor text. They do not, by themselves, establish the full settings schema or command behavior.

## Important compatibility boundary
The existence of `isRootAvailable()` means the original Optimize Games component explicitly contains a root-availability check. Do not assume all optimization actions run through Shizuku or that shell UID 2000 satisfies this check. Each branch must be recovered from its method body before implementing it.

## What remains unverified
- Exact selected-game launch behavior.
- The commands and ordering in pre-RAM actions.
- Root versus Shizuku branch conditions.
- Downscale/fps overlay command formatting and reset behavior.
- Cancellation and invalid-selection UI transitions.
- Notification channel purpose and user-visible notifications.

## Next
Decode the method bodies for `isRootAvailable()`, `checkCommandSupport()`, `executePreRamCommands()` and `executeGameLaunch()`, then trace their helper calls and command constants.