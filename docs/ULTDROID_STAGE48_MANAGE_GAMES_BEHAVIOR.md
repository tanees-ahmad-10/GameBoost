# UltDroid 1.7 — Stage 48: Manage Games Persistence and Installed-App Loading

## Source-derived behavior

### Installed-app enumeration
The original `ManageGamesFragment$LoadAppsTask.getLaunchableApps()` method:
1. Gets the fragment context and its PackageManager.
2. Calls `getInstalledApplications(0)`.
3. Iterates over the returned ApplicationInfo list.
4. For each entry, reads `ApplicationInfo.packageName`.
5. Calls `PackageManager.getLaunchIntentForPackage(packageName)`.
6. Reads the app label with `loadLabel(PackageManager)`.
7. Reads the icon with `loadIcon(PackageManager)`.
8. Constructs an `AppModel(packageName, label, icon)` and adds it to the result list.

The method's branch skips entries whose launch intent is null. Therefore the list is based on installed applications that have a launch intent, not every installed package.

### Added-game persistence
`ManageGamesFragment.getAddedGamesFromPreferences()` resolves:
- SharedPreferences file: `GamePrefs`
- Key: `AddedGames`
- Value type: String
- Deserialization: Gson using a TypeToken-backed generic type
- Empty/missing string path: creates an empty ArrayList

`handleAppSelection(AppModel)`:
- Gets the model's package name.
- Calls `isGameAlreadyAdded(packageName)`.
- If not already present, adds the AppModel to `addedGames`, notifies the adapter, saves preferences, reloads the displayed added-game list, and shows a toast using the app label plus ` added`.
- If already present, does not add it and shows a toast using the label plus ` already added`.

`isGameAlreadyAdded` iterates the current added-games list and compares each model's package name with the supplied package name using String.equals.

### Added-game display
`loadAddedGames()`:
- Replaces `addedGames` with the list returned by `getAddedGamesFromPreferences()`.
- Constructs an AppAdapter with the current context, added-games list and selected-position set.
- Assigns that adapter to the games ListView.

### Selection-mode behavior
`enterSelectionMode()` sets the selection-mode boolean, changes visibility of the add/remove controls, notifies the adapter and displays the toast `Select games to remove`.
`exitSelectionMode()` clears the selected-position set, updates control visibility and notifies the adapter.

## Compatibility / implementation notes
- Preserve the exact SharedPreferences name and key.
- Preserve package-name equality as the duplicate criterion.
- Preserve launchable-app filtering; do not display non-launchable packages as selectable games.
- Gson serialization shape should be verified against the original AppModel and save method before implementation; this stage confirms the read path and model list but does not invent a JSON schema.
- Do not treat the selection set as persisted: the inspected methods show it being cleared on exit, while no evidence here establishes persistent selection.

## Evidence boundary
Claims above are limited to the resolved method calls, field references, constants and branch targets in the extracted DEX listing. No assumptions are made about uninspected adapter rendering or the exact JSON field layout.