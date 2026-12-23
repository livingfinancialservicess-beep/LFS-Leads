# Living Financial Services CRM Android App

This Android Studio project wraps your live CRM website in an Android WebView and uses the supplied LFS green/blue logo as the launcher icon.

## Website URL
The app currently opens `https://oneservepoint.com`.
If your CRM is hosted at a different URL, edit `START_URL` in:
`app/src/main/java/com/livingfinserv/crm/MainActivity.java`

## Build APK using GitHub (easy method)
1. Create a new GitHub repository (for example `living-finserv-crm-android`).
2. Upload all files and folders in this project to the repository root.
3. Open **Actions** tab. The workflow `Build Android APK` runs automatically.
4. When it finishes, open the workflow run → **Artifacts** → download `LFS-CRM-APK`.
5. Extract the ZIP and install `app-debug.apk` on your Android phone. On the phone, allow installation from that source if prompted.

## Build locally with Android Studio
1. Open this folder in Android Studio.
2. Let Gradle sync finish.
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`.

## Notes
- Internet is required because the app loads the live website.
- HTML file uploaded with the request is included as `app/src/main/assets/LFS_CRM_Final_HTML.html` as a backup reference; the app opens the live website by default.
- WebView file upload is enabled for the CRM's document-upload fields.
- This is a basic WebView app project, not a signed Play Store release. For Play Store publishing, create a release keystore and build a signed release APK/AAB.
