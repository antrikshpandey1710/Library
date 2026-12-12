import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PORT = 3000;
const WEBSITE_URL = 'https://divyabuzzlibrary.vercel.app/';

const RELEASE_APK = path.join(__dirname, 'app/build/outputs/apk/release/app-release.apk');
const DEBUG_APK = path.join(__dirname, 'app/build/outputs/apk/debug/app-debug.apk');

function getAvailableApk() {
  if (fs.existsSync(RELEASE_APK)) {
    const stat = fs.statSync(RELEASE_APK);
    return { path: RELEASE_APK, size: stat.size, variant: 'Release (Minified)' };
  }
  if (fs.existsSync(DEBUG_APK)) {
    const stat = fs.statSync(DEBUG_APK);
    return { path: DEBUG_APK, size: stat.size, variant: 'Debug' };
  }
  return null;
}

function formatBytes(bytes) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

function renderHtml() {
  const apk = getAvailableApk();
  const apkSizeText = apk ? `${formatBytes(apk.size)} · ${apk.variant}` : 'Build via GitHub Actions';

  return `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Divya Buzz Library — Android Wrapper Preview</title>
  <link rel="preconnect" href="https://fonts.googleapis.com" />
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
  <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700&family=Plus+Jakarta+Sans:wght@600;700;800&display=swap" rel="stylesheet" />
  <style>
    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
    :root {
      --bg: #F4F4F5;
      --surface: #FFFFFF;
      --ink: #18181B;
      --muted: #52525B;
      --border: #E4E4E7;
      --accent: #DC2626;
      --accent-hover: #B91C1C;
    }
    html, body {
      height: 100%;
      font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, sans-serif;
      background: var(--bg);
      color: var(--ink);
      -webkit-font-smoothing: antialiased;
    }
    .layout {
      min-height: 100vh;
      display: grid;
      grid-template-columns: minmax(280px, 380px) auto;
      gap: 48px;
      align-items: center;
      justify-content: center;
      padding: 32px 24px;
      max-width: 1120px;
      margin: 0 auto;
    }
    @media (max-width: 860px) {
      .layout {
        grid-template-columns: 1fr;
        gap: 28px;
        justify-items: center;
        padding: 20px 16px;
      }
      .info-panel { max-width: 390px; width: 100%; }
    }
    .info-panel {
      display: flex;
      flex-direction: column;
      gap: 20px;
    }
    .brand-row {
      display: flex;
      align-items: center;
      gap: 14px;
    }
    .app-icon {
      width: 52px;
      height: 52px;
      border-radius: 14px;
      background: var(--accent);
      display: grid;
      place-items: center;
      flex-shrink: 0;
      box-shadow: 0 8px 20px -6px rgba(220, 38, 38, 0.45);
    }
    h1 {
      font-family: 'Plus Jakarta Sans', sans-serif;
      font-size: 24px;
      font-weight: 800;
      letter-spacing: -0.02em;
      line-height: 1.15;
    }
    .subtitle {
      font-size: 14px;
      color: var(--muted);
      margin-top: 2px;
    }
    .card {
      background: var(--surface);
      border: 1px solid var(--border);
      border-radius: 16px;
      padding: 18px;
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .meta-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 13px;
      gap: 12px;
    }
    .meta-label { color: var(--muted); }
    .meta-value {
      font-weight: 600;
      color: var(--ink);
      text-align: right;
      word-break: break-all;
    }
    .divider { height: 1px; background: var(--border); }
    .btn-primary {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      width: 100%;
      padding: 13px 18px;
      border-radius: 12px;
      background: var(--accent);
      color: #FFFFFF;
      font-weight: 700;
      font-size: 15px;
      text-decoration: none;
      border: none;
      cursor: pointer;
      transition: background 150ms ease, transform 120ms ease;
    }
    .btn-primary:hover { background: var(--accent-hover); }
    .btn-primary:active { transform: scale(0.99); }
    .btn-secondary {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      width: 100%;
      padding: 11px 16px;
      border-radius: 12px;
      background: var(--surface);
      color: var(--ink);
      font-weight: 600;
      font-size: 14px;
      text-decoration: none;
      border: 1px solid var(--border);
      cursor: pointer;
      transition: background 150ms ease;
    }
    .btn-secondary:hover { background: #F4F4F5; }
    .credit {
      font-size: 13px;
      font-weight: 600;
      color: var(--muted);
    }

    /* Android Device Frame */
    .phone-frame {
      width: 375px;
      max-width: 100%;
      height: 760px;
      max-height: calc(100vh - 48px);
      background: #18181B;
      border-radius: 42px;
      padding: 11px;
      box-shadow: 0 28px 60px -18px rgba(24, 24, 27, 0.35), 0 0 0 1px rgba(255,255,255,0.08) inset;
      display: flex;
      flex-direction: column;
    }
    .phone-screen {
      flex: 1;
      background: #FAFAFA;
      border-radius: 32px;
      overflow: hidden;
      display: flex;
      flex-direction: column;
      position: relative;
    }
    .status-bar {
      height: 36px;
      background: #FAFAFA;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 22px;
      font-size: 12px;
      font-weight: 700;
      color: #18181B;
      flex-shrink: 0;
      position: relative;
      border-bottom: 1px solid #F0F0F2;
    }
    .camera-dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      background: #18181B;
      position: absolute;
      left: 50%;
      transform: translateX(-50%);
    }
    .webview-wrap {
      flex: 1;
      position: relative;
      background: #FAFAFA;
    }
    .webview-frame {
      width: 100%;
      height: 100%;
      border: 0;
      display: block;
      background: #FAFAFA;
    }
    .splash-overlay {
      position: absolute;
      inset: 0;
      background: #FAFAFA;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      z-index: 10;
      transition: opacity 280ms ease;
    }
    .splash-overlay.hidden {
      opacity: 0;
      pointer-events: none;
    }
    .splash-title {
      font-family: 'Plus Jakarta Sans', sans-serif;
      font-size: 22px;
      font-weight: 800;
      color: #18181B;
      margin-bottom: 18px;
    }
    .spinner {
      width: 28px;
      height: 28px;
      border: 3px solid #FEE2E2;
      border-top-color: #DC2626;
      border-radius: 50%;
      animation: spin 0.75s linear infinite;
    }
    .splash-credit {
      position: absolute;
      bottom: 24px;
      font-size: 13px;
      font-weight: 700;
      color: #52525B;
    }
    @keyframes spin { to { transform: rotate(360deg); } }

    .nav-bar {
      height: 44px;
      background: #FAFAFA;
      border-top: 1px solid #E4E4E7;
      display: flex;
      align-items: center;
      justify-content: space-around;
      flex-shrink: 0;
    }
    .nav-btn {
      background: none;
      border: none;
      color: #52525B;
      cursor: pointer;
      padding: 6px 18px;
      border-radius: 8px;
      font-size: 13px;
      font-weight: 600;
      display: inline-flex;
      align-items: center;
      gap: 6px;
    }
    .nav-btn:hover { background: #F4F4F5; color: #18181B; }
  </style>
</head>
<body>
  <main class="layout">
    <section class="info-panel">
      <div class="brand-row">
        <div class="app-icon" aria-hidden="true">
          <svg width="28" height="28" viewBox="0 0 108 108" fill="none">
            <path fill="#FFFFFF" d="M52,37 C46.5,33.5 39,32.5 31,34 C29.3,34.3 28,35.8 28,37.5 L28,67.5 C28,69.5 29.8,71 31.8,70.6 C39,69.3 46.2,70.3 52,73.8 L52,37 Z"/>
            <path fill="#FFFFFF" d="M56,37 C61.5,33.5 69,32.5 77,34 C78.7,34.3 80,35.8 80,37.5 L80,67.5 C80,69.5 78.2,71 76.2,70.6 C69,69.3 61.8,70.3 56,73.8 L56,37 Z"/>
          </svg>
        </div>
        <div>
          <h1>Divya Buzz Library</h1>
          <p class="subtitle">Android WebView Wrapper APK</p>
        </div>
      </div>

      <div class="card">
        <div class="meta-row">
          <span class="meta-label">Target URL</span>
          <span class="meta-value">divyabuzzlibrary.vercel.app</span>
        </div>
        <div class="divider"></div>
        <div class="meta-row">
          <span class="meta-label">Package ID</span>
          <span class="meta-value">com.vaibhavpandey.divyabuzzlibrary</span>
        </div>
        <div class="divider"></div>
        <div class="meta-row">
          <span class="meta-label">Android Support</span>
          <span class="meta-value">Android 6.0 – 15 (SDK 23–35)</span>
        </div>
        <div class="divider"></div>
        <div class="meta-row">
          <span class="meta-label">Compiled APK</span>
          <span class="meta-value">${apkSizeText}</span>
        </div>
      </div>

      <div style="display:flex;flex-direction:column;gap:10px;">
        ${apk ? `<a class="btn-primary" href="/download/DivyaBuzzLibrary.apk" download="DivyaBuzzLibrary.apk">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
          Download DivyaBuzzLibrary.apk
        </a>` : ''}
        <button class="btn-secondary" id="replaySplashBtn" type="button">Replay App Launch Splash</button>
      </div>

      <p class="credit">Made by Vaibhav Pandey</p>
    </section>

    <section class="phone-frame" aria-label="Android WebView Live Preview">
      <div class="phone-screen">
        <div class="status-bar">
          <span id="clockTime">9:41</span>
          <div class="camera-dot"></div>
          <span>5G · 100%</span>
        </div>

        <div class="webview-wrap">
          <div class="splash-overlay" id="splashOverlay">
            <div class="splash-title">Divya Buzz Library</div>
            <div class="spinner"></div>
            <div class="splash-credit">Made by Vaibhav Pandey</div>
          </div>
          <iframe
            id="webviewFrame"
            class="webview-frame"
            src="${WEBSITE_URL}"
            title="Divya Buzz Library"
            allow="clipboard-read; clipboard-write"
          ></iframe>
        </div>

        <div class="nav-bar">
          <button class="nav-btn" id="reloadBtn" type="button" title="Reload page">↻ Reload</button>
          <button class="nav-btn" id="homeBtn" type="button" title="Home">⌂ Home</button>
        </div>
      </div>
    </section>
  </main>

  <script>
    const splash = document.getElementById('splashOverlay');
    const frame = document.getElementById('webviewFrame');
    const clock = document.getElementById('clockTime');

    function updateClock() {
      const now = new Date();
      clock.textContent = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });
    }
    updateClock();
    setInterval(updateClock, 30000);

    function showAndDismissSplash() {
      splash.classList.remove('hidden');
      setTimeout(() => splash.classList.add('hidden'), 1400);
    }

    frame.addEventListener('load', () => {
      setTimeout(() => splash.classList.add('hidden'), 600);
    });
    setTimeout(() => splash.classList.add('hidden'), 2200);

    document.getElementById('replaySplashBtn').addEventListener('click', showAndDismissSplash);
    document.getElementById('reloadBtn').addEventListener('click', () => {
      frame.src = frame.src;
    });
    document.getElementById('homeBtn').addEventListener('click', () => {
      frame.src = '${WEBSITE_URL}';
    });
  </script>
</body>
</html>`;
}

const server = http.createServer((req, res) => {
  const urlPath = (req.url || '/').split('?')[0];

  if (urlPath === '/health') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ status: 'ok' }));
    return;
  }

  if (urlPath === '/download/DivyaBuzzLibrary.apk') {
    const apk = getAvailableApk();
    if (!apk) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('APK not built yet. Run ./gradlew assembleRelease first.');
      return;
    }
    res.writeHead(200, {
      'Content-Type': 'application/vnd.android.package-archive',
      'Content-Disposition': 'attachment; filename="DivyaBuzzLibrary.apk"',
      'Content-Length': apk.size,
      'Cache-Control': 'no-cache',
    });
    fs.createReadStream(apk.path).pipe(res);
    return;
  }

  res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
  res.end(renderHtml());
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`Divya Buzz Library preview server running on http://0.0.0.0:${PORT}`);
});
