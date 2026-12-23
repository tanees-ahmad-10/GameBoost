# UltDroid 1.7 — Stage 16: Dashboard Resource Reference Inventory

## Source inspected
The original extracted resource table inventory at `/mnt/data/ultdroid_re/STAGE14_RESOURCE_TABLE_DECODE.txt` was queried for Dashboard-specific IDs and app-owned drawable/color names. This stage does not claim to have decoded every attribute from the Dashboard binary XML.

## Verified symbolic references

### Dashboard layout
- `0x7f0c004a` — `layout/fragment_dashboard`

### Dashboard-specific view IDs present in the resource table
- `dashboard_commandManagerCard`
- `dashboard_extrasCard`
- `dashboard_fixDensityCard`
- `dashboard_forceStopAppsCard`
- `dashboard_howEverythingWorksCard`
- `dashboard_manageGamesCard`
- `dashboard_performanceCard`
- `dashboard_performancePercent`
- `dashboard_preloaderCard`
- `dashboard_quickCacheCleanupCard`
- `dashboard_ramCard`
- `dashboard_ramPercent`
- `dashboard_resolutionCard`
- `dashboard_resolutionPercent`
- `dashboard_runCommandsCard`
- `dashboard_storageCard`
- `dashboard_storagePercent`

### App-owned drawables present in the resource table
- `drawable/cardbackground`
- `drawable/cardbackground_applist`
- `drawable/cardbackground_stroked`
- `drawable/ic_dashboard`
- `drawable/ic_battery_saver`
- `drawable/ic_performance`
- `drawable/button_background`
- `drawable/button_gradient_background`
- `drawable/gradient_background`
- `drawable/gradient_background_rounded`
- `drawable/rounded_corners`
- `drawable/rounded_corners_black`
- `drawable/rounded_corners_extras`
- `drawable/rounded_corners_orange_commands`

### App-owned colors previously resolved
- `color/backgroundaccent` — `#FF010101`
- `color/backgroundaccent_transparent` — `#55282828`
- `color/cardcolor` — `#FF161618`
- `color/cardcolor_revamped` — `#FF1A1A1A`
- `color/center_gold` — `#FFF97729`

## What this establishes
The original resource table provides stable symbolic IDs for key Dashboard cards and identifies a set of app-specific drawable and color resources that can be used when reconstructing the UI. The names indicate the original app has custom card backgrounds, gradients, rounded-corner assets and dashboard/performance icons.

## What remains unresolved
This inventory does not establish which drawable or color is assigned to each individual Dashboard view. It also does not recover the actual dimension values, text sizes, font weights, margins, padding, constraints, or style inheritance for every view. Those require parsing the Dashboard binary XML's typed attributes and resolving references recursively through the resource table.

## Next
1. Parse every start-element attribute in `layout/fragment_dashboard`.
2. Resolve each resource reference to its symbolic ID.
3. Decode dimensions, colors, strings, booleans, integers and style references.
4. Follow drawable aliases and inspect the referenced drawable XML/image assets.
5. Produce a per-view specification with source evidence, without guessing unresolved values.

## Status
- Resource symbol inventory: complete for the listed entries.
- Per-view attribute-to-resource mapping: pending.
- Complete Dashboard layout specification: pending.
- Pixel-accurate reconstruction: pending.
- Replacement APK: not built; original APK unchanged.
