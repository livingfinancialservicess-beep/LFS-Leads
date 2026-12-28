# LSP CRM Android app

This project wraps the live CRM website at **https://oneservepoint.com/** in an Android WebView.

## Included
- App name: **LSP CRM**
- Uploaded LFS growth emblem used as the launcher icon.
- Android runtime permissions for camera, microphone and location.
- WebView file chooser with camera capture and document/photo selection.
- GitHub Actions workflow at `.github/workflows/Main.yml` to build a debug APK.

## Build APK with GitHub
1. Create a new GitHub repository.
2. Upload the contents of this folder (not the ZIP itself) to the repository root.
3. Open **Actions** and select **Build LSP CRM APK**.
4. Click **Run workflow** (or push to `main` / `master`).
5. When the run completes, open its **Artifacts** section and download `LSP-CRM-APK`.

## Important notes
- The app loads the live website; changes to the website are reflected in the app without rebuilding.
- Camera, microphone and location are requested at runtime when the website asks for them. The corresponding web page must use browser APIs such as `getUserMedia()` / `navigator.geolocation` for those features.
- File upload is handled by Android's document picker and camera chooser. The web page must contain a working HTML file input (`<input type="file">`) to receive the selected file.
- The supplied `index.html` was also included for reference in `website-source/`. It references `crm-v7.js`, which was not among the uploaded files; this Android wrapper intentionally loads the live site rather than replacing its deployed files.
- For Play Store release, create a signed release build and review current target SDK / store requirements. This workflow creates a debug APK for testing, not a Play Store release.
