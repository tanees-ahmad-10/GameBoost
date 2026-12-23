# UltDroid 1.7 — Stage 15: Dashboard Resource Symbol Inventory

## Resource references resolved
Using the decoded resource table from Stage 14, the Dashboard's numeric references can now be connected to symbolic names.

### Dashboard layout
- `0x7f0c004a` → `layout/fragment_dashboard`

### Dashboard view IDs
The resource table contains these original Dashboard IDs:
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

### App-specific color resources
- `color/backgroundaccent` = `#FF010101`
- `color/backgroundaccent_transparent` = `#55282828`
- `color/cardcolor` = `#FF161618`
- `color/cardcolor_revamped` = `#FF1A1A1A`
- `color/center_gold` = `#FFF97729`

### Dashboard-related drawable names present in the table
- `drawable/cardbackground`
- `drawable/cardbackground_applist`
- `drawable/cardbackground_stroked`
- `drawable/ic_dashboard`
- `drawable/ic_battery_saver`
- `drawable/ic_performance`

## Interpretation
The resource names establish the original Dashboard's card and indicator identity and confirm a dark card palette with an orange/gold accent. The IDs also provide stable targets for matching decoded binary XML attributes to the original view names.

## Limits
This inventory does not claim that all Dashboard resource references have been resolved. Some XML attributes point to styles, theme attributes, dimensions, drawable aliases, or configuration-specific resources. The exact drawable appearance and dimension values still require resolving their entries and decoding the referenced binary XML/drawable resources. It is not a pixel-perfect UI reconstruction.

## Next
Resolve every resource ID actually referenced by `layout/fragment_dashboard`, including:
- view IDs,
- dimensions and margins,
- text sizes and text colors,
- card backgrounds and icons,
- styles and theme attributes.

Then generate a structured Dashboard reconstruction specification with hierarchy, symbolic attributes, and source asset references.

## Status
- Dashboard layout resource name: resolved.
- Original Dashboard view ID names: resolved for listed IDs.
- App-specific color values: resolved.
- Full per-view attribute mapping: pending.
- Pixel-perfect rendering: pending.
- Replacement APK: not built; original APK unchanged.
