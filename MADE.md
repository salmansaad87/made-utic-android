# MADE · UTIC Android build
This is a source-only repository kit. Do not add your register, identity documents, signature images, biometric files, or signing keys. Do not use a public repository.
1. Create a **private** GitHub repository named `made-utic-android`. Do not initialize it with an extra README, license, or .gitignore. Import only the contents of this source directory (including the hidden .github folder).
2. In Actions, select **MADE - UTIC Android test build → Run workflow**. On a successful run, download the **UTIC-Android-test** artifact, which contains a test APK and checksum. The workflow runs only on manual dispatch.
3. Use dummy records first. The test build is not a production release; no real biometric/device testing or security certification is implied. GitHub's debug signing key may differ between runs. Never uninstall or clear app data if the device holds your only copy of anything important.
4. The source uses Android's system prompt for an enrolled compatible strong biometric. It does not collect iris images, raw fingerprints, or DNA.
5. The build workflow has read-only repository permission and uploads only the APK and its checksum. No private records are needed to compile.
