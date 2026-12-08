# Divya Buzz Library — Android WebView Wrapper

Android wrapper app for **https://divyabuzzlibrary.vercel.app/**.

**Made by Vaibhav Pandey**

## Features
- Opens `https://divyabuzzlibrary.vercel.app/` in a full Android WebView with persistent sessions/cookies and local storage.
- Pull-to-refresh, top loading progress bar, and proper offline retry screen.
- Edge-to-edge Android 15 support with keyboard resize handling (`adjustResize`).
- Supports file uploads, file downloads (`DownloadManager`), external links (WhatsApp, phone, email, browser), and system back navigation.

## GitHub se APK kaise nikalein aur share karein
1. Is repository ko GitHub par `main` (ya `master`) branch me push karein.
2. GitHub par **Actions** tab me **Build Android APK** workflow automatically run hoga (ya aap **Run workflow** click karke manually trigger kar sakte hain).
3. Build complete hone ke baad aapko APK do jagah mil jayega:
   - **Direct Shareable Link (Releases)**: Repo ke **Releases** section me `DivyaBuzzLibrary.apk` directly download & share kar sakte hain (bina GitHub login aur bina ZIP extract kiye):
     `https://github.com/<YOUR_USERNAME>/<YOUR_REPO>/releases/latest/download/DivyaBuzzLibrary.apk`
   - **Workflow Artifacts**: Actions run ke neeche `DivyaBuzzLibrary-APK` artifact se bhi download kar sakte hain.