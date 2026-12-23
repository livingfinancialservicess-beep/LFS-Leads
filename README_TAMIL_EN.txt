# LIVING FINANCIAL SERVICES CRM — PWA / GitHub files

## What's included
- `index.html` — your supplied CRM HTML with PWA setup added
- `manifest.webmanifest` — app name, display mode, and install metadata
- `service-worker.js` — caches the app shell for faster reload/offline shell
- `icons/` — app icon in 192×192 and 512×512 PNG, made from your uploaded LFS logo

## Publish on GitHub Pages
1. Create a GitHub repository (example: `lfs-crm-app`).
2. Upload **all files and folders in this package**. Keep `index.html` at the repository root.
3. In GitHub: **Settings → Pages → Build and deployment → Deploy from a branch**.
4. Choose `main` and `/ (root)`, then Save. Wait for GitHub Pages to provide the HTTPS URL.
5. Open the published URL in Chrome on Android. Chrome menu (⋮) → **Install app** / **Add to Home screen**.

## Important CRM backend note
Your HTML currently calls `API_URL = "api.php"` for login, staff, leads, and dashboard data. This package does **not** contain `api.php` or its database/backend. GitHub Pages only hosts static files and cannot run PHP. So the PWA install/icon can work, but CRM login and data features need the existing `api.php` backend hosted on a PHP-capable HTTPS server, and the HTML's `API_URL` must point to that backend if it is hosted elsewhere. Do not put database passwords or private API keys in this HTML.

## APK option
After the site is published over HTTPS and the backend is connected, use PWABuilder (https://www.pwabuilder.com/) with the published URL to package an Android app. Review signing/package options there. This package itself is the GitHub/PWA source, not a compiled APK.
