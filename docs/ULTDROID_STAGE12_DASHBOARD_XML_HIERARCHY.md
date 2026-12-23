# UltDroid 1.7 — Stage 12: Dashboard Binary XML Hierarchy Recovery

## Result
A custom first-pass Android binary XML parser successfully decoded the element hierarchy and string-valued attributes in the candidate Dashboard resource `res/1G.xml`.

This is a meaningful step beyond string-pool extraction: start-element and end-element chunks now produce a nested view tree.

## Recovered hierarchy (representative structure)
- Root `ScrollView`
  - `androidx.constraintlayout.widget.ConstraintLayout`
    - `androidx.constraintlayout.widget.Guideline`
    - `com.github.mikephil.charting.charts.RadarChart`
    - `LinearLayout` containing the Added-games card:
      - `MaterialCardView`
      - nested `LinearLayout`
      - `TextView` with text `Added`
      - `TextView` with text `Tap to add games`
    - clickable `MaterialCardView` entries including:
      - `Quick Cache Cleanup`
      - `Quick RAM Cleanup`
      - `Optimize and Launch Game`
    - performance/status cards with:
      - `Performance` and a `ProgressBar`
      - `Battery` and a `ProgressBar`
      - `RAM` and a `ProgressBar`
      - `Storage` and a `ProgressBar`
      - `Resolution` and a `ProgressBar`
    - further dashboard feature cards continue in the decoded hierarchy.

## Concrete recovered attributes
The parser recovered:
- Android view class names (including AndroidX ConstraintLayout and MaterialCardView).
- Explicit text labels and hints.
- Numeric resource references for view IDs, drawables, colors and styles (still unresolved to symbolic resource names).
- Layout width/height encodings, orientation, gravity, padding and constraint attribute names.
- Clickable/focusable flags and progress-bar max/progress values.

## Limits and parser caveats
- The binary XML element hierarchy and raw typed values are recovered, but this is not yet a complete production-grade AXML decoder.
- Some typed dimension/fraction/enum values still need correct Android Res_value decoding and unit conversion.
- Resource references such as `@0x7f050022` and `@0x7f090133` are numeric only; the `resources.arsc` table has not yet been fully decoded to symbolic names.
- The decoded hierarchy does not by itself prove runtime visibility, dynamic content, click handlers, or navigation behavior.
- The Dashboard resource candidate is identified by its own embedded labels and UI structure; the original APK has not been modified.

## Next
1. Implement correct typed-value decoding for dimensions, fractions, flags and enums.
2. Parse `resources.arsc` package/type/key string pools and resource entries to resolve numeric IDs.
3. Recover all remaining Dashboard nodes and produce a complete tree.
4. Repeat for other screen candidates and link IDs to data-binding classes.

## Status
- Dashboard binary XML hierarchy: first-pass recovered.
- Numeric resource IDs: recovered, symbolic mapping pending.
- Exact rendered screenshot: not yet produced.
- Replacement app/APK: not built.
- Original APK: unchanged.
