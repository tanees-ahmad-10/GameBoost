# UltDroid 1.7 — Stage 23: Complete Main Layout Resource Inventory

## Source
Original decoded resource table inventory: `STAGE14_RESOURCE_TABLE_DECODE.txt`.

## Main application layouts

| Resource ID | Original layout name |
|---|---|
| `0x7f0c001c` | `layout/activity_about` |
| `0x7f0c001d` | `layout/activity_main` |
| `0x7f0c0045` | `layout/fragment_battery_saver` |
| `0x7f0c0046` | `layout/fragment_cache_cleaner` |
| `0x7f0c0047` | `layout/fragment_change_renderer` |
| `0x7f0c0048` | `layout/fragment_change_resolution` |
| `0x7f0c0049` | `layout/fragment_command_manager` |
| `0x7f0c004a` | `layout/fragment_dashboard` |
| `0x7f0c004b` | `layout/fragment_driver_changer` |
| `0x7f0c004c` | `layout/fragment_extras` |
| `0x7f0c004d` | `layout/fragment_force_stop_apps` |
| `0x7f0c004e` | `layout/fragment_how_everything_works` |
| `0x7f0c004f` | `layout/fragment_manage_games` |
| `0x7f0c0050` | `layout/fragment_optimize_games` |
| `0x7f0c0051` | `layout/fragment_performance` |
| `0x7f0c0052` | `layout/fragment_preloader` |
| `0x7f0c0053` | `layout/fragment_run_shell_commands` |

## Dialog layouts

| Resource ID | Original layout name |
|---|---|
| `0x7f0c0034` | `layout/dialog_auto_kill_interval` |
| `0x7f0c0035` | `layout/dialog_confirm_remove_command` |
| `0x7f0c0036` | `layout/dialog_consent` |
| `0x7f0c0037` | `layout/dialog_custom_title` |
| `0x7f0c0038` | `layout/dialog_custom_title_exclude_apps` |
| `0x7f0c0039` | `layout/dialog_driver_selection` |
| `0x7f0c003a` | `layout/dialog_exit_warning` |
| `0x7f0c003b` | `layout/dialog_force_stop_progress` |
| `0x7f0c003c` | `layout/dialog_game_removal_confirmation` |
| `0x7f0c003d` | `layout/dialog_install_shizuku` |
| `0x7f0c003e` | `layout/dialog_logcat_control` |
| `0x7f0c003f` | `layout/dialog_logcat_toggle_progress` |
| `0x7f0c0040` | `layout/dialog_optimization_progress` |
| `0x7f0c0041` | `layout/dialog_perfectdensity` |
| `0x7f0c0042` | `layout/dialog_preload_confirmation` |
| `0x7f0c0043` | `layout/dialog_run_commands_packages` |
| `0x7f0c0044` | `layout/dialog_shizuku_permission` |

## Significance
The resource table confirms 17 primary Activity/Fragment layouts and 17 dialog layouts. This gives a stable inventory for systematic UI reconstruction and avoids losing less prominent screens such as Driver Changer, Command Manager, consent, Shizuku permission, logcat and progress dialogs.

## Next
Decode each layout's actual binary XML hierarchy and attributes, starting with high-use screens: Manage Games, Optimize Games, Performance, Force Stop Apps, and Run Shell Commands. Link the layout IDs to their data-binding classes and DEX click handlers.

## Status
- Primary layout resource names and IDs: resolved.
- Dialog layout resource names and IDs: resolved.
- Per-layout element hierarchies: only Dashboard first-pass recovered so far.
- Complete UI recreation: pending.
- Replacement APK: not built; original APK unchanged.
