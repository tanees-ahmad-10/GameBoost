# UltDroid 1.7 — Stage 40: Manage Games Method Inventory

## Direct source
Original `classes.dex` method-definition index at `STAGE26_DEX_METHOD_INDEX.txt`, cross-checked against the original DEX string inventory.

## Confirmed methods in ManageGamesFragment

### Game list and persistence
- `getAddedGamesFromPreferences()`
- `loadAddedGames()`
- `loadInstalledApps()`
- `saveAddedGamesToPreferences()`
- `getLaunchableApps()` (referenced by the app-loading task's named method inventory)

### Selection and management
- `enterSelectionMode()`
- `exitSelectionMode()`
- `handleAppSelection(AppModel)`
- `isGameAlreadyAdded(String)`
- `removeGame(int)`
- `toggleSelection(int)`
- `updateRemoveButtonState()`
- `showAppSelectionDialog(ArrayList)`
- `showMultiRemoveConfirmationDialog()`

### UI setup and lifecycle
- `initializeViews(View)`
- `setupListView()`
- `onCreateView(LayoutInflater, ViewGroup, Bundle)`

## Original preference identifiers
The DEX string pool contains:
- `AddedGames`
- `AddedGameCount`

These are verified string constants in the original DEX. Their exact read/write call sites and preference-file name must be established by decoding the corresponding methods before implementing persistence.

## What this stage establishes
The original Manage Games component has distinct methods for installed-app discovery, saved-game loading/persistence, app selection, multi-selection, removal confirmation and remove-button state. The app is not simply a static list.

## What remains unverified
This inventory alone does not establish the app query filters, ordering, preference storage type, exact dialog text, package launchability rules or the precise effect of each selection callback. Those require instruction-level decoding of the listed methods.

## Next
Decode the ManageGamesFragment methods and the app-loading task, then recover exact package filtering, game add/remove persistence and selection transitions.