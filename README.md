# One Serve Point Android APK wrapper

This Android app opens your live website `https://oneservepoint.com` in a full-screen WebView. The uploaded LFS logo is used as the Android launcher icon. The supplied HTML is included as `app/src/main/assets/website_backup.html` as a project reference/backup; the app loads the live website by default.

## Build APK through GitHub (no Android Studio needed)

1. Sign in to GitHub and create a new **Public or Private repository** named `OneServePoint`.
2. Upload/extract all files and folders from this project ZIP into the repository root (including `.github`).
3. Open **Actions** tab and allow workflows if GitHub asks.
4. Choose **Build Android APK** → **Run workflow** (or push a commit to `main`).
5. When completed, open the workflow run → **Artifacts** → download `OneServePoint-APK`.
6. Extract the artifact ZIP; install `app-debug.apk` on Android. If prompted, allow installing apps from that browser/file manager.

## Change the website address

Edit `HOME_URL` in `app/src/main/java/com/oneservepoint/app/MainActivity.java`, then commit and rebuild.

## Notes

- Internet is required because the app loads the live website.
- Website login, Firebase/backend, forms, and uploads must already work on the live site for the app to work.
- This is a debug APK for testing/internal distribution. For Play Store publishing, create a signed release build.
