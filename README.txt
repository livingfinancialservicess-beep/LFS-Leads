LFS CRM - GitHub Pages / Installable Web App

FILES
- index.html: your CRM application (existing CRM code retained)
- icon-192.png, icon-512.png, favicon.png: your supplied LFS logo
- manifest.webmanifest: installable app name, display mode and icons
- sw.js: service worker for app shell caching
- .github/workflows/deploy.yml: automatic GitHub Pages deployment on pushes to main
- CNAME: custom domain oneservepoint.com

PUBLISH
1. Create/open your GitHub repository.
2. Upload the CONTENTS of this folder (not the folder itself) to the repository root.
3. Ensure the default branch is named main.
4. In GitHub: Settings > Pages > Build and deployment > Source, choose GitHub Actions.
5. The workflow deploys on each push to main.
6. Keep your domain DNS records configured for GitHub Pages. CNAME is already set to oneservepoint.com.

INSTALL
Open the deployed HTTPS site in Chrome. Use the Install app icon/menu > Install app (or Add to Home screen on mobile).

IMPORTANT
This package does not change your CRM backend/API hosting or database. Your existing API configuration must remain reachable and CORS must allow your website domain. The service worker caches the app shell only; it does not cache CRM/API data.
