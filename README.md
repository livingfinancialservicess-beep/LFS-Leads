# LFS CRM Android app

This Android WebView app opens the live CRM at https://oneservepoint.com/.

## Included
- App name: **LFS CRM**
- Launcher icon: supplied LFS logo
- Android permissions: Internet, camera, microphone, fine/coarse location
- WebView camera/microphone permission bridge
- File picker for document/photo uploads (including multiple files)
- Geolocation permission handling
- External websites open in the browser

## Build APK with GitHub Actions
1. Create a new GitHub repository.
2. Upload the contents of this project (keep `.github/workflows/Main.yml` at that exact path).
3. Open **Actions** in GitHub.
4. Select **Build LFS CRM APK** and click **Run workflow** (or push to `main`).
5. Open the completed workflow run and download the **LFS-CRM-APK** artifact.
6. Extract the ZIP artifact to get `app-debug.apk`.

## Important
- The Android app is a wrapper around the live website; website changes appear automatically.
- Camera, microphone, location and file access are requested only when the website uses them and Android grants them. The website must use HTTPS and request the relevant browser APIs.
- Android runtime permission prompts are controlled by Android. Users can deny permissions.
- This is a debug APK for testing. A Play Store/release APK should be signed with a private release keystore.
- If the site uses a different host for uploads/authentication, add that host to the in-app trusted-domain logic in `MainActivity.kt` before expecting it to remain inside the app.
