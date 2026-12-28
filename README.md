# LSP CRM – Android WebView App

- App name: **LSP CRM**
- Website loaded: https://oneservepoint.com/
- Package: `com.oneservepoint.crm`
- Launcher icon: supplied blue/green LFS emblem.

## Android capabilities
- Runtime camera and microphone permission prompts for web camera/microphone access (`getUserMedia`).
- Runtime location permission prompts for browser geolocation.
- File/document picker for PDFs, images and other documents.
- Image upload picker includes a camera capture option for single-image fields.
- Website is loaded over HTTPS; external domains are blocked inside the app.

Android permissions are requested when the website first asks to use the related feature. Android does not allow an app to silently enable permissions; the phone user must approve each prompt. File selection uses Android's system picker, so broad storage permission is not required.

## Build APK with GitHub
1. Create a new GitHub repository.
2. Extract this ZIP and upload the **contents** of `LSP-CRM-Android-GitHub` to the repository root (do not upload the outer folder as an extra nested level).
3. Open **Actions** and run **Build LSP CRM Android APK**, or push to the `main` branch.
4. Open the completed workflow and download the `LSP-CRM-APK` artifact.
5. Install `app-debug.apk` on your Android phone.

## Notes
The app opens the live website, so website changes appear without rebuilding the APK. The Android project supplies native permission and file-picker support; the website must still contain working file input, camera/microphone, or geolocation code to invoke those features. Server-side upload/Google Drive behavior must be configured on the website/backend separately.
