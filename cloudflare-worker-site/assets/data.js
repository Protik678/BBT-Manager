/* ==========================================================================
   BBT Manager — BuildBetter (BBT) Site Data, Developer Info & Docs
   ========================================================================== */

window.BBT_SITE = {
  brand: {
    shortName: 'BBT Manager',
    fullName: 'BuildBetter Manager',
    taglineEn:
      'BuildBetter (BBT) Manager is an Android application designed to provide deeper control over apps, performance tweaks, and the system.',
    taglineHi:
      'BuildBetter (BBT) Manager ek Android utility hai jo apps, performance tweaks aur system par deep control deta hai — bina root ya root ke saath.',
    version: 'v3.0.0',
    releaseDate: 'Dec 2026',
    license: 'Apache License 2.0 (BuildBetter / BBT Fork)',
    avatarUrl: 'https://github.com/Protik678.png?size=160'
  },

  developer: {
    fullName: 'Protik Mondal',
    alias: 'MIKEY',
    brand: 'BuildBetter (BBT)',
    role: 'Independent Software Developer',
    country: 'India',
    email: 'protikmondal453@gmail.com',
    officialWebsite: 'https://bbt-manager.protikmondal453.workers.dev/',
    githubHandle: '@Protik678',
    githubUrl: 'https://github.com/Protik678',
    githubApi: 'https://api.github.com/users/Protik678',
    telegramChannel: 'https://t.me/BuildBetters',
    telegramSupport: 'https://t.me/BuildBetterDEV',
    youtubeChannel: 'https://youtube.com/@bbtweaks?si=Z07bLmCavpGu-wgg',
    youtubeHandle: '@bbtweaks',
    buyMeACoffee: 'https://buymeacoffee.com/bbtmikey',
    bioEn:
      'BBT Manager is designed, built, and maintained independently by Protik Mondal (MIKEY) under BuildBetter (BBT) in India — crafting practical Android tools, AI-powered utilities, and system tweaks.',
    bioHi:
      'BBT Manager ko India ke Independent Software Developer Protik Mondal (MIKEY) ne BuildBetter (BBT) ke under design aur develop kiya hai — practical Android tools, AI utilities aur smart system tweaks ke saath.'
  },

  i18n: {
    en: {
      nav_search: 'Search',
      nav_guide: 'Guide',
      nav_plugin: 'Plugin',
      nav_activate: 'Activate',
      nav_download: 'Download',
      lang_label: 'Language',
      badge_text: 'is out',
      badge_more: "See what's new →",
      cta_start: 'Get Started',
      cta_security: 'Security & Architecture',
      cta_activate: 'Activate',
      cta_github: 'View on GitHub',
      cta_download: 'Download',
      made_with: 'Made with ♥ in India by',
      follow_gh: 'Follow on GitHub',
      email_dev: 'Email Developer',
      connect_title: 'Connect with BuildBetter (BBT)',
      connect_about:
        'Join the official BuildBetter channels for BBT Manager builds, tweak modules, tutorials on @bbtweaks, and direct developer support.'
    },
    hi: {
      nav_search: 'Khojein',
      nav_guide: 'Guide',
      nav_plugin: 'Plugin',
      nav_activate: 'Activate',
      nav_download: 'Download',
      lang_label: 'Bhasha',
      badge_text: 'release ho gaya',
      badge_more: 'Naya kya hai →',
      cta_start: 'Shuru Karein',
      cta_security: 'Security & Architecture',
      cta_activate: 'Activate',
      cta_github: 'GitHub Dekhein',
      cta_download: 'Download',
      made_with: 'India mein ♥ se banaya gaya —',
      follow_gh: 'GitHub par Follow Karein',
      email_dev: 'Developer ko Email Karein',
      connect_title: 'BuildBetter (BBT) se Judein',
      connect_about:
        'Official BuildBetter channels join karein — BBT Manager updates, tweak modules, @bbtweaks YouTube tutorials aur direct support ke liye.'
    }
  },

  features: [
    {
      title: 'Root optional',
      titleHi: 'Root Optional (ADB + Root)',
      desc: 'Start through wireless debugging, a computer, browser WebADB, an OTG cable, or root. The same core tools work everywhere, with root unlocking deeper hooks.',
      linkText: 'How to start',
      route: '/guide/user-manual',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M17 1.01 7 1c-1.1 0-2 .9-2 2v18c0 1.1.9 2 2 2h10c1.1 0 2-.9 2-2V3c0-1.1-.9-1.99-2-1.99zM17 19H7V5h10v14z"/></svg>'
    },
    {
      title: 'QuickShell',
      titleHi: 'QuickShell Terminal',
      desc: 'A terminal inside the app running with the BBT server privileges. Includes saved snippets, output search, unlimited scrollback, and compatibility mode.',
      linkText: 'Learn more',
      route: '/guide/app-tour',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M20 4H4c-1.11 0-2 .9-2 2v12c0 1.1.89 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.89-2-2-2zm0 14H4V8h16v10zm-2-1h-6v-2h6v2zM7.5 17l-1.41-1.41L8.67 13l-2.59-2.59L7.5 9l4 4-4 4z"/></svg>'
    },
    {
      title: 'Run in any terminal',
      titleHi: 'Kisi bhi Terminal me Chalayein',
      desc: '<code>bbtsh</code> brings the same privileged shell directly to Termux and other terminals, with zero extra setup and full interactive session support.',
      linkText: 'Set up bbtsh',
      route: '/guide/bbtsh',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M9.4 16.6 4.8 12l4.6-4.6L8 6l-6 6 6 6 1.4-1.4zm5.2 0 4.6-4.6-4.6-4.6L16 6l6 6-6 6-1.4-1.4z"/></svg>'
    },
    {
      title: 'Privilege manager',
      titleHi: 'Privilege Manager',
      desc: 'Decide per app whether it may access BBT Manager — <b>Allowed</b>, <b>Ask</b>, or <b>Denied</b> — and launch, clear, force-stop, or disable apps from one menu.',
      linkText: 'Learn more',
      route: '/guide/privilege',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 1 3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-1 16-4-4 1.41-1.41L11 14.17l6.59-6.59L19 9l-8 8z"/></svg>'
    },
    {
      title: 'Permissions & app-ops',
      titleHi: 'Permissions & App-Ops',
      desc: 'Grant runtime permissions, configure special access, and tune every Android app-op — including custom OEM ROM ops — per package or whole UID.',
      linkText: 'Learn more',
      route: '/guide/privilege',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M17 7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h10c2.76 0 5-2.24 5-5s-2.24-5-5-5zm0 8c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3z"/></svg>'
    },
    {
      title: 'Plugins (unrooted modules)',
      titleHi: 'BBT Plugins & Tweaks',
      desc: 'Extend BBT Manager with BuildBetter optimization modules that do not require root. They start with the server and can restore after a reboot.',
      linkText: 'What is a plugin?',
      route: '/plugin/what-is-plugin',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M20.5 11H19V7c0-1.1-.9-2-2-2h-4V3.5C13 2.12 11.88 1 10.5 1S8 2.12 8 3.5V5H4c-1.1 0-1.99.9-1.99 2v3.8H3.5c1.49 0 2.7 1.21 2.7 2.7s-1.21 2.7-2.7 2.7H2V20c0 1.1.9 2 2 2h3.8v-1.5c0-1.49 1.21-2.7 2.7-2.7 1.49 0 2.7 1.21 2.7 2.7V22H17c1.1 0 2-.9 2-2v-4h1.5c1.38 0 2.5-1.12 2.5-2.5S21.88 11 20.5 11z"/></svg>'
    },
    {
      title: 'WebUI',
      titleHi: 'WebUI Engine',
      desc: 'Plugins can ship rich web dashboards that execute shell commands through BBT Manager, compatible with KernelSU WebUI API and home-screen pinning.',
      linkText: 'WebUI API',
      route: '/plugin/webui-api',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zm6.93 6h-2.95a15.65 15.65 0 0 0-1.38-3.56A8.03 8.03 0 0 1 18.92 8zM12 4.04c.83 1.2 1.48 2.53 1.91 3.96h-3.82c.43-1.43 1.08-2.76 1.91-3.96zM4.26 14C4.1 13.36 4 12.69 4 12s.1-1.36.26-2h3.38c-.08.66-.14 1.32-.14 2s.06 1.34.14 2H4.26zm.82 2h2.95c.32 1.25.78 2.45 1.38 3.56A7.99 7.99 0 0 1 5.08 16zm2.95-8H5.08a7.99 7.99 0 0 1 4.33-3.56A15.65 15.65 0 0 0 8.03 8zM12 19.96c-.83-1.2-1.48-2.53-1.91-3.96h3.82c-.43 1.43-1.08 2.76-1.91 3.96zM14.34 14H9.66c-.09-.66-.16-1.32-.16-2s.07-1.35.16-2h4.68c.09.65.16 1.32.16 2s-.07 1.34-.16 2zm.25 5.56c.6-1.11 1.06-2.31 1.38-3.56h2.95a8.03 8.03 0 0 1-4.33 3.56zM16.36 14c.08-.66.14-1.32.14-2s-.06-1.34-.14-2h3.38c.16.64.26 1.31.26 2s-.1 1.36-.26 2h-3.38z"/></svg>'
    },
    {
      title: 'Settings Editor',
      titleHi: 'Settings & Prop Editor',
      desc: 'Browse and edit Global, Secure, and System settings, device properties, and server environment variables, and pin frequent tweaks as Quick Settings.',
      linkText: 'Learn more',
      route: '/guide/app-tour',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10zm-6-4h2V7h4V5h-4V3h-2v6z"/></svg>'
    },
    {
      title: 'Shizuku compatibility',
      titleHi: 'Shizuku Compatibility',
      desc: 'Apps built on Shizuku-API connect seamlessly to BBT Manager with certificate-bound grants, stealth mode protection, and native permission prompts.',
      linkText: 'Learn more',
      route: '/guide/shizuku-compatibility',
      icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="m22 8-4-4v3H3v2h15v3l4-4zM2 16l4 4v-3h15v-2H6v-3l-4 4z"/></svg>'
    }
  ],

  sidebar: [
    {
      title: 'Activation',
      items: [
        { title: 'Activate from the Browser', route: '/activate', icon: 'usb' }
      ]
    },
    {
      title: 'Getting started',
      items: [
        { title: 'What is BBT Manager?', route: '/guide/what-is-bbt-manager', icon: 'info' },
        { title: 'Security & Architecture', route: '/guide/security', icon: 'shield' },
        { title: 'User Manual', route: '/guide/user-manual', icon: 'play' },
        { title: 'Start with Wireless Debugging', route: '/guide/start-wireless', icon: 'play' },
        { title: 'Start with a Computer (adb)', route: '/guide/start-computer', icon: 'usb' }
      ]
    },
    {
      title: 'Using the app',
      items: [
        { title: 'App Tour', route: '/guide/app-tour', icon: 'compass' },
        { title: 'Privilege & Permissions', route: '/guide/privilege', icon: 'key' },
        { title: 'Run in Any Terminal (bbtsh)', route: '/guide/bbtsh', icon: 'code' },
        { title: 'Shizuku Compatibility', route: '/guide/shizuku-compatibility', icon: 'swap' },
        { title: 'FAQ', route: '/guide/faq', icon: 'help' }
      ]
    },
    {
      title: 'For developers',
      items: [
        { title: 'Connect with an App', route: '/guide/connect-app', icon: 'link' },
        { title: 'BBTShellService', route: '/guide/shell-service', icon: 'gear' },
        { title: 'Tips & Demo App', route: '/guide/connect-tips', icon: 'bulb' }
      ]
    },
    {
      title: 'Plugin',
      items: [
        { title: 'What is Plugin?', route: '/plugin/what-is-plugin', icon: 'puzzle' },
        { title: 'Plugin Installer', route: '/plugin/plugin-installer', icon: 'puzzle' },
        { title: 'Environment & Paths', route: '/plugin/environment', icon: 'folder' },
        { title: 'WebUI API', route: '/plugin/webui-api', icon: 'globe' },
        { title: 'Re-ignite (Reboot System)', route: '/plugin/re-ignite', icon: 'refresh' }
      ]
    },
    {
      title: 'Releases',
      items: [
        { title: 'Download BBT Manager', route: '/download', icon: 'download' }
      ]
    }
  ],

  pages: {
    '/activate': {
      title: 'Activate from the Browser',
      icon: 'usb',
      special: 'activate',
      toc: ['Steps', 'Requirements', 'What this page does'],
      html: `
        <p>Start <strong>BBT Manager</strong> directly from this page over USB. It runs the same starter command as <a href="#/guide/start-computer">Start with a Computer (adb)</a>, except your browser speaks to the Android device via WebUSB — so you don't need to install platform-tools or <code>adb</code> on your PC.</p>

        <div class="bbt-activate-card" id="bbt-webadb-box">
          <div class="bbt-activate-status">
            <span class="bbt-status-dot" id="bbt-adb-dot"></span>
            <span id="bbt-adb-status-text">Not connected</span>
          </div>
          <div class="bbt-activate-btns">
            <button type="button" class="bbt-btn brand bbt-btn-sm" id="bbt-adb-connect">Connect USB Device</button>
            <button type="button" class="bbt-btn alt bbt-btn-sm" id="bbt-adb-run" disabled>Activate BBT Server</button>
            <button type="button" class="bbt-btn alt bbt-btn-sm" id="bbt-adb-clear" style="display:none;">Clear Log</button>
          </div>
          <div class="bbt-terminal-log" id="bbt-adb-log"></div>
        </div>

        <h2 id="steps">Steps</h2>
        <ol>
          <li>Install <a href="#/download">BBT Manager</a> on your Android device.</li>
          <li>Enable <strong>Developer Options</strong> and <strong>USB Debugging</strong> on the device.</li>
          <li>Connect the device with a USB data cable, click <strong>Connect USB Device</strong>, and select your phone from the browser prompt.</li>
          <li>On your phone screen, tap <strong>Allow USB debugging</strong> (recommended: check <em>Always allow from this computer</em>).</li>
          <li>Click <strong>Activate BBT Server</strong>. Once the starter finishes, BBT Manager switches to active status.</li>
        </ol>

        <h2 id="requirements">Requirements</h2>
        <ul>
          <li>A Chromium-based desktop browser (Chrome, Edge, Brave) or Chrome on Android (via OTG) with <strong>WebUSB</strong> support.</li>
          <li>Served over <code>https://</code> or <code>http://localhost</code> (WebUSB security requirement).</li>
          <li>No other ADB daemon holding the USB interface on your PC (if active, run <code>adb kill-server</code> first).</li>
        </ul>

        <h2 id="what-this-page-does">What this page does</h2>
        <p>The WebADB starter negotiates a real encrypted ADB handshake locally in your browser using <code>@yume-chan/adb</code> — zero device data is ever sent to any external server. Once connected, it:</p>
        <ol>
          <li>Checks TCP config via <code>content call --uri content://com.buildbetter.manager.server --method getTcpConfig</code> and switches ADB to TCP if enabled in BBT Manager.</li>
          <li>Locates the installed package with <code>pm path com.buildbetter.manager</code> and finds <code>&lt;apkDir&gt;/lib/&lt;abi&gt;/libaxeron.so</code>.</li>
          <li>Runs the native starter binary and confirms that <code>axeron_server</code> stays alive via <code>pidof axeron_server</code>.</li>
        </ol>
      `
    },

    '/download': {
      title: 'Download',
      icon: 'download',
      special: 'download',
      toc: ['Latest Release', 'Extras', 'Release notes', 'Older releases'],
      html: `
        <p>Pick the APK matching your device's CPU architecture. Once installed, follow the <a href="#/guide/user-manual">User Manual</a> to start it, or <a href="#/activate">activate it from this browser</a>.</p>

        <div class="bbt-release-card">
          <div class="bbt-release-top">
            <div>
              <div class="bbt-release-meta">
                <span class="bbt-latest-tag">Latest</span>
                <span class="bbt-release-date">Dec 2026 • BuildBetter (BBT)</span>
              </div>
              <h2 class="bbt-release-version" id="latest-release">v3.0.0</h2>
              <p class="bbt-release-sub">Built by Protik Mondal (MIKEY) • Official GitHub &amp; Telegram Releases</p>
            </div>
            <a class="bbt-btn brand" href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">
              <svg viewBox="0 0 24 24" fill="currentColor" width="16" height="16"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>
              Download arm64-v8a
            </a>
          </div>

          <div class="bbt-arch-list">
            <div class="bbt-arch-row">
              <div>
                <div class="bbt-arch-name">arm64-v8a <span class="bbt-rec-pill">Recommended</span></div>
                <div class="bbt-arch-desc">Most modern Android phones (64-bit ARM) · ~5.9 MB</div>
              </div>
              <a class="bbt-dl-btn" href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">Download</a>
            </div>
            <div class="bbt-arch-row">
              <div>
                <div class="bbt-arch-name">armeabi-v7a</div>
                <div class="bbt-arch-desc">Older 32-bit ARM devices · ~5.7 MB</div>
              </div>
              <a class="bbt-dl-btn" href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">Download</a>
            </div>
            <div class="bbt-arch-row">
              <div>
                <div class="bbt-arch-name">x86_64</div>
                <div class="bbt-arch-desc">Android emulators &amp; x86 devices · ~5.8 MB</div>
              </div>
              <a class="bbt-dl-btn" href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">Download</a>
            </div>
            <div class="bbt-arch-row">
              <div>
                <div class="bbt-arch-name">universal</div>
                <div class="bbt-arch-desc">Works on every CPU ABI, larger APK · ~8.0 MB</div>
              </div>
              <a class="bbt-dl-btn" href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">Download</a>
            </div>
          </div>

          <p style="margin-top:16px;font-size:13.5px;color:var(--bbt-text-2);">Not sure which one to pick? Choose <strong>arm64-v8a</strong>, or grab <strong>universal</strong> if it does not install. Mirror builds are also posted on <a href="https://t.me/BuildBetters" target="_blank" rel="noopener noreferrer">Telegram (@BuildBetters)</a>.</p>
        </div>

        <h2 id="extras">Extras</h2>
        <div class="bbt-release-card" style="padding:18px 22px;">
          <div class="bbt-arch-list" style="margin-top:0;">
            <div class="bbt-arch-row">
              <div>
                <div class="bbt-arch-name">BBT-Tweaks-Starter-Module.zip</div>
                <div class="bbt-arch-desc">Official BuildBetter starter plugin with WebUI dashboard · 42 KB</div>
              </div>
              <a class="bbt-dl-btn" href="https://t.me/BuildBetters" target="_blank" rel="noopener noreferrer">Get on Telegram</a>
            </div>
            <div class="bbt-arch-row">
              <div>
                <div class="bbt-arch-name">Demo-bbtsh-Sample.apk</div>
                <div class="bbt-arch-desc">Example Android client demonstrating BBT Shell API integration · 1.3 MB</div>
              </div>
              <a class="bbt-dl-btn" href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">GitHub</a>
            </div>
          </div>
        </div>

        <h2 id="release-notes">Release notes</h2>
        <div class="bbt-callout warning">
          <div class="bbt-callout-title">Security &amp; Permission Isolation</div>
          <p>Every route to BBT Manager's privileged shell goes through per-app certificate verification and explicit user approval. Apps must target BBT API v3 or use Shizuku compatibility.</p>
        </div>
        <ul>
          <li><strong>Per-App Capability Tokens:</strong> BBT server issues UID-scoped &amp; signature-bound tokens that stop immediately when revoked.</li>
          <li><strong>Stealth Mode:</strong> Unapproved apps receive zero response — keeping BBT Manager invisible to apps you haven't trusted.</li>
          <li><strong>Watchdog Auto-Start:</strong> Optional Wi-Fi-aware watchdog restores server state after reboot when wireless debugging is ready.</li>
          <li><strong>QuickShell &amp; Settings Editor:</strong> Live search inside terminal output, Global/Secure/System settings editing, and pinned Quick Settings.</li>
        </ul>

        <h2 id="older-releases">Older releases</h2>
        <div class="bbt-accordion-list">
          <details class="bbt-accordion">
            <summary>v2.1.0 <span>BuildBetter Legacy</span></summary>
            <div class="bbt-accordion-content">
              <p>Introduced WebUI Bridge v2, improved non-root App-Ops editor, and added one-tap Wireless Debugging pairing.</p>
            </div>
          </details>
          <details class="bbt-accordion">
            <summary>v2.0.0 <span>Plugin Engine Overhaul</span></summary>
            <div class="bbt-accordion-content">
              <p>Rebuilt plugin installer for unrooted modules, added <code>bbtsh</code> Termux CLI wrapper, and refreshed Material dark theme.</p>
            </div>
          </details>
          <details class="bbt-accordion">
            <summary>v1.4.0 <span>Initial Public BBT Release</span></summary>
            <div class="bbt-accordion-content">
              <p>First public BuildBetter (BBT) release by Protik Mondal (MIKEY) featuring ADB shell executor and bloatware disabler.</p>
            </div>
          </details>
        </div>
      `
    },

    '/guide/what-is-bbt-manager': {
      title: 'What is BBT Manager?',
      icon: 'info',
      toc: ['Why BBT Manager?', 'Key Capabilities', 'Official BuildBetter Links'],
      html: `
        <div class="bbt-callout warning">
          <div class="bbt-callout-title">BBT Manager 3.0 Security Architecture</div>
          <p>Every external app requesting BBT Manager's shell or system API must be explicitly approved and bound to its APK signing certificate. See <a href="#/guide/security">Security &amp; Architecture</a>.</p>
        </div>

        <p><strong>BBT Manager</strong> (by <strong>BuildBetter / BBT</strong>) is an inclusive, high-craft Android system &amp; application manager built by independent Indian developer <strong>Protik Mondal (MIKEY)</strong>. Instead of locking power-user tools strictly behind root access, BBT Manager treats <strong>Non-Root / ADB mode</strong> as a first-class citizen while seamlessly unlocking optional root capabilities when available.</p>

        <h2 id="why-bbt-manager">Why BBT Manager?</h2>
        <ul>
          <li>Most Android tweaking &amp; manager apps require custom kernels, Magisk/KernelSU, or unlocked bootloaders.</li>
          <li>Many users and developers want fine-grained app control, debloating, App-Ops tuning, and shell automation without voiding warranty or breaking banking apps.</li>
          <li>BBT Manager bridges that gap cleanly — delivering ADB-level control, unrooted plugins, and WebUI dashboards in one cohesive app.</li>
        </ul>

        <h2 id="key-capabilities">Key Capabilities</h2>
        <ul>
          <li><strong>Shell Executor &amp; QuickShell:</strong> Run commands directly in ADB (UID 2000) or Root (UID 0) context with snippets and live search.</li>
          <li><strong>Any Terminal (<code>bbtsh</code>):</strong> Use the same elevated shell inside Termux or any Android terminal emulator.</li>
          <li><strong>Plugin &amp; Tweak Modules:</strong> Extend BBT Manager with BuildBetter modules that start alongside the server.</li>
          <li><strong>WebUI Engine:</strong> Render interactive module control panels right inside the app or pinned to your launcher.</li>
          <li><strong>Settings &amp; App-Ops Control:</strong> Edit Global/Secure/System keys, permissions, and special access without typing repetitive <code>adb</code> commands.</li>
        </ul>

        <h2 id="official-buildbetter-links">Official BuildBetter Links</h2>
        <ul>
          <li><strong>Developer:</strong> Protik Mondal (MIKEY) — Independent Software Developer, India</li>
          <li><strong>GitHub:</strong> <a href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">github.com/Protik678</a></li>
          <li><strong>Telegram Channel:</strong> <a href="https://t.me/BuildBetters" target="_blank" rel="noopener noreferrer">t.me/BuildBetters</a></li>
          <li><strong>Telegram Support:</strong> <a href="https://t.me/BuildBetterDEV" target="_blank" rel="noopener noreferrer">t.me/BuildBetterDEV</a></li>
          <li><strong>YouTube Tutorials:</strong> <a href="https://youtube.com/@bbtweaks?si=Z07bLmCavpGu-wgg" target="_blank" rel="noopener noreferrer">youtube.com/@bbtweaks</a></li>
          <li><strong>Buy Me a Coffee:</strong> <a href="https://buymeacoffee.com/bbtmikey" target="_blank" rel="noopener noreferrer">buymeacoffee.com/bbtmikey</a></li>
          <li><strong>Email:</strong> <a href="mailto:protikmondal453@gmail.com">protikmondal453@gmail.com</a></li>
        </ul>
        <p style="font-size:13px;color:var(--bbt-text-2);margin-top:12px;">Open-source attribution: BBT Manager is forked from <a href="https://github.com/fahrez182/AxManager" target="_blank" rel="noopener noreferrer">AxManager</a> (Apache License 2.0 by FahrezRB), incorporating components from Shizuku, Magisk BusyBox/resetprop, and KernelSU WebUI APIs.</p>
      `
    },

    '/guide/security': {
      title: 'Security & Architecture',
      icon: 'shield',
      toc: ['Certificate-Bound Grants', 'Stealth Mode', 'WebUI Isolation'],
      html: `
        <p>BBT Manager 3.0 enforces strict capability isolation so privileged ADB or Root access is never leaked to untrusted applications.</p>

        <h2 id="certificate-bound-grants">Certificate-Bound Grants</h2>
        <p>Permission grants are bound to both the target app's package UID and its APK signing certificate digest. If an app is uninstalled and another app reuses its UID, or if an app is re-signed with a different key, BBT Manager automatically invalidates the prior grant and prompts again.</p>

        <h2 id="stealth-mode">Stealth Mode</h2>
        <p>Enable <strong>BBT Stealth Mode</strong> inside <em>Settings → Environment</em> to make BBT Manager invisible to unapproved apps — including Shizuku-compatible clients. Unlisted apps receive no permission dialog and no binder response.</p>

        <h2 id="webui-isolation">WebUI Isolation</h2>
        <p>Plugin WebUI pages run inside a hardened WebView with strict Content Security Policy (CSP) headers. External websites open in your system browser and cannot frame or post messages to the local BBT shell bridge.</p>
      `
    },

    '/guide/user-manual': {
      title: 'User Manual',
      icon: 'play',
      toc: ['Choosing a Start Mode', 'Post-Reboot Behavior', 'Quick Troubleshooting'],
      html: `
        <p>BBT Manager runs a local background server process with ADB (<code>shell</code>) or Root (<code>su</code>) privileges. Pick whichever activation path fits your setup:</p>

        <h2 id="choosing-a-start-mode">Choosing a Start Mode</h2>
        <ul>
          <li><strong>Wireless Debugging (Android 11+):</strong> Pair once using a 6-digit pairing code — no PC required. <a href="#/guide/start-wireless">Read guide →</a></li>
          <li><strong>Browser WebADB:</strong> Plug your phone into a computer or another phone via USB and activate right from this website. <a href="#/activate">Open Activate →</a></li>
          <li><strong>Computer (ADB CLI):</strong> Run a single <code>adb shell</code> command from Windows, macOS, or Linux. <a href="#/guide/start-computer">Read guide →</a></li>
          <li><strong>Root Mode:</strong> If your device has Magisk, KernelSU, or APatch, grant root once and BBT Manager starts automatically on boot.</li>
        </ul>

        <h2 id="post-reboot-behavior">Post-Reboot Behavior</h2>
        <p>On non-rooted devices, Android clears ADB background processes whenever you reboot. BBT Manager's optional <strong>Watchdog Service</strong> monitors Wi-Fi &amp; Wireless Debugging after boot so you can re-ignite with one tap.</p>

        <h2 id="quick-troubleshooting">Quick Troubleshooting</h2>
        <p>Need help with OEM restrictions (MIUI / HyperOS / ColorOS / OneUI)? Reach out on <a href="https://t.me/BuildBetterDEV" target="_blank" rel="noopener noreferrer">Telegram Support (@BuildBetterDEV)</a> or watch setup walkthroughs on <a href="https://youtube.com/@bbtweaks?si=Z07bLmCavpGu-wgg" target="_blank" rel="noopener noreferrer">@bbtweaks</a>.</p>
      `
    },

    '/guide/start-wireless': {
      title: 'Start with Wireless Debugging',
      icon: 'play',
      toc: ['Prerequisites', 'Pairing Steps', 'MIUI & ColorOS Notes'],
      html: `
        <p>On Android 11 and higher, you can activate BBT Manager directly on your phone using Android's built-in Wireless Debugging — zero PC needed.</p>
        <h2 id="prerequisites">Prerequisites</h2>
        <ul>
          <li>Android 11+ connected to Wi-Fi (or a local hotspot).</li>
          <li><strong>Developer Options</strong> enabled (tap <em>Build Number</em> 7 times in Settings → About phone).</li>
        </ul>
        <h2 id="pairing-steps">Pairing Steps</h2>
        <ol>
          <li>Open BBT Manager and tap <strong>Start → Wireless Debugging</strong>.</li>
          <li>Tap <strong>Pair</strong> when prompted for notification permission, then open <em>Developer Options → Wireless Debugging → Pair device with pairing code</em>.</li>
          <li>Enter the 6-digit pairing code directly in BBT Manager's floating notification input.</li>
          <li>Return to BBT Manager — the server starts automatically within 2 seconds.</li>
        </ol>
        <h2 id="miui-coloros-notes">MIUI &amp; ColorOS Notes</h2>
        <p>On Xiaomi HyperOS/MIUI, also enable <strong>USB Debugging (Security settings)</strong> if you plan to inject input events or modify secure settings. On Realme/OPPO ColorOS, enable <strong>Disable Permission Monitoring</strong> at the bottom of Developer Options.</p>
      `
    },

    '/guide/start-computer': {
      title: 'Start with a Computer (adb)',
      icon: 'usb',
      toc: ['Command', 'TCP Mode'],
      html: `
        <p>If your device runs Android 10 or below, or if you don't have Wi-Fi handy, start BBT Manager from any PC with ADB installed (or use <a href="#/activate">Browser Activation</a> without installing ADB).</p>
        <h2 id="command">Command</h2>
        <p>Connect your phone with USB Debugging enabled, verify <code>adb devices</code> lists it, and copy the exact starter path from BBT Manager (<em>Activate → Start by connecting to a computer → View Command</em>):</p>
        <pre data-lang="bash"><code>adb shell /data/app/~~.../com.buildbetter.manager-.../lib/arm64/libaxeron.so</code></pre>
        <p>Or resolve and start the installed starter binary dynamically:</p>
        <pre data-lang="bash"><code>adb shell sh -c 'APK=$(pm path com.buildbetter.manager | head -n1 | cut -d: -f2); exec "\${APK%/*}"/lib/*/libaxeron.so'</code></pre>
        <h2 id="tcp-mode">TCP Mode</h2>
        <p>To keep ADB over TCP alive until the next reboot (allowing wireless re-activation even after disconnecting USB), run:</p>
        <pre data-lang="bash"><code>adb tcpip 5555</code></pre>
      `
    },

    '/guide/app-tour': {
      title: 'App Tour',
      icon: 'compass',
      toc: ['QuickShell', 'Settings Editor', 'App & Package Inspector'],
      html: `
        <p>Explore the built-in modules that ship inside BBT Manager out of the box.</p>
        <h2 id="quickshell">QuickShell</h2>
        <p>QuickShell gives you an elevated interactive terminal right inside BBT Manager. Save frequent commands as one-tap snippets, search across tens of thousands of log lines, and toggle compatibility mode for OEM shells.</p>
        <h2 id="settings-editor">Settings Editor</h2>
        <p>Browse and modify <code>global</code>, <code>secure</code>, and <code>system</code> Android settings tables, read <code>getprop</code> values, and pin your favorite keys as Quick Settings tiles.</p>
        <h2 id="app-package-inspector">App &amp; Package Inspector</h2>
        <p>Inspect UIDs, signing certificate SHA-256 hashes, battery optimization states, and freeze or trim caches for any installed package.</p>
      `
    },

    '/guide/privilege': {
      title: 'Privilege & Permissions',
      icon: 'key',
      toc: ['Access States', 'Special Access & App-Ops'],
      html: `
        <p>Control exactly which applications can leverage BBT Manager's elevated server.</p>
        <h2 id="access-states">Access States</h2>
        <ul>
          <li><strong>Allowed:</strong> App can bind to BBT Service silently using its verified signing certificate.</li>
          <li><strong>Ask:</strong> BBT Manager prompts you on first request.</li>
          <li><strong>Denied:</strong> All requests are rejected immediately (or silently dropped in Stealth Mode).</li>
        </ul>
        <h2 id="special-access">Special Access &amp; App-Ops</h2>
        <p>Toggle runtime permissions and low-level <code>appops</code> flags (background run, install packages, display over other apps, wake locks, and OEM-specific ops) per package or shared UID.</p>
      `
    },

    '/guide/bbtsh': {
      title: 'Run in Any Terminal (bbtsh)',
      icon: 'code',
      toc: ['Setup in Termux', 'Usage Examples'],
      html: `
        <p><code>bbtsh</code> brings BBT Manager's privileged shell to Termux, MT Manager terminal, or any Android terminal app without installing extra binaries inside those apps.</p>
        <h2 id="setup-in-termux">Setup in Termux</h2>
        <p>In BBT Manager, open <strong>QuickShell → Export bbtsh</strong> to copy the lightweight launcher script to your clipboard or <code>/sdcard</code>, then run:</p>
        <pre data-lang="bash"><code>bbtsh -c "dumpsys battery"
bbtsh   # launches full interactive ADB/Root PTY session</code></pre>
        <h2 id="usage-examples">Usage Examples</h2>
        <pre data-lang="bash"><code>bbtsh -c "pm list packages -3"
bbtsh -c "settings put global animator_duration_scale 0.5"</code></pre>
      `
    },

    '/guide/shizuku-compatibility': {
      title: 'Shizuku Compatibility',
      icon: 'swap',
      toc: ['How it Works', 'Supported Apps'],
      html: `
        <p>BBT Manager implements a compatible binder bridge for apps built on the standard Shizuku-API.</p>
        <h2 id="how-it-works">How it Works</h2>
        <p>When Shizuku Compatibility is enabled in BBT Settings, compatible apps automatically discover BBT Manager as their privilege provider while still passing through BBT's certificate-bound permission manager.</p>
        <h2 id="supported-apps">Supported Apps</h2>
        <p>Works with popular package managers, permission controllers, freeze tools, and automation apps that support Shizuku — all managed cleanly from one dashboard.</p>
      `
    },

    '/guide/faq': {
      title: 'FAQ',
      icon: 'help',
      toc: ['General Questions', 'Support'],
      html: `
        <h2 id="general-questions">General Questions</h2>
        <p><strong>Does BBT Manager require root?</strong><br/>No! Wireless Debugging or ADB activation unlocks almost all features without root. Root is strictly optional.</p>
        <p><strong>Is it safe for banking apps?</strong><br/>Yes. Because BBT Manager does not require unlocking your bootloader or modifying <code>/system</code>, SafetyNet / Play Integrity remains intact.</p>
        <h2 id="support">Support</h2>
        <p>Join <a href="https://t.me/BuildBetterDEV" target="_blank" rel="noopener noreferrer">Telegram Support (@BuildBetterDEV)</a>, follow updates on <a href="https://t.me/BuildBetters" target="_blank" rel="noopener noreferrer">@BuildBetters</a>, support on <a href="https://buymeacoffee.com/bbtmikey" target="_blank" rel="noopener noreferrer">Buy Me a Coffee</a>, or email <a href="mailto:protikmondal453@gmail.com">protikmondal453@gmail.com</a>.</p>
      `
    },

    '/guide/connect-app': {
      title: 'Connect with an App',
      icon: 'link',
      toc: ['Gradle Dependency', 'Requesting Permission'],
      html: `
        <p>Third-party Android developers can integrate directly with BBT Manager using the lightweight BBT Client SDK.</p>
        <h2 id="gradle-dependency">Gradle Dependency</h2>
        <pre data-lang="kotlin"><code>dependencies {
    implementation("com.buildbetter.bbt:client-api:3.0.0")
}</code></pre>
        <h2 id="requesting-permission">Requesting Permission</h2>
        <pre data-lang="kotlin"><code>if (BBTClient.pingBinder()) {
    if (!BBTClient.hasPermission()) {
        BBTClient.requestPermission(REQUEST_CODE)
    }
}</code></pre>
      `
    },

    '/guide/shell-service': {
      title: 'BBTShellService',
      icon: 'gear',
      toc: ['Executing Commands', 'Streaming Output'],
      html: `
        <p>Use <code>BBTShellService</code> from your connected Android app to run non-blocking shell commands or bind an AIDL user service inside the server process.</p>
        <h2 id="executing-commands">Executing Commands</h2>
        <pre data-lang="kotlin"><code>val result = BBTShellService.exec("pm path com.android.settings")
println(result.stdout)</code></pre>
        <h2 id="streaming-output">Streaming Output</h2>
        <p>Long-running commands stream line-by-line callbacks without blocking your app's main UI thread.</p>
      `
    },

    '/guide/connect-tips': {
      title: 'Tips & Demo App',
      icon: 'bulb',
      toc: ['Best Practices', 'Demo Repository'],
      html: `
        <h2 id="best-practices">Best Practices</h2>
        <ul>
          <li>Always handle <code>BBTClient.hasPermission() == false</code> gracefully when Stealth Mode is active.</li>
          <li>Cache Binder proxies lightly and listen for <code>onBinderDead</code> to re-bind cleanly if the user restarts BBT Server.</li>
        </ul>
        <h2 id="demo-repository">Demo Repository</h2>
        <p>Check <a href="https://github.com/Protik678" target="_blank" rel="noopener noreferrer">github.com/Protik678</a> for sample apps and BuildBetter developer utilities.</p>
      `
    },

    '/plugin/what-is-plugin': {
      title: 'What is Plugin?',
      icon: 'puzzle',
      toc: ['Unrooted Modules', 'Module Structure'],
      html: `
        <p>BBT Plugins are modular ZIP packages designed for BuildBetter (BBT) Manager. Unlike traditional Magisk modules that patch system partitions, BBT plugins run cleanly in userspace/ADB space and work on non-rooted devices.</p>
        <h2 id="unrooted-modules">Unrooted Modules</h2>
        <p>Plugins can apply performance profiles, tune system settings, schedule background cleanups, expose CLI tools, and ship interactive WebUI control panels.</p>
        <h2 id="module-structure">Module Structure</h2>
        <pre data-lang="text"><code>my-bbt-plugin.zip
├── module.prop
├── service.sh
├── action.sh
└── webroot/
    └── index.html</code></pre>
      `
    },

    '/plugin/plugin-installer': {
      title: 'Plugin Installer',
      icon: 'puzzle',
      toc: ['Installing a ZIP', 'Lifecycle Scripts'],
      html: `
        <h2 id="installing-a-zip">Installing a ZIP</h2>
        <p>Open the <strong>Plugins</strong> tab in BBT Manager, tap <strong>Install from storage</strong>, and select your <code>.zip</code> module. Live installation logs appear directly in the sheet.</p>
        <h2 id="lifecycle-scripts">Lifecycle Scripts</h2>
        <p><code>post-fs-data</code> is replaced in unrooted mode by <code>service.sh</code>, which executes automatically whenever the BBT Server boots or re-ignites.</p>
      `
    },

    '/plugin/environment': {
      title: 'Environment & Paths',
      icon: 'folder',
      toc: ['Standard Variables', 'Directory Layout'],
      html: `
        <h2 id="standard-variables">Standard Variables</h2>
        <p>Every plugin script receives standardized BBT / Axeron environment variables:</p>
        <pre data-lang="bash"><code>AXERON=true
AXERONVER=30000
AXERONDIR="/data/user_de/0/com.android.shell/axeron" # or /data/adb/axeron in root mode
MODPATH="$AXERONDIR/plugins/&lt;plugin_id&gt;"</code></pre>
        <h2 id="directory-layout">Directory Layout</h2>
        <p>Binaries inside <code>system/bin</code> are linked into <code>$AXERONXBIN</code> and appended to <code>PATH</code> inside QuickShell and <code>axsh</code>.</p>
      `
    },

    '/plugin/webui-api': {
      title: 'WebUI API',
      icon: 'globe',
      toc: ['Bridge Methods', 'Pin to Home Screen'],
      html: `
        <p>BBT Manager's WebUI engine is compatible with KernelSU's WebUI JS API, letting module creators build responsive dashboards with HTML/CSS/JS.</p>
        <h2 id="bridge-methods">Bridge Methods</h2>
        <pre data-lang="javascript"><code>import { exec, toast } from 'kernelsu';

const { errno, stdout } = await exec('getprop ro.build.version.release');
if (errno === 0) toast('Android ' + stdout.trim());</code></pre>
        <h2 id="pin-to-home-screen">Pin to Home Screen</h2>
        <p>Users can pin any plugin's WebUI directly to their Android launcher as a standalone shortcut.</p>
      `
    },

    '/plugin/re-ignite': {
      title: 'Re-ignite (Reboot System)',
      icon: 'refresh',
      toc: ['How Re-ignite Works'],
      html: `
        <h2 id="how-re-ignite-works">How Re-ignite Works</h2>
        <p><strong>Re-ignite</strong> smoothly restarts the BBT Server and re-runs all enabled plugin <code>service.sh</code> hooks without rebooting your phone — ideal when updating module configurations or testing tweaks on the fly.</p>
      `
    }
  }
};
