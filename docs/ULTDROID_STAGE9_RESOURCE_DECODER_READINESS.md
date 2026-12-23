# Stage 9 — Resource decoding readiness and layout mapping

## Work performed
Re-opened the extracted APK resource tree and checked the actual files and available local tools.

## Verified local evidence
- Extracted resource table: `resources.arsc` (1,029,200 bytes).
- Extracted resource XML files are Android binary XML, not plain text XML.
- The resource extraction is flattened/obfuscated: many files have short two-character names, so filenames do not preserve meaningful Android resource names.
- Resource tree includes XML resources and image resources; image contact sheet exists at the earlier audit stage.
- No local `aapt`, `aapt2`, `apktool`, `jadx`, `dexdump`, or `baksmali` executable was found in PATH. Java is present.

## Why the original screens cannot yet be rendered faithfully
To recover a layout, we need to decode both:
1. Binary XML chunks (element names, attributes, resource references and values).
2. The resource table (resource ID to package/type/name/value mappings).

The resource table and XML are linked by numeric resource IDs. Looking at obfuscated filenames or the image contact sheet alone cannot reliably identify which icon belongs to which view.

## Next concrete decoder requirements
- Run aapt2 dump resources / dump xmltree or Apktool resource decode against the original APK.
- Preserve resource IDs while decoding.
- Map decoded layout resource IDs to the recovered binding classes, such as `FragmentDashboardBinding`, `FragmentManageGamesBinding`, and `FragmentOptimizeGamesBinding`.
- Render decoded layouts in a compatible Android build environment and compare against actual app screenshots.

## Status
This pass confirms the resource decoding blocker using the actual extracted files and tool availability. It does not claim that the XML or resource table has been decoded, and it does not create replacement UI code.

Original APK remains unchanged. No replacement APK has been built.
