# UltDroid 1.7 — Stage 11: UI Layout Candidate Mapping

## Method
Inspected the extracted Android binary XML files directly and extracted their embedded string-pool entries (including UTF-16LE strings). Candidate layout files were ranked by distinctive screen labels and UI component names. This is evidence-based identification from embedded resource strings, not a complete binary XML decode.

## High-confidence screen candidates

| Extracted resource file | Evidence in embedded strings | Likely role |
|---|---|---|
| `1G.xml` | Dashboard labels: Added, Balanced, Battery Saver, Change Driver, Change HWUI renderer, Change Renderer, Change Resolution, Extras, Force Stop Apps, Optimize and Launch Game, Performance, Preloader, Quick Cache Cleanup, Quick RAM Cleanup, Run Shell Commands | Dashboard / feature launcher |
| `7t.xml` | Optimize Game and Launch, Select a Game, Select Optimization Mode, Downscale Factor, FreeDroid, Highest Refresh Rate Detected, Stop Optimizing | Optimize Games screen |
| `2o.xml` | Force stop apps, Hibernation, Clean RAM, Exclude Apps, Stop All Apps, Stop Recommended Apps, Stop Third-Party Apps | Force Stop Apps screen |
| `5J.xml` | Toggle ADS, animations, Google Play Services, Google SafetyCore, Logcat visibility, sensitivity and stretch resolution | Extras screen |
| `aD.xml` | Enable fixed performance mode, power mode, thermal override, adaptive power saver, deviceidle, looper stats, MSAA | Performance screen |
| `eS.xml` | Battery Saver-related strings and controls | Battery Saver screen candidate |
| `S4.xml` | Downscale choices: 75%, 83%, 90%, 100%; Apply Resolution; Default Resolution | Change Resolution screen |
| `-w.xml` | OpenGL, SkiaGL, SkiaVK, Reset Renderer, Change Renderer | Change Renderer screen |
| `de.xml` | Enter shell command, Run Command, Stop Command, Clear Output, Show Packages | Run Shell Commands screen |
| `zs.xml` | Cache Cleaner, Clean Cache, Package Manager explanation | Cache Cleaner screen |
| `O2.xml` | Preload app/game in RAM, unload all apps, RecyclerView/ListView | Preloader screen |
| `Nk.xml` | Add Game, Remove Selected, saved games | Manage Games screen |
| `8d.xml` | Explanations for Change Resolution, Force Stop Apps, Optimize and Launch Game, Quick Cache Cleanup and Quick RAM Cleanup | How Everything Works / help screen candidate |
| `A_.xml` | UltDroid, Version 1.7, Developed by Droid Everything, Telegram and YouTube links | About screen |
| `Db.xml` | Broad set of dashboard feature labels | Navigation/container or another composite layout candidate; needs structural decode |

## Important distinction
The table maps likely screen roles based on unique strings. It does not prove the exact resource type/name or root view hierarchy because the Android resource table and binary XML element/attribute chunks have not yet been fully decoded. Some strings can be shared or included by other resources.

## Next reverse-engineering step
- Decode resource table IDs and the binary XML start/end element chunks.
- Resolve the candidate files to actual resource IDs and binding classes.
- Recover child order, view IDs, layout parameters, dimensions, colors, drawables and navigation relationships.
- Compare against screenshots from the original app before implementing any screen.

## Status
- Candidate screen-to-file mapping: evidence-based first pass complete.
- Exact XML hierarchy and resource IDs: not yet decoded.
- Faithful source reconstruction: not yet complete.
- Replacement APK: not built.
- Original APK: unchanged.
