# UltDroid 1.7 — Stage 13: Resource Table Structure Inspection

## Direct inspection of the original extracted file
Inspected `/mnt/data/ultdroid_re/apk_contents/resources.arsc` as binary data and walked its top-level Android resource-table chunks using each chunk's declared size.

Verified:
- File size: 1,023,700 bytes.
- Root chunk: type `0x0002` (resource table), header size 12 bytes, declared size 1,023,700 bytes.
- First child chunk at offset `0x00000c`: type `0x0001` (string pool), header size 28 bytes, size 272,664 bytes.
- Second child chunk at offset `0x042924`: type `0x0200` (package), header size 288 bytes, size 751,024 bytes.
- The two child chunk sizes plus the 12-byte root header account for the complete file.

## What this establishes
The resource table contains a global string pool followed by a package chunk. This confirms the expected Android resource-table structure and gives reliable offsets for the next parser stage. The package chunk is large enough to contain the package's type/key string pools and resource type data.

## What is not yet resolved
This pass does not decode the package's type/key string pools or resource entries. Therefore numeric IDs referenced by the Dashboard XML have not yet been mapped to symbolic names such as `layout/...`, `drawable/...`, `color/...`, `dimen/...` or `style/...`.

A local attempt to install the Androguard parser dependency could not complete because package-index DNS/network access was unavailable. No claim is made that aapt2, Apktool or Androguard successfully decoded this table.

## Next
Implement or obtain a verified parser for the package chunk's string pools, type-spec chunks, type chunks and entry values. Then map the Dashboard's numeric resource references to their actual names and values.

## Status
- Resource table root and top-level chunk boundaries: verified.
- Package string pools and resource entry decoding: pending.
- Dashboard resource-ID name resolution: pending.
- Full Dashboard rendering/reconstruction: pending.
- Original APK: unchanged.
- Replacement APK: not built.
