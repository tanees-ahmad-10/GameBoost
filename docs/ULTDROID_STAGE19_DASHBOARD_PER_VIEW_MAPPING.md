# UltDroid 1.7 — Stage 19: Dashboard Per-View Resource Mapping

## Evidence source
This mapping was produced by cross-referencing the original Dashboard binary-XML attribute dump (`STAGE17_DASHBOARD_ATTRIBUTES.txt`) with the original resource-table name inventory (`STAGE14_RESOURCE_TABLE_DECODE.txt`). Numeric IDs below are resolved against that inventory.

## Recovered Dashboard card mappings

| Dashboard element | Original resource ID | Content / label | Confirmed resource references |
|---|---|---|---|
| Added games card | `0x7f090133` — `id/dashboard_manageGamesCard` | Added; Tap to add games | `drawable/ic_manage_games`, `color/backgroundaccent`, `color/cardcolor`, `drawable/rounded_corners` |
| Quick cache cleanup | `0x7f090137` — `id/dashboard_quickCacheCleanupCard` | Quick Cache Cleanup | `drawable/ic_cache_cleaner`, `drawable/ripple_gradient_buttonbackground`, `color/white` |
| Quick RAM cleanup | `0x7f090127` — `id/dashboard_QuickRamCleanupCard` | Quick RAM Cleanup | `drawable/ic_ram_cleaner`, `drawable/ripple_gradient_buttonbackground`, `color/white` |
| Optimize and launch | `0x7f090126` — `id/dashboard_FullOptimizationCard` | Optimize and Launch Game | `drawable/ic_performance`, `drawable/ripple_gradient_buttonbackground` |
| Performance status | `0x7f090134` — `id/dashboard_performanceCard` | Performance | `drawable/rounded_corners`, `drawable/progress_bar_stats_custom`, horizontal AppCompat progress style |
| Battery status | `0x7f090129` — `id/dashboard_batteryCard` | Battery | `drawable/rounded_corners`, `drawable/progress_bar_stats_custom` |
| RAM status | `0x7f090138` — `id/dashboard_ramCard` | RAM | `drawable/rounded_corners`, `drawable/progress_bar_stats_custom` |
| Storage status | `0x7f09013d` — `id/dashboard_storageCard` | Storage | `drawable/rounded_corners`, `drawable/progress_bar_stats_custom` |
| Resolution status | `0x7f09013a` — `id/dashboard_resolutionCard` | Resolution | `drawable/rounded_corners`, `drawable/progress_bar_stats_custom` |
| Run shell commands | `0x7f09013c` — `id/dashboard_runCommandsCard` | Run Shell Commands | `drawable/ic_run_shell_commands`, `drawable/ripple_gradient_buttonbackground` |

## Shared visual attributes confirmed in XML
- Text font resource: `font/gemunulibre`.
- Text color: `color/white` (`#FFFFFFFF`).
- Main dark card color: `color/cardcolor` (`#FF161618`).
- Root background: `color/backgroundaccent` (`#FF010101`).
- Card background drawable: `drawable/rounded_corners`.
- Icon/button backing drawable: `drawable/ripple_gradient_buttonbackground`.
- Progress drawable: `drawable/progress_bar_stats_custom`.
- Status bars: maximum 100, initial XML progress 75.
- Cards listed in the XML are marked clickable and focusable.

## Layout measurements directly visible in the attribute dump
- Main content start/end padding: 8 dp.
- Several action-card icon containers: 50 dp square.
- Action-card icon images: 34 dp square in the relevant entries.
- Common card corner radius: 11 dp on the top action cards; 12 dp on the status cards.
- Common card elevation values include 6 dp and 10 dp depending on the card.
- Common text sizes include 16 sp, 18 sp and 30 sp, depending on label/value role.
- Several inner paddings and gaps use 4, 5, 6 and 8 dp.

## Important correction / caution
The original resource table uses exact mixed-case identifiers such as `dashboard_QuickRamCleanupCard` and `dashboard_FullOptimizationCard`. Preserve their exact spelling when writing code or mapping IDs. Some earlier stage notes used simplified or differently cased labels; the resource table is the authority for the symbolic ID names.

## Still pending
- Resolve every remaining Dashboard element ID and all constraints.
- Decode the referenced drawable XML files and their color/shape/layer-list values.
- Associate every dimension with its exact element and attribute.
- Recover runtime values and click/navigation handlers from DEX.
- Build and compare an actual Dashboard screen.

## Status
- Selected card-to-ID mapping: complete for entries listed above.
- Selected ID-to-drawable/color/font mapping: complete for listed references.
- Full Dashboard mapping: not yet complete.
- Pixel-perfect rendering: not yet achieved.
- Replacement APK: not built.
- Original APK: unchanged.
