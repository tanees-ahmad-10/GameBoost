# UltDroid 1.7 — Stage 20: Original Dashboard Drawable Decoding

## Method
Resolved drawable resource string indices in the original `resources.arsc` global string pool to the extracted binary XML files, then decoded their Android binary XML element/attribute chunks.

## Exact resource-to-file mapping and decoded properties

### `drawable/rounded_corners` — `res/8g.xml`
- Root: `shape`
- Corner radius: 12 dp
- Solid fill: `color/cardcolor` (resource `0x7f05002f`, #FF161618)
- Stroke: 2 dp, `color/neon_orange` (resource `0x7f050301`, #FFFF5F1F)

### `drawable/ripple_gradient_buttonbackground` — `res/EO1.xml`
- Root: `layer-list`
- Four layered shapes with corner radii 12, 10, 8 and 6 dp.
- Top layer uses a dark fade from #E6000000 to transparent.
- Inner layer uses a subtle dark fade.
- Main orange gradient references:
  - `color/neon_orange` = #FFFF5F1F
  - `color/center_gold` = #FFF97729
- Additional dark overlay layer adds depth.
- This drawable is the backing used by the Dashboard's icon/button containers.

### `drawable/progress_bar_stats_custom` — `res/HI.xml`
- Root: `layer-list`
- Background layer: 12 dp rounded gradient, dark values #22000000 to #11000000.
- Progress layer includes a 0.5 dp dark stroke and a 10 dp rounded orange gradient.
- Orange gradient uses `color/neon_orange` and `color/center_gold`.
- Additional translucent dark overlay layers use 10 dp and 8 dp corner radii.
- The Dashboard ProgressBars reference this drawable directly.

### `drawable/cardbackground` — `res/SD.xml`
- Root: `layer-list`
- Outer shape: 16 dp corners, gradient from `color/neon_orange` to `color/center_gold`.
- Inner inset layer: 2 dp on each side, 14 dp corners.

## What this proves
These are decoded original drawable definitions, not approximations. The Dashboard's visual language uses dark card surfaces, orange/gold layered gradients, rounded geometry and dark overlays.

## Limits
- This pass decodes the XML definitions and direct resource references. It does not render Android screenshots.
- Some resource aliases and theme-dependent attributes elsewhere may still require recursive resolution.
- Ripple behavior can depend on framework/theme state and is not represented as a static image alone.

## Next
Decode the remaining Dashboard icon resources and other card backgrounds, then generate a per-screen asset map and a faithful UI implementation using the original extracted assets.

## Status
- Four key drawable definitions: decoded.
- Resource-to-file path resolution: verified via original global string pool.
- Full Dashboard asset set: pending.
- Rebuilt APK: not built; original APK unchanged.
