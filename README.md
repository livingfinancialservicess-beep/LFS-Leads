# LFS STAFF Android App

This is a complete Android Studio / GitHub Actions project for the LFS STAFF WebView app. It opens the live website `https://oneservepoint.com` and uses the supplied LFS logo as the launcher icon.

## Included
- Android WebView with JavaScript and DOM/local storage enabled
- Android back navigation
- Website file upload picker support
- Opens phone/email and external web links with their appropriate apps/browser
- LFS logo launcher icon in legacy and adaptive icon formats
- GitHub Actions workflow that builds the APK without requiring a checked-in `gradlew` file

## Build APK on GitHub
1. Upload **all contents inside this ZIP** to the root of your GitHub repository (not the ZIP file itself).
2. Make sure `.github/workflows/build-apk.yml` is included.
3. Open the repository's **Actions** tab.
4. Select **Build LFS STAFF APK** and click **Run workflow**.
5. When the workflow succeeds, open that workflow run and download the `LFS-STAFF-APK` artifact.
6. Extract the artifact ZIP; the APK is `app-debug.apk`.

## App details
- App name: LFS STAFF
- Package: `com.lfs.staff`
- Website: `https://oneservepoint.com`
- Minimum Android: 6.0 (API 23)

Note: The APK loads the live website. Internet access is required. Changes made to the website appear in the app when it loads/refreshes.
