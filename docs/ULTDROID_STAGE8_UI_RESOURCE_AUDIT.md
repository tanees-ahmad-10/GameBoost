# Stage 8 — UltDroid 1.7 UI Resource Audit

## Scope
This stage inventories the extracted resource directory from the uploaded UltDroid 1.7 APK. It does not claim to reconstruct or render the original screens.

## Extracted resource counts
The extracted `apk_contents/res` directory contains 770 files:

| Type | Count |
|---|---:|
| XML | 519 |
| PNG | 184 |
| WebP | 60 |
| TTF fonts | 3 |
| Files without extension | 4 |

A local image-decoding pass successfully opened 244 image files. This includes PNG and WebP resources; the count is based on successful image decoding, not just file extensions.

## Resource naming
Most resource filenames are short or obfuscated (for example, two-character names). The extraction also contains a binary `resources.arsc` table. Therefore filenames alone are insufficient to reliably identify each drawable, layout, string, or style.

## UI feature inventory from DEX identifiers
The previously recovered UI class/binding identifiers include:
- DashboardFragment / FragmentDashboardBinding
- ManageGamesFragment / FragmentManageGamesBinding
- OptimizeGamesFragment / FragmentOptimizeGamesBinding
- PerformanceFragment / FragmentPerformanceBinding
- BatterySaverFragment / FragmentBatterySaverBinding
- CacheCleanerFragment / FragmentCacheCleanerBinding
- PreloaderFragment / FragmentPreloaderBinding
- ForceStopAppsFragment / FragmentForceStopAppsBinding
- DriverChangerFragment / FragmentDriverChangerBinding
- ChangeRendererFragment / FragmentChangeRendererBinding
- ChangeResolutionFragment / FragmentChangeResolutionBinding
- CommandManagerFragment / FragmentCommandManagerBinding
- ExtrasFragment / FragmentExtrasBinding
- HowEverythingWorksFragment / FragmentHowEverythingWorksBinding

These identifiers establish that corresponding classes/bindings are present in the DEX, but do not by themselves establish exact screen appearance or navigation behavior.

## What remains required for faithful UI reconstruction
1. Decode `resources.arsc` to map resource IDs to resource names and values.
2. Decode binary XML resources to recover layout hierarchy, view attributes, constraints, text and drawable references.
3. Map each layout and drawable to its DEX binding class.
4. Render recovered layouts and compare against screenshots from the original app where available.
5. Preserve original colors, typography, spacing, icons, dialogs and navigation; do not invent missing design details.

## Tooling limitation
The current working environment did not have JADX, Apktool, aapt/aapt2, or dexdump available during this audit. No successful binary XML/resource-table decoding or source decompilation is claimed.

## Current conclusion
The APK contains a substantial UI resource set, but the original screens have not yet been faithfully rendered. The next technical dependency is a working Android resource decoder (aapt2/Apktool) and DEX decompiler (JADX).

The original APK remains unchanged. No replacement APK has been built.
