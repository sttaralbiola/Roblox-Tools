# RbxForge

Android utility suite built with Kotlin, Jetpack Compose, and Material 3.

## How to Build & Download the APK on GitHub

This repository includes a ready-to-use GitHub Actions workflow at `.github/workflows/build.yml`.

1. Push this project to your GitHub repository (`main` or `master` branch).
2. Open the **Actions** tab on GitHub.
3. Click the **Build Android APK** workflow run (or tap **Run workflow** to trigger it manually).
4. Once it finishes, scroll down to **Artifacts** and download **`RbxForge-debug-apk`**.
5. Extract the `.zip` file and install `RbxForge-debug.apk` on your Android phone.

> **Tip:** To automatically publish the APK under **Releases**, push a version tag such as `v1.0.0`:
> ```bash
> git tag v1.0.0
> git push origin v1.0.0
> ```

## Optional: Signed Release APK

By default, the workflow builds an installable debug APK without any extra setup.
If you also want a signed `RbxForge-release.apk`, add these repository secrets under **Settings → Secrets and variables → Actions**:

| Secret Name | Description |
|---|---|
| `KEYSTORE_BASE64` | Base64-encoded `.jks` upload keystore (key alias: `upload`) |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Key password |

The workflow decodes the keystore only during the build and deletes it immediately afterward.
