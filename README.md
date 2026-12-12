# Divya Buzz Library — Android WebView Wrapper

Android wrapper app for **https://divyabuzzlibrary.vercel.app/**.

**Made by Vaibhav Pandey**

## Features
- Opens `https://divyabuzzlibrary.vercel.app/` in a full Android WebView with persistent sessions/cookies and local storage.
- Pull-to-refresh, top loading progress bar, and proper offline retry screen.
- Edge-to-edge Android 15 support with keyboard resize handling (`adjustResize`).
- Supports file uploads, file downloads (`DownloadManager`), external links (WhatsApp, phone, email, browser), and system back navigation.
- Package Name: `com.vaibhavpandey.divyabuzzlibrary` with consistent signing and auto-incrementing `versionCode` so future APKs update directly over the installed app without uninstalling.

## GitHub se direct APK kaise download & share karein (No ZIP!)
1. Is repository ko GitHub par `main` (ya `master`) branch me push karein (`debug.keystore.base64` ko repo me committed rakhein taaki har build same signature se sign ho).
2. GitHub par **Actions** tab me **Build Android APK** workflow run open karein.
3. Build complete hote hi usi **Actions Summary** page par **Download DivyaBuzzLibrary.apk** ka direct link dikhega — uspe tap karte hi raw `.apk` file mobile me download ho jayegi (kisi ZIP ko extract karne ki zaroorat nahi, aur naya APK purane app ke upar directly update ho jayega!).
4. Share karne ke liye yahi direct link kisi ko bhi bhej sakte hain:
   `https://github.com/<YOUR_USERNAME>/<YOUR_REPO>/releases/latest/download/DivyaBuzzLibrary.apk`