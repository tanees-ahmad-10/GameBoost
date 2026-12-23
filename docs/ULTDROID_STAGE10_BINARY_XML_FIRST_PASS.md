# Stage 10 — Binary XML First-Pass Inspection

## Work performed
Inspected the actual extracted resource directory at `/mnt/data/ultdroid_re/apk_contents/res` and ran a first-pass parser against the Android binary XML files.

## Verified observations
- Found 519 files with the `.xml` extension in the extracted resource directory.
- File inspection identifies these as Android binary XML rather than ordinary textual XML.
- A first-pass string-pool extraction found Android resource vocabulary and component names, including:
  - `TextView`
  - `com.google.android.material.internal.CheckableImageButton`
  - `vector`
  - `shape`
  - `layer-list`
  - `animated-vector`
  - Android and app resource namespaces
- These observations are consistent with a native Android resource-based UI and Material components.

## Important limitation
This was a first-pass string-pool inspection, not a complete AXML decoder. It did not reliably reconstruct the full XML element hierarchy, typed attribute values, resource references, or layout constraints. Therefore it cannot yet establish exact screen appearance or generate faithful screenshots.

## Next requirements
1. Use a complete Android binary XML decoder (Apktool/aapt2 or a verified equivalent).
2. Decode the resource table and preserve resource IDs.
3. Reconstruct each layout hierarchy.
4. Map layout resource IDs to the recovered data-binding classes.
5. Render layouts and compare with original-app screenshots.

## Status
- Binary XML files located: yes.
- First-pass embedded string extraction: yes.
- Complete XML/layout decoding: no.
- Original UI screenshots reconstructed: no.
- Replacement APK built: no.

The original APK remains unchanged.
