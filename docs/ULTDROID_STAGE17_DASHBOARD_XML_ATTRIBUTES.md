# UltDroid 1.7 — Stage 17: Dashboard XML Attribute Extraction

## Work performed
Parsed the original binary XML file `res/1G.xml` directly. The parser walks Android XML start/end-element chunks and extracts each element's class name and attribute records, including raw string values and typed-value payloads.

## Verified findings

### Root and structure
- Root: `ScrollView`
- Child: `androidx.constraintlayout.widget.ConstraintLayout`
- The layout includes a `Guideline`, a `com.github.mikephil.charting.charts.RadarChart`, and multiple nested `LinearLayout` and `MaterialCardView` elements.

### Visible card content recovered
- Added / Tap to add games
- Quick Cache Cleanup
- Quick RAM Cleanup
- Optimize and Launch Game
- Performance
- Battery
- RAM
- Storage
- Resolution
- Balanced
- Force Stop Apps
- Change Resolution
- Change Renderer
- Change Driver

### Exact resource references resolved from the resource table
- `0x7f050022` → `color/backgroundaccent` (`#FF010101`)
- `0x7f050337` → `color/white` (`#FFFFFFFF`)
- `0x7f070148` → `drawable/rounded_corners`
- `0x7f070143` → `drawable/ripple_gradient_buttonbackground`
- `0x7f07013e` → `drawable/progress_bar_stats_custom`
- `0x7f080001` → `font/gemunulibre`
- `0x7f13032c` → `style/Widget.AppCompat.ProgressBar.Horizontal`
- `0x7f090133` → `id/dashboard_manageGamesCard`
- `0x7f090137` → `id/dashboard_quickCacheCleanupCard`
- `0x7f090127` → `id/dashboard_QuickRamCleanupCard`
- `0x7f090126` → `id/dashboard_FullOptimizationCard`

### Raw layout attribute evidence
The extracted records show:
- Root ScrollView uses `fillViewport=true` and a background reference.
- Root ConstraintLayout uses match-parent width/height and start/end padding references.
- Multiple feature cards are explicitly `focusable=true` and `clickable=true`.
- The statistics section contains horizontal progress bars with `max=100`, `progress=75`, the custom progress drawable, and the AppCompat horizontal progress style.
- Text elements explicitly reference the `gemunulibre` font and white text color.
- Several dimension attributes are present as typed Android dimension values. Their packed complex values are preserved in the raw extraction; converting all to dp/sp still requires correct complex-unit decoding and resource resolution.

## Deliverable
The complete first-pass element/attribute dump is stored in the working directory as:
`/mnt/data/ultdroid_re/STAGE17_DASHBOARD_ATTRIBUTES.txt`

## Limitations
This is not a full aapt2-equivalent decode. Some Android typed values remain raw (notably dimensions, fractions and enum/flag values), and some resource references still need resolution. The report does not claim a pixel-perfect rendering or a fully symbolic attribute map. Dynamic runtime text and click behavior are not determined by XML alone.

## Next
1. Decode Android complex dimension/fraction values and enum/flag attributes.
2. Resolve all Dashboard IDs and drawable references symbolically.
3. Inspect drawable XML and referenced raster/vector assets.
4. Produce a complete per-view specification and only then implement the screen.

## Status
- Dashboard XML element hierarchy: extracted.
- First-pass attributes: extracted.
- Selected resource references: resolved.
- All dimensions/styles/drawables: not fully resolved.
- Pixel-accurate UI: not yet reconstructed.
- Replacement APK: not built.
- Original APK: unchanged.
