# UltDroid 1.7 — Stage 22: Dashboard Icon-to-View Mapping

## Method
Cross-referenced every ImageView `src` resource ID in the original Dashboard binary-XML attribute dump with the decoded original resource table.

## Confirmed Dashboard icon references

| Dashboard control / section | Resource ID | Original drawable | Tint / notable property |
|---|---|---|---|
| Added games | `0x7f0700d4` | `drawable/ic_manage_games` | no explicit tint in this ImageView |
| Quick Cache Cleanup | `0x7f0700ab` | `drawable/ic_cache_cleaner` | white |
| Quick RAM Cleanup | `0x7f0700e2` | `drawable/ic_ram_cleaner` | white |
| Optimize and Launch Game | `0x7f0700dc` | `drawable/ic_performance` | neon orange in the compact card; white in another card instance |
| Run Shell Commands | `0x7f0700e6` | `drawable/ic_run_shell_commands` | white |
| Command Manager | `0x7f0700b6` | `drawable/ic_command_manager` | white |
| Preloader | `0x7f0700df` | `drawable/ic_preloader` | white; image rotation is 180 degrees |
| Presets | `0x7f0700e0` | `drawable/ic_presets` | neon orange |
| Fix Density | `0x7f0700c3` | `drawable/ic_fix_density` | orange or white depending on card instance |
| Force Stop Apps | `0x7f0700c6` | `drawable/ic_force_stop` | white |
| Perfect Density | `0x7f0700db` | `drawable/ic_perfect_density` | white |
| Change Renderer | `0x7f0700b2` | `drawable/ic_change_renderer` | white |
| Change Driver | `0x7f0700b8` | `drawable/ic_developer_driver` | white |
| Help / How Everything Works | `0x7f0700e1` | `drawable/ic_question` | white |
| Battery Saver | `0x7f0700a7` | `drawable/ic_battery_saver` | white |

## Layout details
- The source drawable references are original resource IDs, not guessed asset names.
- The icon containers use the Dashboard's ripple-gradient drawable or related button background.
- Most listed ImageViews use a 34 dp square size (packed dimension `0x00002201`); some use match-parent with padding.
- White and neon-orange tints are explicit XML attributes.

## Limits
This stage maps drawable resources to Dashboard ImageViews. It does not claim to have rendered each drawable or verified its exact pixel appearance. Some ImageViews may represent alternate cards or duplicated feature entries. Runtime visibility and click actions still require DEX analysis.

## Next
1. Decode remaining layouts using resolved resource names.
2. Inspect icon vector/raster payloads and preserve original files.
3. Recover click listeners and navigation destinations from DEX.
4. Implement and render the Dashboard with original assets.

## Status
- Dashboard ImageView source IDs: cross-referenced to named drawables.
- Tint and selected sizing: recovered from XML attributes.
- Drawable pixels/vector path geometry: not yet fully audited.
- Replacement APK: not built; original APK unchanged.
