# UltDroid 1.7 — Stage 14: Resource Table Name Resolution

## Result
A custom parser successfully decoded the package's type and key string pools and walked its resource type chunks.

## Verified results
- Package: `com.droideverything.ultdroid`
- Package ID: `0x7f`
- Resource types recovered: 21 string slots (19 named types plus two unused/unknown slots).
- Key string pool entries: 5,163.
- Resource entries enumerated across configurations: 14,742.
- Original layout resource IDs resolved, including:
  - `0x7f0c004a` → `layout/fragment_dashboard`
  - `0x7f0c0045` → `layout/fragment_battery_saver`
  - `0x7f0c0046` → `layout/fragment_cache_cleaner`
  - `0x7f0c0047` → `layout/fragment_change_renderer`
  - `0x7f0c0048` → `layout/fragment_change_resolution`
  - `0x7f0c0049` → `layout/fragment_command_manager`
  - `0x7f0c004c` → `layout/fragment_extras`
  - `0x7f0c004d` → `layout/fragment_force_stop_apps`
  - `0x7f0c004e` → `layout/fragment_how_everything_works`
  - `0x7f0c004f` → `layout/fragment_manage_games`
  - `0x7f0c0050` → `layout/fragment_optimize_games`
  - `0x7f0c0051` → `layout/fragment_performance`
  - `0x7f0c0052` → `layout/fragment_preloader`
  - `0x7f0c0053` → `layout/fragment_run_shell_commands`
  - `0x7f0c001d` → `layout/activity_main`
- Original named resources also resolved in other types, including:
  - `color/cardcolor` = `#161618`
  - `color/cardcolor_revamped` = `#1A1A1A`
  - `drawable/cardbackground`
  - `drawable/cardbackground_applist`
  - `drawable/cardbackground_stroked`
  - `drawable/ic_dashboard`
  - `drawable/ic_battery_saver`
  - `drawable/ic_performance`

## Parser scope and caveats
The parser decodes package string pools, type/key names, type-spec/type chunks, resource IDs and basic entry value records. It is a custom first-pass parser, not a full replacement for aapt2 or Apktool. Some values are references or complex bags and need recursive resolution; configuration variants must be handled separately. This report does not claim every resource's final rendered value is decoded.

## Deliverable
The complete first-pass mapping is saved in `STAGE14_RESOURCE_TABLE_DECODE.txt` in the local working directory. It includes type names, key names and enumerated resource entry records.

## Next
- Resolve resource references recursively.
- Decode typed dimensions, colors, strings, booleans, integers and style bags.
- Resolve the Dashboard's binary XML resource references against the recovered table.
- Reconstruct the full Dashboard hierarchy with symbolic IDs and original values.

## Status
- Resource type/key string pools: decoded.
- Resource ID to type/name mapping: decoded for enumerated entries.
- Recursive final value resolution: pending.
- Full UI reconstruction: pending.
- APK build: not attempted.
- Original APK: unchanged.
