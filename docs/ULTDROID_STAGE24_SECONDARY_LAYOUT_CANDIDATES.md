# UltDroid 1.7 — Stage 24: Secondary Screen XML Candidate Verification

## Direct source checked
Re-queried the original extracted binary-XML string-pool inventory at `STAGE10_XML_STRINGPOOL_EXTRACT.txt`. This pass verifies candidate files by their distinctive embedded screen text. It does not claim full element-tree recovery.

## Candidate verification

| Screen | Candidate file | Distinctive embedded text evidence |
|---|---|---|
| Optimize Games | `7t.xml` | “Select a Game”, “Select Optimization Mode”, “Downscale Factor”, “Highest Refresh Rate Detected”, “Stop Optimizing” |
| Force Stop Apps | `Db.xml` and `lS.xml` | Force-stop related labels occur in both; this means the screen and/or included components cannot yet be assigned to one file with certainty |
| Dashboard | `1G.xml` | Multiple feature card labels and dashboard actions |
| How Everything Works | `8d.xml` | Explanatory text for Force Stop Apps and cleanup/optimization features |
| Manage Games | `Db.xml` and `lS.xml` | “Manage Games” text occurs in both; further element and resource-ID correlation is needed |

## Key finding
The Optimize Games candidate is comparatively distinctive because the selection and optimization labels co-occur in `7t.xml`. Force Stop Apps and Manage Games strings are shared across more than one resource file, so assigning a single layout based on strings alone would be premature.

## Limitations
- String-pool co-occurrence does not establish whether a resource is a layout, included layout, menu, or reusable component.
- The resource table maps symbolic layout names to resource string indices, but the candidate filename mapping still requires resolving the global string-pool file-path entry for each layout resource.
- No click listeners, navigation destinations or runtime state are inferred from these labels.

## Next
Resolve the global resource string-pool file-path entries for all main layouts and correlate the actual layout resource IDs with the extracted XML files. Then decode the binary XML hierarchy for Optimize Games, Manage Games and Force Stop Apps.
