# UltDroid 1.7 — Stage 21: Dashboard Color and Gradient Resolution

## Original color values resolved

| Resource | ID | Value |
|---|---|---|
| `color/cardcolor` | `0x7f05002f` | `#FF161618` |
| `color/neon_orange` | `0x7f050301` | `#FFFF5F1F` |
| `color/center_gold` | `0x7f050035` | `#FFF97729` |
| `color/white` | `0x7f050337` | `#FFFFFFFF` |
| `color/backgroundaccent` | `0x7f050022` | `#FF010101` |

## Recovered gradient construction

### Main orange accent
The original drawable XMLs use a gradient between:
- Start: neon orange `#FFFF5F1F`
- End: center gold `#FFF97729`

This pair appears in the icon/button layer stack and the custom progress-bar fill.

### Dashboard card surface
The Dashboard's status card backing references `drawable/rounded_corners`, which uses:
- 12 dp corner radius
- `cardcolor` fill (#161618)
- 2 dp neon-orange stroke

### Progress indicator
The Dashboard's custom progress drawable uses:
- Dark translucent background
- 0.5 dp dark stroke around the progress shape
- 10 dp rounded orange gradient fill
- Additional inset dark shading layers

### Dashboard root
The root ScrollView background references `backgroundaccent` (#010101).

## Evidence and boundaries
All values above come from decoded original resource table entries and binary drawable XML attributes. The gradient angles in the binary XML are stored as typed float values; the stage report records the color endpoints and shape geometry, not an inferred visual direction where the raw typed value has not been normalized to degrees.

## Next
Continue decoding icon drawable resources and map each Dashboard `ImageView` source reference to its original named asset. Then inspect the remaining layouts using the same resource mapping process.

## Status
- Core Dashboard palette: resolved.
- Main drawable gradients and corner radii: resolved.
- Icon source-to-name mapping: pending.
- Pixel-accurate screen render: pending.
- Replacement APK: not built.
