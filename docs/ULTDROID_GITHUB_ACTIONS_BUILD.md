# UltDroid 1.7 GitHub Actions baseline rebuild

This workflow uses GitHub-hosted Ubuntu runners to decode and rebuild the original APK with APKTool, align it, sign it with a CI-only debug key and publish the APK plus decoded resources/smali as a workflow artifact.

## Required one-time input

The original APK is not currently stored in this repository. Add it as a repository Actions secret named:

`ULTDROID_APK_BASE64`

Generate the value from the original uploaded APK:

```bash
base64 -w 0 "UltDroid-1.7(1).apk" > ultdroid-apk-base64.txt
```

Copy the resulting file contents into GitHub:
Settings → Secrets and variables → Actions → New repository secret.

Do not commit the APK or the base64 text file to the repository.

## Run

Open Actions → **UltDroid 1.7 APK rebuild (baseline)** → Run workflow.

The job:
1. Decodes the APK from the secret.
2. Runs APKTool decode and rebuild.
3. Aligns and signs the output using a temporary CI debug key.
4. Uploads `UltDroid-1.7-rebuilt-debug.apk` and the decoded project as an artifact.

## Critical distinction

This is a **baseline APKTool rebuild**, not a clean-room source reconstruction. It tests whether the original package can be decoded and repackaged on GitHub-hosted infrastructure and provides decoded smali/resources for further reconstruction. It may not preserve the original signing identity, and it does not establish behavioral equivalence. The debug-signed output cannot update an installation signed with the original certificate; uninstalling the original may be required to test it.

Do not distribute this debug-signed APK as an official release.