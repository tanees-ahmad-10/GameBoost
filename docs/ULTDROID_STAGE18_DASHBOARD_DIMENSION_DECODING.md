# UltDroid 1.7 — Stage 18: Dashboard Dimension and Text-Size Decoding

## Source
Decoded packed Android complex dimension values directly from the Stage 17 binary-XML attribute dump. Android complex dimension values encode a mantissa, radix and unit in a 32-bit value.

## Decoded dimension values
The Dashboard XML contains these repeated typed dimension values. Values below are decoded from the packed data, not guessed from visual appearance.

| Packed value | Decoded value | Occurrences |
|---|---:|---:|
| `0x00000801` | 8 dp | 112 |
| `0x00000a01` | 10 dp | 50 |
| `0x00000601` | 6 dp | 37 |
| `0x00003201` | 50 dp | 36 |
| `0x00000401` | 4 dp | 27 |
| `0x00000501` | 5 dp | 21 |
| `0x00000b01` | 11 dp | 18 |
| `0x00002201` | 34 dp | 18 |
| `0x00000c01` | 12 dp | 10 |
| `0x00000901` | 9 dp | 5 |
| `0x00003c01` | 60 dp | 5 |
| `0x00000201` | 2 dp | 4 |
| `0x0000a301` | 163 dp | 1 |
| `0x00004401` | 68 dp | 1 |

## Decoded text sizes
The following packed values use the Android SP unit:

| Packed value | Decoded value | Occurrences |
|---|---:|---:|
| `0x00001002` | 16 sp | 13 |
| `0x00001202` | 18 sp | 14 |
| `0x00000c02` | 12 sp | 9 |
| `0x00001e02` | 30 sp | 1 |
| `0x00000e02` | 14 sp | 1 |

## Additional confirmed layout properties
From the Stage 17 XML attribute dump:
- Dashboard root is a ScrollView with `fillViewport=true`.
- Root content uses a ConstraintLayout.
- Feature cards are explicitly clickable and focusable.
- The performance, battery, RAM and storage indicator bars use max 100 and initial progress 75 in the XML.
- The dashboard's text references the Gemunu Libre font resource.

## Caveats
- Occurrence counts are counts in the extracted Stage 17 dump, not counts of unique views.
- Some values are card dimensions, icon sizes, margins, padding or text sizes. The packed values are decoded, but assigning each value to a specific view requires pairing every attribute line with its element and attribute name.
- Theme/style inheritance and runtime updates may alter final rendered values.
- This is not a pixel-perfect screenshot or a complete layout rendering.

## Next
Build a per-view attribute table that associates each element with its ID, width/height, padding, margins, text size, colors, drawable references and constraints. Then inspect the referenced drawable resources and reconstruct the Dashboard.

## Status
- Packed dp/sp values: decoded.
- Per-view association: in progress.
- Drawable rendering and full visual reconstruction: pending.
- Replacement APK: not built.
- Original APK: unchanged.
