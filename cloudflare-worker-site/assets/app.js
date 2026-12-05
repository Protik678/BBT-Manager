/* ==========================================================================
   BBT Manager — Interactive SPA Router, Theme, Search, GitHub Sync & WebADB
   ========================================================================== */

(() => {
  const { brand, developer, i18n, features, sidebar, pages } = window.BBT_SITE;

  const ICONS = {
    usb: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M15 7v4h1v2h-3V5h2l-3-4-3 4h2v8H8v-2.07c.7-.37 1.2-1.08 1.2-1.93 0-1.21-.99-2.2-2.2-2.2-1.21 0-2.2.99-2.2 2.2 0 .85.5 1.56 1.2 1.93V13c0 1.11.89 2 2 2h3v3.05c-.71.37-1.2 1.1-1.2 1.95 0 1.22.99 2.2 2.2 2.2 1.21 0 2.2-.98 2.2-2.2 0-.85-.49-1.58-1.2-1.95V15h3c1.11 0 2-.89 2-2v-2h1V7h-4z"/></svg>',
    info: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M11 7h2v2h-2zm0 4h2v6h-2zm1-9C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z"/></svg>',
    shield: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 1 3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-1 16-4-4 1.41-1.41L11 14.17l6.59-6.59L19 9l-8 8z"/></svg>',
    play: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M10 16.5l6-4.5-6-4.5v9zM12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z"/></svg>',
    compass: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 10.9c-.61 0-1.1.49-1.1 1.1s.49 1.1 1.1 1.1c.61 0 1.1-.49 1.1-1.1s-.49-1.1-1.1-1.1zM12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm2.19 12.19L6 18l3.81-8.19L18 6l-3.81 8.19z"/></svg>',
    key: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12.65 10C11.83 7.67 9.61 6 7 6c-3.31 0-6 2.69-6 6s2.69 6 6 6c2.61 0 4.83-1.67 5.65-4H17v4h4v-4h2v-4H12.65zM7 14c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z"/></svg>',
    code: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M9.4 16.6 4.8 12l4.6-4.6L8 6l-6 6 6 6 1.4-1.4zm5.2 0 4.6-4.6-4.6-4.6L16 6l6 6-6 6-1.4-1.4z"/></svg>',
    swap: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="m22 8-4-4v3H3v2h15v3l4-4zM2 16l4 4v-3h15v-2H6v-3l-4 4z"/></svg>',
    help: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M11 18h2v-2h-2v2zm1-16C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm0-14c-2.21 0-4 1.79-4 4h2c0-1.1.9-2 2-2s2 .9 2 2c0 2-3 1.75-3 5h2c0-2.25 3-2.5 3-5 0-2.21-1.79-4-4-4z"/></svg>',
    link: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M3.9 12c0-1.71 1.39-3.1 3.1-3.1h4V7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h4v-1.9H7c-1.71 0-3.1-1.39-3.1-3.1zM8 13h8v-2H8v2zm9-6h-4v1.9h4c1.71 0 3.1 1.39 3.1 3.1s-1.39 3.1-3.1 3.1h-4V17h4c2.76 0 5-2.24 5-5s-2.24-5-5-5z"/></svg>',
    gear: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.488.488 0 0 0-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54a.484.484 0 0 0-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58a.49.49 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"/></svg>',
    bulb: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M9 21c0 .55.45 1 1 1h4c.55 0 1-.45 1-1v-1H9v1zm3-19C8.14 2 5 5.14 5 9c0 2.38 1.19 4.47 3 5.74V17c0 .55.45 1 1 1h6c.55 0 1-.45 1-1v-2.26c1.81-1.27 3-3.36 3-5.74 0-3.86-3.14-7-7-7z"/></svg>',
    puzzle: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M20.5 11H19V7c0-1.1-.9-2-2-2h-4V3.5C13 2.12 11.88 1 10.5 1S8 2.12 8 3.5V5H4c-1.1 0-1.99.9-1.99 2v3.8H3.5c1.49 0 2.7 1.21 2.7 2.7s-1.21 2.7-2.7 2.7H2V20c0 1.1.9 2 2 2h3.8v-1.5c0-1.49 1.21-2.7 2.7-2.7 1.49 0 2.7 1.21 2.7 2.7V22H17c1.1 0 2-.9 2-2v-4h1.5c1.38 0 2.5-1.12 2.5-2.5S21.88 11 20.5 11z"/></svg>',
    folder: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M10 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2h-8l-2-2z"/></svg>',
    globe: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zm6.93 6h-2.95a15.65 15.65 0 0 0-1.38-3.56A8.03 8.03 0 0 1 18.92 8zM12 4.04c.83 1.2 1.48 2.53 1.91 3.96h-3.82c.43-1.43 1.08-2.76 1.91-3.96zM4.26 14C4.1 13.36 4 12.69 4 12s.1-1.36.26-2h3.38c-.08.66-.14 1.32-.14 2s.06 1.34.14 2H4.26zm.82 2h2.95c.32 1.25.78 2.45 1.38 3.56A7.99 7.99 0 0 1 5.08 16zm2.95-8H5.08a7.99 7.99 0 0 1 4.33-3.56A15.65 15.65 0 0 0 8.03 8zM12 19.96c-.83-1.2-1.48-2.53-1.91-3.96h3.82c-.43 1.43-1.08 2.76-1.91 3.96zM14.34 14H9.66c-.09-.66-.16-1.32-.16-2s.07-1.35.16-2h4.68c.09.65.16 1.32.16 2s-.07 1.34-.16 2zm.25 5.56c.6-1.11 1.06-2.31 1.38-3.56h2.95a8.03 8.03 0 0 1-4.33 3.56zM16.36 14c.08-.66.14-1.32.14-2s-.06-1.34-.14-2h3.38c.16.64.26 1.31.26 2s-.1 1.36-.26 2h-3.38z"/></svg>',
    refresh: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z"/></svg>',
    download: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/></svg>'
  };

  let currentLang = localStorage.getItem('bbt-lang') || 'en';
  let ghStats = { followers: '—', repos: '2+', loaded: false };

  const vpContent = document.getElementById('VPContent');
  const navbarEl = document.getElementById('bbt-navbar');
  const localNavEl = document.getElementById('bbt-local-nav');
  const mobileDrawer = document.getElementById('bbt-mobile-drawer');
  const hamburger = document.getElementById('bbt-hamburger');

  const flatSidebarRoutes = sidebar.flatMap((g) => g.items);

  function getRouteFromHash() {
    const raw = window.location.hash.replace(/^#/, '');
    if (!raw || raw === '') return '/';
    return raw.startsWith('/') ? raw : '/' + raw;
  }

  function t(key) {
    return (i18n[currentLang] && i18n[currentLang][key]) || i18n.en[key] || key;
  }

  function applyStaticI18n() {
    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const k = el.getAttribute('data-i18n');
      el.textContent = t(k);
    });
    document.querySelectorAll('.bbt-lang-option').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.lang === currentLang);
    });
  }

  function updateNavbarScrollState(route) {
    const isHome = route === '/';
    navbarEl.classList.toggle('is-home-top', isHome && window.scrollY < 24);
    localNavEl.classList.toggle('visible', !isHome);
  }

  function renderFooter() {
    return `
      <footer class="bbt-footer">
        <div class="bbt-footer-inner">
          <div>
            <strong>${developer.brand}</strong> • Designed &amp; maintained by <strong>${developer.fullName} (${developer.alias})</strong> · ${developer.country}
          </div>
          <div class="bbt-footer-links">
            <a href="${developer.githubUrl}" target="_blank" rel="noopener noreferrer">GitHub</a>
            <a href="${developer.telegramChannel}" target="_blank" rel="noopener noreferrer">Telegram Channel</a>
            <a href="${developer.telegramSupport}" target="_blank" rel="noopener noreferrer">Telegram Support</a>
            <a href="${developer.youtubeChannel}" target="_blank" rel="noopener noreferrer">YouTube @bbtweaks</a>
            <a href="${developer.buyMeACoffee}" target="_blank" rel="noopener noreferrer">Buy Me a Coffee</a>
            <a href="mailto:${developer.email}">${developer.email}</a>
          </div>
        </div>
      </footer>
    `;
  }

  function renderHome() {
    const tagline = currentLang === 'hi' ? brand.taglineHi : brand.taglineEn;
    const bio = currentLang === 'hi' ? developer.bioHi : developer.bioEn;

    const featureCardsHtml = features
      .map(
        (f) => `
        <a class="bbt-feature-card" href="#${f.route}">
          <div class="bbt-feature-icon">${f.icon}</div>
          <h2 class="bbt-feature-title">${currentLang === 'hi' && f.titleHi ? f.titleHi : f.title}</h2>
          <p class="bbt-feature-desc">${f.desc}</p>
          <span class="bbt-feature-link">
            ${f.linkText}
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="15" height="15">
              <path d="M5 12h14M13 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </span>
        </a>
      `
      )
      .join('');

    vpContent.innerHTML = `
      <div class="bbt-home">
        <section class="bbt-hero">
          <div class="bbt-container">
            <div class="bbt-hero-grid">
              <div class="bbt-hero-main">
                <a class="bbt-badge-pill" href="#/download">
                  <span class="bbt-badge-dot"></span>
                  <span><b>${brand.version}</b> ${t('badge_text')}</span>
                  <span class="bbt-badge-more">${t('badge_more')}</span>
                </a>

                <h1 class="bbt-hero-title">${brand.shortName}</h1>
                <p class="bbt-hero-tagline">${tagline}</p>

                <div class="bbt-hero-actions">
                  <a class="bbt-btn brand" href="#/guide/what-is-bbt-manager">${t('cta_start')}</a>
                  <a class="bbt-btn alt" href="#/guide/security">${t('cta_security')}</a>
                  <a class="bbt-btn alt" href="#/activate">${t('cta_activate')}</a>
                  <a class="bbt-btn alt" href="${developer.githubUrl}" target="_blank" rel="noopener noreferrer">${t('cta_github')}</a>
                  <a class="bbt-btn alt" href="#/download">${t('cta_download')}</a>
                </div>

                <div class="bbt-stats-row">
                  <a class="bbt-stat-item" href="${developer.githubUrl}" target="_blank" rel="noopener noreferrer">
                    <svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 17.27 18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>
                    <b>${developer.githubHandle}</b> GitHub
                  </a>
                  <a class="bbt-stat-item" href="${developer.telegramChannel}" target="_blank" rel="noopener noreferrer">
                    <svg viewBox="0 0 24 24" fill="currentColor"><path d="M9.78 18.65l.28-4.23 7.68-6.92c.34-.31-.07-.46-.52-.19L7.74 13.3 3.64 12c-.88-.25-.89-.86.2-1.3l15.97-6.16c.73-.33 1.43.18 1.15 1.3l-2.72 12.81c-.19.91-.74 1.13-1.5.71L12.6 16.3l-1.99 1.93c-.23.23-.42.42-.83.42z"/></svg>
                    <b>@BuildBetters</b> Telegram
                  </a>
                  <a class="bbt-stat-item" href="${developer.youtubeChannel}" target="_blank" rel="noopener noreferrer">
                    <svg viewBox="0 0 24 24" fill="currentColor"><path d="M23.5 6.19a3.02 3.02 0 0 0-2.12-2.14C19.5 3.5 12 3.5 12 3.5s-7.5 0-9.38.55A3.02 3.02 0 0 0 .5 6.19 31.6 31.6 0 0 0 0 12a31.6 31.6 0 0 0 .5 5.81 3.02 3.02 0 0 0 2.12 2.14c1.88.55 9.38.55 9.38.55s7.5 0 9.38-.55a3.02 3.02 0 0 0 2.12-2.14A31.6 31.6 0 0 0 24 12a31.6 31.6 0 0 0-.5-5.81zM9.6 15.6V8.4l6.2 3.6-6.2 3.6z"/></svg>
                    <b>@bbtweaks</b> YouTube
                  </a>
                  <span class="bbt-stat-item">
                    <svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 1 3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4z"/></svg>
                    <b>BuildBetter (BBT)</b> · ${developer.country}
                  </span>
                </div>
              </div>

              <div class="bbt-hero-visual">
                <div class="bbt-hero-glow"></div>
                <img class="bbt-hero-logo bbt-hero-app-icon" src="./assets/app-icon.png" alt="BBT Manager App Icon" />
              </div>
            </div>
          </div>
        </section>

        <section class="bbt-features">
          <div class="bbt-container">
            <div class="bbt-feature-grid">
              ${featureCardsHtml}
            </div>
          </div>
        </section>

        <section class="bbt-credit-section">
          <div class="bbt-container">
            <div class="bbt-credit-grid">
              <!-- Developer Details Card -->
              <div class="bbt-credit-card">
                <a class="bbt-avatar-wrap" href="${developer.githubUrl}" target="_blank" rel="noopener noreferrer">
                  <img
                    class="bbt-avatar"
                    src="${brand.avatarUrl}"
                    alt="${developer.fullName}"
                    onerror="this.src='./assets/app-icon.png'"
                  />
                  <span class="bbt-avatar-badge">${developer.alias}</span>
                </a>
                <div>
                  <p class="bbt-credit-label">${t('made_with')}</p>
                  <div class="bbt-credit-name-row">
                    <h2 class="bbt-credit-name">${developer.fullName}</h2>
                    <span class="bbt-role-chip">${developer.role}</span>
                  </div>
                  <a class="bbt-credit-handle" href="${developer.githubUrl}" target="_blank" rel="noopener noreferrer">
                    ${developer.githubHandle} · ${developer.brand}
                  </a>
                  <p class="bbt-credit-about">${bio}</p>
                  <div class="bbt-credit-meta">
                    <span><b id="bbt-gh-followers">${ghStats.followers}</b> followers</span>
                    <span><b id="bbt-gh-repos">${ghStats.repos}</b> repositories</span>
                    <span><b>Country:</b> ${developer.country}</span>
                    <span><b>Email:</b> ${developer.email}</span>
                  </div>
                  <div class="bbt-credit-actions">
                    <a class="bbt-btn brand bbt-btn-sm" href="${developer.githubUrl}" target="_blank" rel="noopener noreferrer">${t('follow_gh')}</a>
                    <a class="bbt-btn alt bbt-btn-sm" href="${developer.buyMeACoffee}" target="_blank" rel="noopener noreferrer">Buy Me a Coffee</a>
                    <a class="bbt-btn alt bbt-btn-sm" href="mailto:${developer.email}">${t('email_dev')}</a>
                  </div>
                </div>
              </div>

              <!-- Official Links & Community Card -->
              <div class="bbt-credit-card bbt-community-card">
                <div class="bbt-community-header">
                  <div class="bbt-community-icon">
                    <svg viewBox="0 0 24 24" fill="currentColor" width="22" height="22">
                      <path d="M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2zm3.2 14.5-3.2-2-3.2 2 .85-3.64-2.83-2.45 3.72-.32L12 6.65l1.46 3.44 3.72.32-2.83 2.45z"/>
                    </svg>
                  </div>
                  <div>
                    <h2 class="bbt-credit-name" style="font-size:19px;">${t('connect_title')}</h2>
                    <p style="margin:2px 0 0;font-size:12.5px;color:var(--bbt-text-3);">Official Channels &amp; Direct Support</p>
                  </div>
                </div>
                <p class="bbt-credit-about" style="margin:0;">${t('connect_about')}</p>

                <div class="bbt-channels-list">
                  <a class="bbt-channel-item" href="${developer.githubUrl}" target="_blank" rel="noopener noreferrer">
                    <div class="bbt-channel-left">
                      <svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 .5C5.65.5.5 5.65.5 12a11.5 11.5 0 0 0 7.86 10.92c.58.11.79-.25.79-.55v-2.16c-3.2.7-3.87-1.36-3.87-1.36-.52-1.33-1.28-1.68-1.28-1.68-1.05-.72.08-.7.08-.7 1.16.08 1.77 1.19 1.77 1.19 1.03 1.77 2.7 1.26 3.36.96.1-.75.4-1.26.73-1.55-2.55-.29-5.24-1.28-5.24-5.68 0-1.25.45-2.28 1.18-3.08-.12-.29-.51-1.46.11-3.04 0 0 .97-.31 3.16 1.18a10.95 10.95 0 0 1 5.76 0c2.19-1.49 3.16-1.18 3.16-1.18.62 1.58.23 2.75.11 3.04.74.8 1.18 1.83 1.18 3.08 0 4.41-2.69 5.39-5.25 5.67.41.36.78 1.06.78 2.14v3.17c0 .31.21.67.8.55A11.5 11.5 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5z"/></svg>
                      <div>
                        <div class="bbt-channel-title">GitHub · Protik678</div>
                        <div class="bbt-channel-sub">github.com/Protik678</div>
                      </div>
                    </div>
                    <span class="bbt-channel-arrow">→</span>
                  </a>

                  <a class="bbt-channel-item" href="${developer.telegramChannel}" target="_blank" rel="noopener noreferrer">
                    <div class="bbt-channel-left">
                      <svg viewBox="0 0 24 24" fill="currentColor"><path d="M9.78 18.65l.28-4.23 7.68-6.92c.34-.31-.07-.46-.52-.19L7.74 13.3 3.64 12c-.88-.25-.89-.86.2-1.3l15.97-6.16c.73-.33 1.43.18 1.15 1.3l-2.72 12.81c-.19.91-.74 1.13-1.5.71L12.6 16.3l-1.99 1.93c-.23.23-.42.42-.83.42z"/></svg>
                      <div>
                        <div class="bbt-channel-title">Telegram Channel</div>
                        <div class="bbt-channel-sub">t.me/BuildBetters</div>
                      </div>
                    </div>
                    <span class="bbt-channel-arrow">→</span>
                  </a>

                  <a class="bbt-channel-item" href="${developer.telegramSupport}" target="_blank" rel="noopener noreferrer">
                    <div class="bbt-channel-left">
                      <svg viewBox="0 0 24 24" fill="currentColor"><path d="M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z"/></svg>
                      <div>
                        <div class="bbt-channel-title">Telegram Support</div>
                        <div class="bbt-channel-sub">t.me/BuildBetterDEV</div>
                      </div>
                    </div>
                    <span class="bbt-channel-arrow">→</span>
                  </a>

                  <a class="bbt-channel-item" href="${developer.youtubeChannel}" target="_blank" rel="noopener noreferrer">
                    <div class="bbt-channel-left">
                      <svg viewBox="0 0 24 24" fill="currentColor"><path d="M23.5 6.19a3.02 3.02 0 0 0-2.12-2.14C19.5 3.5 12 3.5 12 3.5s-7.5 0-9.38.55A3.02 3.02 0 0 0 .5 6.19 31.6 31.6 0 0 0 0 12a31.6 31.6 0 0 0 .5 5.81 3.02 3.02 0 0 0 2.12 2.14c1.88.55 9.38.55 9.38.55s7.5 0 9.38-.55a3.02 3.02 0 0 0 2.12-2.14A31.6 31.6 0 0 0 24 12a31.6 31.6 0 0 0-.5-5.81zM9.6 15.6V8.4l6.2 3.6-6.2 3.6z"/></svg>
                      <div>
                        <div class="bbt-channel-title">YouTube · @bbtweaks</div>
                        <div class="bbt-channel-sub">youtube.com/@bbtweaks</div>
                      </div>
                    </div>
                    <span class="bbt-channel-arrow">→</span>
                  </a>

                  <a class="bbt-channel-item" href="${developer.buyMeACoffee}" target="_blank" rel="noopener noreferrer">
                    <div class="bbt-channel-left">
                      <svg viewBox="0 0 24 24" fill="currentColor"><path d="M2 21h18v-2H2v2zM20 8h-2V5h2c1.1 0 2 .9 2 2v3c0 1.1-.9 2-2 2h-2v2c0 2.21-1.79 4-4 4H8c-2.21 0-4-1.79-4-4V5h14v3zm-2 2v2h2V8h-2v2z"/></svg>
                      <div>
                        <div class="bbt-channel-title">Buy Me a Coffee · Support</div>
                        <div class="bbt-channel-sub">buymeacoffee.com/bbtmikey</div>
                      </div>
                    </div>
                    <span class="bbt-channel-arrow">→</span>
                  </a>
                </div>
              </div>
            </div>
          </div>
        </section>

        ${renderFooter()}
      </div>
    `;

    syncGitHubStatsIntoDom();
  }

  function enhanceCodeBlocks(container) {
    container.querySelectorAll('pre').forEach((pre) => {
      if (pre.parentElement && pre.parentElement.classList.contains('bbt-code-wrap')) return;
      const lang = pre.getAttribute('data-lang') || 'shell';
      const wrap = document.createElement('div');
      wrap.className = 'bbt-code-wrap';

      const bar = document.createElement('div');
      bar.className = 'bbt-code-bar';
      bar.innerHTML = `<span>${lang}</span><button type="button" class="bbt-copy-btn">Copy</button>`;

      pre.parentNode.insertBefore(wrap, pre);
      wrap.appendChild(bar);
      wrap.appendChild(pre);

      const copyBtn = bar.querySelector('.bbt-copy-btn');
      copyBtn.addEventListener('click', async () => {
        try {
          await navigator.clipboard.writeText(pre.textContent.trim());
          copyBtn.textContent = 'Copied!';
          setTimeout(() => (copyBtn.textContent = 'Copy'), 1500);
        } catch {
          copyBtn.textContent = 'Press Ctrl+C';
        }
      });
    });
  }

  function initWebAdbWidget() {
    const connectBtn = document.getElementById('bbt-adb-connect');
    const runBtn = document.getElementById('bbt-adb-run');
    const clearBtn = document.getElementById('bbt-adb-clear');
    const dot = document.getElementById('bbt-adb-dot');
    const statusText = document.getElementById('bbt-adb-status-text');
    const logEl = document.getElementById('bbt-adb-log');

    if (!connectBtn) return;

    function appendLog(line) {
      logEl.classList.add('visible');
      clearBtn.style.display = 'inline-flex';
      const ts = new Date().toLocaleTimeString([], { hour12: false });
      logEl.textContent += `[${ts}] ${line}\n`;
      logEl.scrollTop = logEl.scrollHeight;
    }

    clearBtn.addEventListener('click', () => {
      logEl.textContent = '';
      logEl.classList.remove('visible');
      clearBtn.style.display = 'none';
    });

    if (!window.BBTWebAdb || typeof window.BBTWebAdb.createWebAdbController !== 'function') {
      dot.className = 'bbt-status-dot error';
      statusText.textContent = 'WebADB engine failed to load';
      appendLog('Could not load ./assets/webadb-bundle.js.');
      return;
    }

    const controller = window.BBTWebAdb.createWebAdbController({
      onLog: (msg) => appendLog(msg),
      onDeviceBusy: () => {
        appendLog('Tip: run `adb kill-server` on your computer and close Android Studio/scrcpy, then retry.');
      },
      onStateChange: (nextState, devName) => {
        const busy = nextState === 'connecting' || nextState === 'activating';
        connectBtn.disabled = busy;
        runBtn.disabled = !controller.isConnected() || busy;
        if (nextState === 'idle') {
          dot.className = 'bbt-status-dot';
          statusText.textContent = 'Not connected';
          connectBtn.textContent = 'Connect USB Device';
        } else if (nextState === 'connecting') {
          dot.className = 'bbt-status-dot';
          statusText.textContent = 'Connecting...';
        } else if (nextState === 'connected') {
          dot.className = 'bbt-status-dot connected';
          statusText.textContent = `Connected: ${devName}`;
          connectBtn.textContent = 'Disconnect';
        } else if (nextState === 'activating') {
          dot.className = 'bbt-status-dot connected';
          statusText.textContent = `Activating BBT Manager on ${devName}...`;
        } else if (nextState === 'done') {
          dot.className = 'bbt-status-dot connected';
          statusText.textContent = `BBT Manager active on ${devName}`;
        } else if (nextState === 'failed') {
          dot.className = 'bbt-status-dot error';
          statusText.textContent = 'Activation failed — check log';
        }
      }
    });

    if (!controller.isSupported()) {
      dot.className = 'bbt-status-dot error';
      statusText.textContent = 'WebUSB unavailable in this browser/context';
      appendLog('WebUSB requires Chromium (Chrome/Edge/Brave) over HTTPS or http://localhost.');
      appendLog('PC fallback: copy View Command from BBT Manager (adb shell <apkDir>/lib/<abi>/libaxeron.so).');
      connectBtn.disabled = true;
      return;
    }

    connectBtn.addEventListener('click', () => {
      if (controller.isConnected()) controller.disconnect();
      else controller.connect();
    });

    runBtn.addEventListener('click', () => {
      controller.activate();
    });
  }

  function renderDocPage(route) {
    const page = pages[route] || pages['/guide/what-is-bbt-manager'];
    const activeRoute = pages[route] ? route : '/guide/what-is-bbt-manager';

    const sidebarHtml = sidebar
      .map(
        (group) => `
        <div class="bbt-sidebar-group">
          <h2 class="bbt-sidebar-heading">${group.title}</h2>
          <div class="bbt-sidebar-items">
            ${group.items
              .map(
                (item) => `
                <a class="bbt-sidebar-link ${item.route === activeRoute ? 'active' : ''}" href="#${item.route}">
                  ${ICONS[item.icon] || ICONS.info}
                  <span>${item.title}</span>
                </a>
              `
              )
              .join('')}
          </div>
        </div>
      `
      )
      .join('');

    const idx = flatSidebarRoutes.findIndex((x) => x.route === activeRoute);
    const prevItem = idx > 0 ? flatSidebarRoutes[idx - 1] : null;
    const nextItem = idx >= 0 && idx < flatSidebarRoutes.length - 1 ? flatSidebarRoutes[idx + 1] : null;

    const tocHtml = (page.toc || [])
      .map((heading) => {
        const id = heading
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, '-')
          .replace(/^-|-$/g, '');
        return `<a class="bbt-toc-link" href="javascript:void(0)" data-scroll-id="${id}">${heading}</a>`;
      })
      .join('');

    vpContent.innerHTML = `
      <div class="bbt-docs-shell">
        <aside class="bbt-sidebar" id="bbt-sidebar">
          ${sidebarHtml}
        </aside>

        <article class="bbt-doc-main">
          <div class="bbt-doc-header">
            <div class="bbt-doc-icon-badge">${ICONS[page.icon] || ICONS.info}</div>
            <h1 class="bbt-doc-h1">${page.title}</h1>
          </div>

          <div class="bbt-doc-body" id="bbt-doc-body">
            ${page.html}
          </div>

          <nav class="bbt-pager" aria-label="Pager">
            ${
              prevItem
                ? `<a class="bbt-pager-link prev" href="#${prevItem.route}">
                     <span class="bbt-pager-dir">Previous page</span>
                     <span class="bbt-pager-title">${prevItem.title}</span>
                   </a>`
                : '<div></div>'
            }
            ${
              nextItem
                ? `<a class="bbt-pager-link next" href="#${nextItem.route}">
                     <span class="bbt-pager-dir">Next page</span>
                     <span class="bbt-pager-title">${nextItem.title}</span>
                   </a>`
                : '<div></div>'
            }
          </nav>
        </article>

        <aside class="bbt-toc">
          <div class="bbt-toc-title">On this page</div>
          <div class="bbt-toc-links">${tocHtml}</div>
        </aside>
      </div>
      ${renderFooter()}
    `;

    enhanceCodeBlocks(vpContent);
    if (page.special === 'activate') {
      initWebAdbWidget();
    }

    vpContent.querySelectorAll('[data-scroll-id]').forEach((link) => {
      link.addEventListener('click', () => {
        const target = document.getElementById(link.getAttribute('data-scroll-id'));
        if (target) target.scrollIntoView({ behavior: 'smooth', block: 'start' });
      });
    });
  }

  function updateNavActiveLinks(route) {
    document.querySelectorAll('.bbt-nav-link').forEach((a) => {
      const grp = a.dataset.group;
      const isActive =
        (grp === 'guide' && route.startsWith('/guide')) ||
        (grp === 'plugin' && route.startsWith('/plugin')) ||
        (grp === 'activate' && route === '/activate') ||
        (grp === 'download' && route === '/download');
      a.classList.toggle('active', isActive);
    });
  }

  function render() {
    const route = getRouteFromHash();
    updateNavActiveLinks(route);
    updateNavbarScrollState(route);

    if (route === '/') {
      renderHome();
      document.title = `${brand.shortName} — ${developer.brand}`;
    } else {
      renderDocPage(route);
      const p = pages[route];
      document.title = `${p ? p.title : 'Guide'} | ${brand.shortName}`;
    }

    // Close drawers on navigation
    mobileDrawer.classList.remove('open');
    hamburger.setAttribute('aria-expanded', 'false');
    const sb = document.getElementById('bbt-sidebar');
    if (sb) sb.classList.remove('open');

    window.scrollTo({ top: 0, behavior: 'instant' });
  }

  /* Theme Switcher */
  function toggleTheme() {
    const isDark = document.documentElement.classList.contains('dark');
    const nextDark = !isDark;
    document.documentElement.classList.toggle('dark', nextDark);
    document.documentElement.classList.toggle('light', !nextDark);
    localStorage.setItem('bbt-theme', nextDark ? 'dark' : 'light');
    document.querySelectorAll('.bbt-theme-switch').forEach((el) => {
      el.setAttribute('aria-checked', String(nextDark));
    });
  }

  document.getElementById('bbt-theme-toggle').addEventListener('click', toggleTheme);
  document.getElementById('bbt-theme-toggle-mobile').addEventListener('click', toggleTheme);

  /* Language Switcher */
  const langDropdown = document.getElementById('bbt-lang-dropdown');
  const langBtn = document.getElementById('bbt-lang-btn');
  langBtn.addEventListener('click', (e) => {
    e.stopPropagation();
    const open = langDropdown.classList.toggle('open');
    langBtn.setAttribute('aria-expanded', String(open));
  });

  document.addEventListener('click', () => {
    langDropdown.classList.remove('open');
    langBtn.setAttribute('aria-expanded', 'false');
  });

  document.querySelectorAll('.bbt-lang-option').forEach((btn) => {
    btn.addEventListener('click', () => {
      currentLang = btn.dataset.lang;
      localStorage.setItem('bbt-lang', currentLang);
      applyStaticI18n();
      render();
    });
  });

  /* Mobile Hamburger & Doc Sidebar Toggle */
  hamburger.addEventListener('click', () => {
    const isOpen = mobileDrawer.classList.toggle('open');
    hamburger.setAttribute('aria-expanded', String(isOpen));
  });

  document.getElementById('bbt-sidebar-toggle').addEventListener('click', () => {
    const sb = document.getElementById('bbt-sidebar');
    if (sb) sb.classList.toggle('open');
  });

  document.getElementById('bbt-back-top').addEventListener('click', () => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  });

  /* Search Modal (Ctrl+K) */
  const searchBackdrop = document.getElementById('bbt-search-backdrop');
  const searchInput = document.getElementById('bbt-search-input');
  const searchResults = document.getElementById('bbt-search-results');

  const searchIndex = [
    ...features.map((f) => ({
      category: 'Feature',
      title: f.title,
      snippet: f.desc.replace(/<[^>]+>/g, ''),
      route: f.route
    })),
    ...Object.entries(pages).map(([route, p]) => ({
      category: route.startsWith('/plugin') ? 'Plugin' : route === '/download' ? 'Download' : route === '/activate' ? 'Activate' : 'Guide',
      title: p.title,
      snippet: (p.toc || []).join(' • '),
      route
    }))
  ];

  function renderSearchHits(q) {
    const query = q.trim().toLowerCase();
    const hits = query
      ? searchIndex.filter(
          (item) =>
            item.title.toLowerCase().includes(query) ||
            item.snippet.toLowerCase().includes(query) ||
            item.category.toLowerCase().includes(query)
        )
      : searchIndex.slice(0, 7);

    if (!hits.length) {
      searchResults.innerHTML = `<div style="padding:20px;text-align:center;color:var(--bbt-text-3);font-size:13.5px;">No matching docs found for "${q}"</div>`;
      return;
    }

    searchResults.innerHTML = hits
      .slice(0, 10)
      .map(
        (h) => `
        <a class="bbt-search-hit" href="#${h.route}">
          <span class="bbt-search-hit-cat">${h.category}</span>
          <span class="bbt-search-hit-title">${h.title}</span>
          <span class="bbt-search-hit-snip">${h.snippet}</span>
        </a>
      `
      )
      .join('');

    searchResults.querySelectorAll('.bbt-search-hit').forEach((el) => {
      el.addEventListener('click', closeSearch);
    });
  }

  function openSearch() {
    searchBackdrop.classList.add('open');
    searchBackdrop.setAttribute('aria-hidden', 'false');
    searchInput.value = '';
    renderSearchHits('');
    setTimeout(() => searchInput.focus(), 40);
  }

  function closeSearch() {
    searchBackdrop.classList.remove('open');
    searchBackdrop.setAttribute('aria-hidden', 'true');
  }

  document.getElementById('bbt-search-trigger').addEventListener('click', openSearch);
  document.getElementById('bbt-search-close').addEventListener('click', closeSearch);
  searchBackdrop.addEventListener('click', (e) => {
    if (e.target === searchBackdrop) closeSearch();
  });
  searchInput.addEventListener('input', (e) => renderSearchHits(e.target.value));

  window.addEventListener('keydown', (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
      e.preventDefault();
      openSearch();
    } else if (e.key === 'Escape') {
      closeSearch();
    }
  });

  /* Live GitHub API Profile Sync */
  function syncGitHubStatsIntoDom() {
    const fEl = document.getElementById('bbt-gh-followers');
    const rEl = document.getElementById('bbt-gh-repos');
    if (fEl) fEl.textContent = ghStats.followers;
    if (rEl) rEl.textContent = ghStats.repos;
  }

  async function fetchGitHubProfile() {
    try {
      const res = await fetch(developer.githubApi);
      if (!res.ok) return;
      const data = await res.json();
      if (typeof data.followers === 'number') ghStats.followers = String(data.followers);
      if (typeof data.public_repos === 'number') ghStats.repos = String(data.public_repos);
      ghStats.loaded = true;
      syncGitHubStatsIntoDom();
    } catch {
      // Offline or rate-limited fallback stays clean
    }
  }

  window.addEventListener('hashchange', render);
  window.addEventListener('scroll', () => updateNavbarScrollState(getRouteFromHash()));

  applyStaticI18n();
  render();
  fetchGitHubProfile();
})();
