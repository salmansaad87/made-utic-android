# UTIC Private Vault · Android prototype 0.1

This is source code, NOT an APK. No build or device test has been performed. For Android 11+ (including Android 12), with a Class 3 / strong biometric sensor. No network or camera permissions; no fingerprint templates or DNA collected. The OS may accept any eligible enrolled strong biometric, not specifically the claimant's fingerprint. Not a legally certified identity or registration system.

## Build on Windows
1. Install Android Studio from https://developer.android.com/studio and SDK Platform 35. Use JDK 17. Internet is needed for dependencies.
2. Extract this archive, open the `utic_android` directory in Android Studio. Allow Gradle sync. AGP 8.7.3 requires Gradle 8.9; if prompted select Gradle 8.9 or configure a local Gradle 8.9 installation (no wrapper binaries included).
3. Use Build > Generate App Bundles or APKs > Generate APKs (menu wording may vary). Debug APK normally at app/build/outputs/apk/debug/app-debug.apk. For private production use generate a signed release APK with your own securely backed-up signing key.
4. Install on your own Android phone using Android Studio Run via USB, or transfer the APK and permit installation from the selected trusted file manager temporarily.
5. Separately transfer the private UTIC register JSON from the chat. Open the app, import it, authenticate and unlock. It is never embedded in this source or APK.

## Security and limitations
- Uses Android platform BiometricPrompt + per-operation Android Keystore authentication, AES-256-GCM at rest and ECDSA P-256 SHA-256 for detached signatures. Hardware backing depends on the device; no remote attestation. No PIN fallback. No raw biometric export.
- Vault locks when backgrounded. Screenshots blocked by FLAG_SECURE. No backup or Internet permissions. Original imported file is NOT deleted or encrypted by this app; store it safely yourself. Do not delete your only copy. Key invalidation after biometric changes or app uninstall can make the encrypted vault unreadable. To recover, clear app data and reimport from a secure backup (old signing key will be lost). Replacement import overwrites the local encrypted copy after authentication.
- Export contains detached signature, public key, and SHA-256 of exact imported JSON bytes. Device time is not a trusted timestamp. Signature shows use of a key, not certified identity or legal ownership. No official registration or claim adjudication. No DII iris or DID DNA feature; ordinary front camera is not validated for reliable iris recognition.
- Prototype requires compilation, device testing, independent security review, and legal review before relying on it for sensitive documents. Test with a dummy register before using real data. All processing occurs locally; temporary plaintext exists in app memory when importing/unlocked/signing.

## Verify exported proof (Python 3, cryptography installed)
Run `python verify.py UTIC_Private_Register.json UTIC_DIS_proof.json`. This verifies exact bytes against the exported public key; it does not prove who controls the key.
