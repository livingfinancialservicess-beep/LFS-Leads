# LFS CRM for Android

The WebView opens https://oneservepoint.com/ on Android 7 or newer. Keep the CRM and its JavaScript on your server. The supplied HTML references crm-v7.js. This project does not replace the website or add new web forms.

## GitHub
Use a new private repository. Choose one method.

1. Upload LFS_CRM_GitHub.zip unchanged to the repository root. Create .github/workflows/main.yml using the separately supplied workflow text. Commit to run the build.
2. Or extract the project and push all its files, including the hidden .github directory, at repository root. No additional workflow needed.

Open Actions → LFS CRM APK → successful run → Artifacts → LFS-CRM-APK. Extract the download and install LFS-CRM.apk on a test phone.

Local build with JDK 17, Gradle 8.11.1 and Android SDK 35
```
gradle :app:assembleDebug
```

## Test before staff use
- Use a test account and dummy data. Add Lead → Take Photo. Allow Camera, verify preview, capture and retake. Test the native capture option if shown.
- Select a gallery image and multiple PDF files. Cancel and reopen the picker. Confirm upload with a test lead.
- Use a site feature requesting microphone or location. Verify the Android prompt and test approximate location. These prompts appear only when requested. No background location or full storage access is requested.
- Check denial and recovery via Settings → Apps → LFS CRM → Permissions. Check phone camera and microphone privacy switches.
- Test WhatsApp links and the dialer. External sites open outside the CRM. Only the exact HTTPS CRM origin receives WebView permissions.
- If the site itself blocks WebView or disables camera via Permissions-Policy, update the hosted web code or headers. Confirm the correct JS file loads.
- This is a test APK. GitHub runners may generate different debug signing keys on each run. An incompatible update can require uninstalling the previous test app, which clears local data. Sync first. Use a persistent private release signing key for staff distribution. Never commit keys or passwords.
