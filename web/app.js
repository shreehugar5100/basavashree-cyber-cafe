/* ==========================================================================
   Basavashree Cyber Cafe — Interactive SPA Controller (GitHub Pages Ready)
   ========================================================================== */

(function () {
  const DATA = window.BASAVASHREE_DATA;
  const RENDERER = window.BASAVASHREE_RENDERER;
  const esc = RENDERER.esc;

  const STORAGE_KEY = "basavashree_web_state_v2";

  function todayIndex() {
    const now = new Date();
    const start = new Date(now.getFullYear(), 0, 0);
    const dayOfYear = Math.floor((now - start) / 86400000);
    const seed = now.getFullYear() * 366 + dayOfYear;
    return ((seed % DATA.thoughts.length) + DATA.thoughts.length) % DATA.thoughts.length;
  }

  function formattedToday() {
    const d = new Date();
    const dd = String(d.getDate()).padStart(2, "0");
    const mm = String(d.getMonth() + 1).padStart(2, "0");
    return `${dd}/${mm}/${d.getFullYear()}`;
  }

  function defaultResume() {
    return {
      fullName: "",
      fatherName: "",
      dateOfBirth: "",
      gender: "Male",
      maritalStatus: "Single",
      languagesKnown: "Kannada, English, Hindi",
      mobileNumber: "",
      emailId: "",
      fullAddress: "Talikoti, Vijayapura, Karnataka - 586214",
      careerObjective: DATA.objectivePresets[0].text,
      educations: [
        { id: "edu_1", qualification: "SSLC (10th)", boardOrUniversity: "KSEAB / KSEEB", year: "", percentage: "" },
        { id: "edu_2", qualification: "PUC (12th)", boardOrUniversity: "Dept. of Pre-University Education, Karnataka", year: "", percentage: "" },
        { id: "edu_3", qualification: "Degree (B.A. / B.Com / B.Sc)", boardOrUniversity: "Rani Channamma University", year: "", percentage: "" }
      ],
      computerSkills: ["MS Office (Word, Excel, PowerPoint)", "Internet & Online Applications"],
      customSkillsText: "",
      workExperience: "Fresher (Eager to learn and contribute effectively)",
      achievements: "",
      declaration: "I hereby declare that all the information furnished above is true and correct to the best of my knowledge and belief.",
      signaturePlace: "Talikoti",
      signatureDate: formattedToday(),
      photoDataUrl: "",
      selectedTemplate: "classic_govt"
    };
  }

  function sampleResume() {
    return {
      ...defaultResume(),
      fullName: "Praveen Kumar Hugar",
      fatherName: "Basavaraj Hugar",
      dateOfBirth: "14/06/2002",
      gender: "Male",
      maritalStatus: "Single",
      languagesKnown: "Kannada, English, Hindi",
      mobileNumber: "+91 88848 96371",
      emailId: "praveen.talikoti@gmail.com",
      fullAddress: "Near S.K. Degree College, Devara Hipparagi Road, Talikoti, Vijayapura, Karnataka - 586214",
      careerObjective: DATA.objectivePresets[2].text,
      educations: [
        { id: "s1", qualification: "B.Com (Accounting & Finance)", boardOrUniversity: "Rani Channamma University, Belagavi", year: "2024", percentage: "81.4%" },
        { id: "s2", qualification: "2nd PUC (Commerce)", boardOrUniversity: "Dept. of PU Education, Karnataka", year: "2021", percentage: "84.0%" },
        { id: "s3", qualification: "SSLC (10th Standard)", boardOrUniversity: "KSEEB, Karnataka", year: "2019", percentage: "87.2%" }
      ],
      computerSkills: ["MS Office (Word, Excel, PowerPoint)", "Tally Prime with GST", "Kannada Nudi / Baraha Typing", "Internet & Online Applications"],
      customSkillsText: "GST Filing, Citizen e-Services",
      workExperience: "6 Months Office & Computer Operator Intern at Talikoti",
      achievements: "Certified in Tally Prime with GST (Basavashree Cyber Cafe); College NSS Volunteer",
      signaturePlace: "Talikoti",
      signatureDate: formattedToday()
    };
  }

  function loadPersisted() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : {};
    } catch {
      return {};
    }
  }

  const saved = loadPersisted();

  const state = {
    lang: saved.lang === "kn" ? "kn" : "en",
    theme: saved.theme === "dark" ? "dark" : "light",
    route: "home", // home | services | resume | selfprint | ai | alerts | contact
    selectedCategory: null,
    searchQuery: "",
    quoteOffset: 0,
    checkedDocIds: new Set(Array.isArray(saved.checkedDocIds) ? saved.checkedDocIds : []),
    activeChecklistServiceId: null,

    // Resume Builder
    resumeTab: "edit", // edit | preview
    resume: saved.resume ? { ...defaultResume(), ...saved.resume } : defaultResume(),
    resumeAiBusy: false,
    resumeAiMessage: null,
    resumeAiError: null,

    // QR Self-Print
    selfPrintTab: "portal", // portal | upload | queue
    printDraft: {
      customerName: "",
      mobileNumber: "",
      files: [],
      printType: "bw", // bw | color
      paperSize: "A4", // A4 | Legal | Glossy
      sides: "single", // single | duplex
      copies: 1,
      notes: ""
    },
    printQueue: Array.isArray(saved.printQueue) ? saved.printQueue : [],
    latestTokenJob: null,

    // AI Assistant (Bring-Your-Own Gemini API key stored locally in browser; zero hardcoded keys)
    geminiApiKey: typeof saved.geminiApiKey === "string" ? saved.geminiApiKey : "",
    showApiKeyPanel: false,
    aiMessages: [],
    aiBusy: false,
    aiError: null,
    aiAttachedDataUrl: null,
    aiAttachedMime: null
  };

  function persist() {
    try {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({
          lang: state.lang,
          theme: state.theme,
          checkedDocIds: Array.from(state.checkedDocIds),
          resume: { ...state.resume, photoDataUrl: "" },
          printQueue: state.printQueue.slice(0, 25),
          geminiApiKey: state.geminiApiKey
        })
      );
    } catch {
      // Ignore quota errors
    }
  }

  function t(localized) {
    if (!localized) return "";
    return state.lang === "kn" ? localized.kn : localized.en;
  }

  function ui(en, kn) {
    return state.lang === "kn" ? kn : en;
  }

  function showToast(msg) {
    const el = document.getElementById("app-toast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => el.classList.remove("show"), 2600);
  }

  function openWhatsApp(message) {
    const url = `https://wa.me/${DATA.businessInfo.primaryPhoneRaw}?text=${encodeURIComponent(message)}`;
    window.open(url, "_blank", "noopener,noreferrer");
  }

  function generalWhatsAppGreeting() {
    return ui(
      "Hello Basavashree Cyber Cafe, Talikoti! I would like to inquire about your online services / exam applications / books.",
      "ನಮಸ್ಕಾರ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, ತಾಳಿಕೋಟಿ! ನಿಮ್ಮ ಆನ್‌ಲೈನ್ ಸೇವೆಗಳು / ಪರೀಕ್ಷಾ ಅರ್ಜಿಗಳು / ಪುಸ್ತಕಗಳ ಬಗ್ಗೆ ಮಾಹಿತಿ ಬೇಕಾಗಿದೆ."
    );
  }

  function calcPrintEstimate(draft) {
    const totalPages = draft.files.length === 0 ? 1 : draft.files.reduce((sum, f) => sum + Math.max(1, f.pages || 1), 0);
    const rate = draft.paperSize === "Glossy" ? (draft.printType === "color" ? 30 : 15) : draft.printType === "color" ? 10 : 2;
    const copies = Math.max(1, Number(draft.copies) || 1);
    return { totalPages, rate, total: totalPages * rate * copies };
  }

  function applyThemeAndHeader() {
    document.documentElement.setAttribute("data-theme", state.theme);
    const brandTitle = document.getElementById("header-brand-title");
    const brandSub = document.getElementById("header-brand-sub");
    const themeLabel = document.getElementById("theme-toggle-label");
    const themeIcon = document.getElementById("theme-toggle-icon");
    const langLabel = document.getElementById("lang-toggle-label");

    if (brandTitle) brandTitle.textContent = t(DATA.businessInfo.shopName);
    if (brandSub) brandSub.textContent = ui("Talikoti • 8 AM – 10 PM", "ತಾಳಿಕೋಟಿ • 8 AM – 10 PM");
    if (themeLabel) themeLabel.textContent = state.theme === "dark" ? ui("Dark", "ಡಾರ್ಕ್") : ui("Light", "ಲೈಟ್");
    if (themeIcon) themeIcon.textContent = state.theme === "dark" ? "🌙" : "☀️";
    if (langLabel) langLabel.textContent = state.lang === "kn" ? "EN" : "ಕನ್ನಡ";

    // Update Navigation labels & active highlight
    const navSpecs = [
      { route: "home", en: "Home", kn: "ಮುಖಪುಟ" },
      { route: "services", en: "Services", kn: "ಸೇವೆಗಳು" },
      { route: "resume", en: "Resume", kn: "ರೆಸ್ಯೂಮ್" },
      { route: "alerts", en: "Alerts", kn: "ಅಧಿಸೂಚನೆ" },
      { route: "contact", en: "Visit", kn: "ಸಂಪರ್ಕ" }
    ];
    navSpecs.forEach((spec) => {
      document.querySelectorAll(`[data-nav="${spec.route}"]`).forEach((btn) => {
        btn.classList.toggle("active", state.route === spec.route);
        const span = btn.querySelector(".nav-label");
        if (span) span.textContent = ui(spec.en, spec.kn);
      });
    });

    const urgentCount = DATA.alerts.filter((a) => a.urgency === "CLOSING_SOON").length;
    document.querySelectorAll(".js-urgent-badge").forEach((b) => {
      b.textContent = String(urgentCount);
      b.style.display = urgentCount > 0 ? "grid" : "none";
    });

    const fab = document.getElementById("ai-fab");
    if (fab) {
      const showFab = ["home", "services", "alerts", "contact"].includes(state.route);
      fab.classList.toggle("hidden", !showFab);
    }
  }

  function navigate(route, opts = {}) {
    state.route = route;
    if (opts.category !== undefined) state.selectedCategory = opts.category;
    if (opts.clearSearch) state.searchQuery = "";
    applyThemeAndHeader();
    renderMain();
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  /* ==========================================================================
     Views Rendering
     ========================================================================== */
  function renderMain() {
    const root = document.getElementById("main-view");
    if (!root) return;

    let html = "";
    switch (state.route) {
      case "services":
        html = renderServicesView();
        break;
      case "resume":
        html = renderResumeView();
        break;
      case "selfprint":
        html = renderSelfPrintView();
        break;
      case "ai":
        html = renderAiView();
        break;
      case "alerts":
        html = renderAlertsView();
        break;
      case "contact":
        html = renderContactView();
        break;
      default:
        html = renderHomeView();
    }

    root.innerHTML = `<div class="view-enter stack">${html}</div>`;
    bindViewEvents();
  }

  function renderServiceCardHtml(service) {
    const totalDocs = service.documents.length;
    const checkedCount = service.documents.filter((d) => state.checkedDocIds.has(d.id)).length;
    const cat = DATA.categories.find((c) => c.id === service.category);
    return `
      <article class="service-card lift-card" data-open-service="${esc(service.id)}">
        <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px;">
          <div style="display:flex;align-items:center;gap:10px;min-width:0;">
            <span style="font-size:1.35rem;line-height:1;">${cat ? cat.icon : "📌"}</span>
            <div style="min-width:0;">
              <h3 style="font-size:1rem;font-weight:800;color:var(--text-primary);">${esc(t(service.name))}</h3>
              <p style="font-size:0.84rem;color:var(--text-secondary);margin-top:2px;">${esc(t(service.shortDescription))}</p>
            </div>
          </div>
          ${service.badge ? `<span class="badge badge-blue" style="flex-shrink:0;">${esc(t(service.badge))}</span>` : ""}
        </div>
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;padding-top:8px;border-top:1px solid var(--border);font-size:0.8rem;">
          <span style="color:${checkedCount === totalDocs ? "var(--emerald)" : "var(--text-secondary)"};font-weight:700;">
            ✅ ${checkedCount}/${totalDocs} ${ui("documents ready", "ದಾಖಲೆಗಳು ಸಿದ್ಧ")}
          </span>
          <span style="color:var(--primary);font-weight:800;">
            ${ui("Checklist & Apply →", "ದಾಖಲೆ ಪಟ್ಟಿ →")}
          </span>
        </div>
      </article>
    `;
  }

  function renderHomeView() {
    const info = DATA.businessInfo;
    const activeIdx = (todayIndex() + state.quoteOffset) % DATA.thoughts.length;
    const thought = DATA.thoughts[activeIdx];
    const popular = DATA.services.filter((s) => s.isPopular);
    const topAlerts = DATA.alerts.slice(0, 2);

    return `
      <!-- 0. Daily Motivational Thought -->
      <section class="glow-card stagger" style="--i:0;">
        <div class="glow-card-inner quote-card-inner">
          <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
            <div style="display:flex;align-items:center;gap:12px;">
              <div class="quote-icon-box" aria-hidden="true"><span style="font-size:1.45rem;font-weight:800;">“</span></div>
              <div>
                <span class="badge" style="background:rgba(37,99,235,0.3);color:#93C5FD;border:1px solid rgba(96,165,250,0.5);">
                  ✨ ${ui("Today's Inspiration", "ಇಂದಿನ ಸ್ಫೂರ್ತಿ")}
                </span>
                <div style="font-size:0.78rem;color:var(--hero-muted);margin-top:3px;">
                  ${ui("Daily Motivational Thought", "ದಿನದ ಸ್ಫೂರ್ತಿದಾಯಕ ಚಿಂತನೆ")}
                </div>
              </div>
            </div>
            <span class="badge" style="background:rgba(37,99,235,0.28);color:#93C5FD;">${activeIdx + 1}/${DATA.thoughts.length}</span>
          </div>

          <p class="quote-text">“${esc(t(thought.quote))}”</p>
          <div class="quote-meta">
            <span class="quote-author">— ${esc(t(thought.author))}</span>
            <span class="badge" style="background:rgba(15,23,42,0.55);color:var(--hero-muted);border:1px solid var(--hero-border);">${esc(t(thought.category))}</span>
          </div>

          <div class="btn-row">
            <button class="btn btn-outline-light btn-sm" id="btn-next-quote">
              ${ui("Next Thought →", "ಮುಂದಿನ ನುಡಿಮುತ್ತು →")}
            </button>
            <button class="btn btn-emerald btn-sm" id="btn-share-quote">
              📤 ${ui("Share WhatsApp", "ವಾಟ್ಸಾಪ್ ಹಂಚಿಕೆ")}
            </button>
          </div>
        </div>
      </section>

      <!-- 1. Hero Banner -->
      <section class="hero-card stagger" style="--i:1;">
        <img class="hero-bg-img" src="app/src/main/res/drawable/img_hero_banner_1796625929464.jpg" alt="Basavashree Cyber Cafe" onerror="this.style.display='none'" />
        <div class="hero-overlay"></div>
        <div class="hero-shimmer"></div>
        <div class="hero-content">
          <div style="display:inline-flex;align-items:center;gap:8px;align-self:flex-start;padding:6px 12px;border-radius:999px;background:rgba(96,165,250,0.18);border:1px solid rgba(96,165,250,0.45);font-size:0.78rem;font-weight:700;color:#E0F2FE;">
            <span class="live-dot"></span>
            ${ui("Talikoti, Vijayapura • 8 AM – 10 PM Open", "ತಾಳಿಕೋಟಿ, ವಿಜಯಪುರ • 8 AM – 10 PM ತೆರೆದಿದೆ")}
          </div>

          <h1 class="hero-title">${esc(t(info.shopName))}</h1>
          <p class="hero-tagline">${esc(t(info.tagline))}</p>

          <div class="btn-row stack-mobile" style="margin-top:4px;">
            <button class="btn btn-primary" data-go-services="all">
              🧭 ${ui("Explore Services", "ಸೇವೆಗಳನ್ನು ನೋಡಿ")}
            </button>
            <button class="btn btn-emerald" id="btn-hero-whatsapp">
              💬 ${ui("Contact on WhatsApp", "ವಾಟ್ಸಾಪ್ ಸಂಪರ್ಕ")}
            </button>
          </div>
        </div>
      </section>

      <!-- 1A. AI Seva & Exam Assistant Spotlight -->
      <section class="glow-card lift-card stagger" style="--i:2;" data-go-route="ai">
        <div class="glow-card-inner" style="padding:16px;">
          <div class="spotlight-row">
            <div class="icon-tile gradient"><span style="font-size:1.5rem;">✨</span></div>
            <div style="flex:1;min-width:0;">
              <span class="badge badge-emerald badge-pulse">${ui("AI HELPDESK • PHOTO & CHAT", "AI ಸಹಾಯಕ • ಕನ್ನಡ & English")}</span>
              <h2 style="font-size:1.05rem;font-weight:800;margin-top:4px;">${ui("AI Seva & Exam Assistant", "AI ಸೇವಾ & ಪರೀಕ್ಷಾ ಮಾರ್ಗದರ್ಶಕ")}</h2>
              <p style="font-size:0.83rem;color:var(--text-secondary);">${ui("Ask about docs, SSP, KPSC or scan any circular photo instantly", "ದಾಖಲೆಗಳು, SSP, KPSC ಪ್ರಶ್ನೆ ಕೇಳಿ ಅಥವಾ ಸುತ್ತೋಲೆ ಫೋಟೋ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ")}</p>
            </div>
            <span style="color:var(--primary);font-weight:800;font-size:1.2rem;">→</span>
          </div>
        </div>
      </section>

      <!-- 1B. QR Self-Print Spotlight -->
      <section class="card lift-card stagger" style="--i:3;border-color:color-mix(in srgb,var(--primary) 38%,var(--border));" data-go-route="selfprint">
        <div class="spotlight-row">
          <div class="icon-tile"><span style="font-size:1.5rem;">📲</span></div>
          <div style="flex:1;min-width:0;">
            <span class="badge badge-emerald badge-pulse">${ui("LIVE • B&W ₹2 / COLOR ₹10", "LIVE • B&W ₹2 / ಕಲರ್ ₹10")}</span>
            <h2 style="font-size:1.05rem;font-weight:800;margin-top:4px;">${ui("QR Self-Print & Direct Upload", "QR ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ & ಫೈಲ್ ಅಪ್‌ಲೋಡ್")}</h2>
            <p style="font-size:0.83rem;color:var(--text-secondary);">${ui("Scan shop QR, upload PDF/JPG/DOCX & get instant Print Token", "QR ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ಅಥವಾ PDF/ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ ಟೋಕನ್ ಪಡೆಯಿರಿ")}</p>
          </div>
          <span style="color:var(--primary);font-weight:800;font-size:1.2rem;">→</span>
        </div>
      </section>

      <!-- 1C. Instant Resume Builder Spotlight -->
      <section class="glow-card lift-card stagger" style="--i:4;" data-go-route="resume">
        <div class="glow-card-inner" style="background:linear-gradient(135deg,var(--hero-start),var(--hero-end));color:#fff;padding:16px;">
          <div class="spotlight-row">
            <div class="icon-tile"><span style="font-size:1.5rem;">📄</span></div>
            <div style="flex:1;min-width:0;">
              <span class="badge badge-pulse" style="background:rgba(37,99,235,0.34);color:#93C5FD;">${ui("NEW • 10 A4 TEMPLATES", "ಹೊಸದು • 10 A4 ವಿನ್ಯಾಸಗಳು")}</span>
              <h2 style="font-size:1.05rem;font-weight:800;color:#fff;margin-top:4px;">${ui("Instant Resume Builder & PDF", "ತಕ್ಷಣದ ರೆಸ್ಯೂಮ್ ಮೇಕರ್ & PDF")}</h2>
              <p style="font-size:0.83rem;color:var(--hero-muted);">${ui("Fill details, preview 10 pro layouts & download A4 PDF", "ವಿವರ ಭರ್ತಿ ಮಾಡಿ, ಲೈವ್ A4 ನೋಡಿ ಮತ್ತು PDF ಡೌನ್‌ಲೋಡ್ ಮಾಡಿ")}</p>
            </div>
            <span style="color:var(--hero-accent);font-weight:800;font-size:1.2rem;">→</span>
          </div>
        </div>
      </section>

      <!-- 2. Explore 6 Service Hubs -->
      <section class="stack-sm stagger" style="--i:5;">
        <div class="section-header">
          <h2 class="section-title">${ui("Explore 6 Service Hubs", "ಸೇವಾ ವಿಭಾಗಗಳು")}</h2>
          <button class="text-link-btn" data-go-services="all">${ui("View All", "ಎಲ್ಲಾ ನೋಡಿ")}</button>
        </div>
        <div class="grid-2">
          ${DATA.categories
            .map((cat) => {
              const count = DATA.services.filter((s) => s.category === cat.id).length;
              return `
                <button class="category-tile lift-card" data-go-services="${esc(cat.id)}">
                  <div style="display:flex;justify-content:space-between;align-items:center;">
                    <span style="font-size:1.5rem;">${cat.icon}</span>
                    <span class="badge badge-blue">${count}</span>
                  </div>
                  <div style="font-weight:800;font-size:0.94rem;color:var(--text-primary);">${esc(t(cat.title))}</div>
                  <div style="font-size:0.78rem;color:var(--text-secondary);">${esc(t(cat.subtitle))}</div>
                </button>
              `;
            })
            .join("")}
        </div>
      </section>

      <!-- 3. Latest Deadlines & Alerts Preview -->
      <section class="stack-sm stagger" style="--i:6;">
        <div class="section-header">
          <h2 class="section-title">${ui("Latest Deadlines & Alerts", "ತಾಜಾ ಉದ್ಯೋಗ ಮತ್ತು ವಿದ್ಯಾರ್ಥಿವೇತನ")}</h2>
          <button class="text-link-btn" data-go-route="alerts">${ui("All Alerts", "ಎಲ್ಲಾ ಅಧಿಸೂಚನೆ")}</button>
        </div>
        ${topAlerts.map((a) => renderAlertCardHtml(a)).join("")}
      </section>

      <!-- 4. Popular Services -->
      <section class="stack-sm stagger" style="--i:7;">
        <div class="section-header">
          <h2 class="section-title">${ui("Popular Services & Checklists", "ಹೆಚ್ಚು ಬಳಕೆಯಾಗುವ ಸೇವೆಗಳು")}</h2>
          <button class="text-link-btn" data-go-services="all">${ui("Browse All", "ಎಲ್ಲಾ ಸೇವೆಗಳು")}</button>
        </div>
        ${popular.map((s) => renderServiceCardHtml(s)).join("")}
      </section>

      <!-- 5. Executive Contact Footer Strip -->
      <section class="executive-card stagger" style="--i:8;">
        <div class="stack-sm">
          <div style="display:flex;align-items:center;gap:8px;font-weight:800;font-size:1.05rem;">
            <span style="color:var(--hero-accent);">✔</span> ${esc(t(info.shopName))}
          </div>
          <p style="font-size:0.86rem;color:var(--hero-muted);">📍 ${esc(t(info.address))}</p>
          <p style="font-size:0.84rem;color:#FFFFFF;font-weight:700;">⏰ ${esc(t(info.timings))}</p>
          <p style="font-size:0.78rem;color:var(--hero-muted);">
            ${ui(`Founder: ${info.founder.en} • Managed by: ${info.managedBy.en}`, `ಸ್ಥಾಪಕರು: ${info.founder.kn} • ನಿರ್ವಹಣೆ: ${info.managedBy.kn}`)}
          </p>
          <div class="btn-row" style="margin-top:6px;">
            <a class="btn btn-primary btn-sm" href="tel:+${esc(info.primaryPhoneRaw)}">📞 ${ui("Call Now", "ಕರೆ ಮಾಡಿ")}</a>
            <a class="btn btn-outline-light btn-sm" target="_blank" rel="noopener noreferrer" href="https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(info.mapsQuery)}">🗺️ ${ui("Directions", "ನಕ್ಷೆ ತೆರೆಯಿರಿ")}</a>
          </div>
          <div style="text-align:right;">
            <button class="text-link-btn" style="color:var(--hero-accent);" data-go-route="contact">
              ${ui("All Phones, Emails & Directions →", "ಪೂರ್ಣ ಸಂಪರ್ಕ ಮತ್ತು ಇಮೇಲ್ ನೋಡಿ →")}
            </button>
          </div>
        </div>
      </section>
    `;
  }

  function renderServicesView() {
    const q = state.searchQuery.trim().toLowerCase();
    const filtered = DATA.services.filter((s) => {
      const catOk = !state.selectedCategory || s.category === state.selectedCategory;
      const qOk =
        !q ||
        s.name.en.toLowerCase().includes(q) ||
        s.name.kn.toLowerCase().includes(q) ||
        s.shortDescription.en.toLowerCase().includes(q) ||
        s.shortDescription.kn.toLowerCase().includes(q);
      return catOk && qOk;
    });

    return `
      <div class="stack-sm">
        <h1 style="font-size:1.35rem;font-weight:800;">${ui("Services & Document Checklists", "ಸೇವೆಗಳು ಮತ್ತು ದಾಖಲೆ ಪಟ್ಟಿ")}</h1>
        <p style="font-size:0.86rem;color:var(--text-secondary);">
          ${ui("Tap any service to check required documents and send a WhatsApp inquiry.", "ಬೇಕಾದ ದಾಖಲೆಗಳನ್ನು ನೋಡಲು ಮತ್ತು ವಾಟ್ಸಾಪ್ ವಿಚಾರಣೆಗೆ ಯಾವುದೇ ಸೇವೆಯನ್ನು ಒತ್ತಿ.")}
        </p>

        <div class="search-box">
          <span>🔍</span>
          <input id="service-search-input" type="search" value="${esc(state.searchQuery)}" placeholder="${esc(ui("Search Seva Sindhu, PAN, KPSC, SSP, Books...", "ಸೇವಾ ಸಿಂಧು, ಪ್ಯಾನ್, KPSC, SSP, ಪುಸ್ತಕ ಹುಡುಕಿ..."))}" />
          ${state.searchQuery ? `<button id="btn-clear-search" style="border:none;background:transparent;color:var(--text-secondary);cursor:pointer;font-size:1rem;">✕</button>` : ""}
        </div>

        <div class="chip-scroll">
          <button class="chip ${!state.selectedCategory ? "active" : ""}" data-filter-cat="">
            ${ui("All Services", "ಎಲ್ಲಾ ಸೇವೆಗಳು")} (${DATA.services.length})
          </button>
          ${DATA.categories
            .map(
              (c) => `
              <button class="chip ${state.selectedCategory === c.id ? "active" : ""}" data-filter-cat="${esc(c.id)}">
                ${c.icon} ${esc(t(c.shortTitle))}
              </button>`
            )
            .join("")}
        </div>
      </div>

      ${
        state.selectedCategory === "printing" || !state.selectedCategory
          ? `
          <div class="card lift-card" style="border-color:color-mix(in srgb,var(--primary) 45%,var(--border));background:var(--primary-soft);" data-go-route="selfprint">
            <div class="spotlight-row">
              <div class="icon-tile"><span style="font-size:1.4rem;">📲</span></div>
              <div style="flex:1;">
                <div style="font-weight:800;color:var(--primary-soft-text);">${ui("Instant QR Self-Print Portal", "ತ್ವರಿತ QR ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ ಪೋರ್ಟಲ್")}</div>
                <div style="font-size:0.82rem;color:var(--text-secondary);">${ui("Upload PDF/Photos right now • B&W ₹2/pg, Color ₹10/pg", "ಈಗಲೇ PDF/ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ • B&W ₹2, ಕಲರ್ ₹10")}</div>
              </div>
              <span style="font-weight:800;color:var(--primary);">→</span>
            </div>
          </div>`
          : ""
      }

      <div class="stack-sm">
        ${
          filtered.length
            ? filtered.map((s) => renderServiceCardHtml(s)).join("")
            : `<div class="card" style="text-align:center;padding:30px;color:var(--text-secondary);">
                <div style="font-size:2rem;margin-bottom:6px;">🔎</div>
                <div style="font-weight:700;">${ui("No matching services found", "ಯಾವುದೇ ಸೇವೆಗಳು ಕಂಡುಬಂದಿಲ್ಲ")}</div>
              </div>`
        }
      </div>
    `;
  }

  function renderResumeView() {
    const r = state.resume;
    const activeTpl = DATA.resumeTemplates.find((tpl) => tpl.id === r.selectedTemplate) || DATA.resumeTemplates[0];

    return `
      <div class="stack-sm">
        <div style="display:flex;align-items:center;gap:12px;">
          <div class="icon-tile soft"><span style="font-size:1.45rem;">📄</span></div>
          <div>
            <h1 style="font-size:1.3rem;font-weight:800;">${ui("Instant Resume Builder & PDF", "ತಕ್ಷಣದ ರೆಸ್ಯೂಮ್ ಮೇಕರ್ (PDF)")}</h1>
            <p style="font-size:0.82rem;color:var(--text-secondary);">${ui("Basavashree Cyber Cafe • 10 A4 Templates & PDF", "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ • 10 ವಿನ್ಯಾಸಗಳು • A4 PDF")}</p>
          </div>
        </div>

        <div class="segmented">
          <button class="seg-btn ${state.resumeTab === "edit" ? "active" : ""}" data-resume-tab="edit">
            ✏️ ${ui("Edit Details", "ವಿವರ ಭರ್ತಿ")}
          </button>
          <button class="seg-btn ${state.resumeTab === "preview" ? "active" : ""}" data-resume-tab="preview">
            👁️ ${ui("10 Templates & A4", "10 ವಿನ್ಯಾಸ & A4")}
          </button>
        </div>
      </div>

      ${
        state.resumeTab === "edit"
          ? `
          <div class="btn-row">
            <button class="btn btn-tonal btn-sm" id="btn-resume-sample">✨ ${ui("Fill Sample", "ಮಾದರಿ ಭರ್ತಿ")}</button>
            <button class="btn btn-outline btn-sm" id="btn-resume-clear">↺ ${ui("Clear Form", "ತೆರವುಗೊಳಿಸಿ")}</button>
          </div>

          <!-- AI Polish Resume Card -->
          <div class="card" style="background:color-mix(in srgb,var(--primary-soft) 55%,var(--surface));border-color:color-mix(in srgb,var(--primary) 45%,var(--border));">
            <div class="stack-sm">
              <div style="display:flex;align-items:center;gap:10px;">
                <span style="font-size:1.4rem;">✨</span>
                <div>
                  <div style="font-weight:800;font-size:0.95rem;">${ui("AI Resume Polish (Gemini)", "AI ರೆಸ್ಯೂಮ್ ಬರಹಗಾರ")}</div>
                  <div style="font-size:0.8rem;color:var(--text-secondary);">${ui("Auto-polish Career Objective, Experience, Achievements & Skills into crisp ATS English", "ನಿಮ್ಮ ವಿದ್ಯಾರ್ಹತೆಗೆ ತಕ್ಕ ವೃತ್ತಿ ಗುರಿ, ಅನುಭವ ಮತ್ತು ಕೌಶಲ್ಯಗಳನ್ನು AI ನಿಂದ ವೃತ್ತಿಪರವಾಗಿ ಬರೆಯಿರಿ")}</div>
                </div>
              </div>
              <button class="btn btn-primary btn-sm" id="btn-resume-ai-polish" ${state.resumeAiBusy ? "disabled" : ""}>
                ${state.resumeAiBusy ? ui("⏳ Polishing with Gemini...", "⏳ AI ಸುಧಾರಿಸುತ್ತಿದೆ...") : ui("✨ Polish Resume with AI", "✨ AI ನಿಂದ ರೆಸ್ಯೂಮ್ ಸುಧಾರಿಸಿ")}
              </button>
              ${state.resumeAiMessage ? `<div class="badge badge-emerald" style="padding:8px 12px;border-radius:10px;">✔ ${esc(state.resumeAiMessage)}</div>` : ""}
              ${state.resumeAiError ? `<div class="badge badge-danger" style="padding:8px 12px;border-radius:10px;">⚠ ${esc(state.resumeAiError)}</div>` : ""}
            </div>
          </div>

          <!-- Photo Upload -->
          <div class="card stack-sm">
            <h3 style="font-size:0.98rem;font-weight:800;">📷 ${ui("Profile Photo (Optional)", "ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ (ಐಚ್ಛಿಕ)")}</h3>
            <div style="display:flex;align-items:center;gap:14px;flex-wrap:wrap;">
              <div style="width:68px;height:68px;border-radius:50%;overflow:hidden;border:2px solid var(--primary);background:var(--surface-subtle);display:grid;place-items:center;">
                ${r.photoDataUrl ? `<img src="${r.photoDataUrl}" alt="Profile" style="width:100%;height:100%;object-fit:cover;" />` : `<span style="font-size:1.6rem;">👤</span>`}
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <label class="btn btn-tonal btn-sm" style="cursor:pointer;">
                  📤 ${r.photoDataUrl ? ui("Change Photo", "ಬದಲಿಸಿ") : ui("Upload Photo", "ಫೋಟೋ ಆಯ್ಕೆ")}
                  <input type="file" id="resume-photo-input" accept="image/*" hidden />
                </label>
                ${r.photoDataUrl ? `<button class="btn btn-outline btn-sm" id="btn-remove-photo">${ui("Remove", "ತೆಗೆಯಿರಿ")}</button>` : ""}
              </div>
            </div>
          </div>

          <!-- Personal & Contact -->
          <div class="card stack-sm">
            <h3 style="font-size:0.98rem;font-weight:800;">👤 ${ui("Personal & Contact Details", "ವೈಯಕ್ತಿಕ ಮತ್ತು ಸಂಪರ್ಕ ವಿವರಗಳು")}</h3>
            <div class="grid-2 collapse-xs">
              <div class="field"><label>${ui("Full Name", "ಪೂರ್ಣ ಹೆಸರು")}</label><input class="input" data-rfield="fullName" value="${esc(r.fullName)}" placeholder="e.g., Ramesh A. Hugar" /></div>
              <div class="field"><label>${ui("Father's Name", "ತಂದೆಯ ಹೆಸರು")}</label><input class="input" data-rfield="fatherName" value="${esc(r.fatherName)}" placeholder="e.g., Basavaraj Hugar" /></div>
              <div class="field"><label>${ui("Date of Birth", "ಜನ್ಮ ದಿನಾಂಕ")}</label><input class="input" data-rfield="dateOfBirth" value="${esc(r.dateOfBirth)}" placeholder="DD/MM/YYYY" /></div>
              <div class="field"><label>${ui("Mobile Number", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ")}</label><input class="input" data-rfield="mobileNumber" value="${esc(r.mobileNumber)}" placeholder="+91 88848 96371" /></div>
              <div class="field"><label>${ui("Email ID", "ಇಮೇಲ್ ಐಡಿ")}</label><input class="input" data-rfield="emailId" value="${esc(r.emailId)}" placeholder="yourname@gmail.com" /></div>
              <div class="field"><label>${ui("Languages Known", "ತಿಳಿದಿರುವ ಭಾಷೆಗಳು")}</label><input class="input" data-rfield="languagesKnown" value="${esc(r.languagesKnown)}" placeholder="Kannada, English, Hindi" /></div>
              <div class="field">
                <label>${ui("Gender", "ಲಿಂಗ")}</label>
                <select class="select" data-rfield="gender">
                  ${["Male", "Female", "Other"].map((g) => `<option value="${g}" ${r.gender === g ? "selected" : ""}>${g}</option>`).join("")}
                </select>
              </div>
              <div class="field">
                <label>${ui("Marital Status", "ವೈವಾಹಿಕ ಸ್ಥಿತಿ")}</label>
                <select class="select" data-rfield="maritalStatus">
                  ${["Single", "Married"].map((m) => `<option value="${m}" ${r.maritalStatus === m ? "selected" : ""}>${m}</option>`).join("")}
                </select>
              </div>
            </div>
            <div class="field"><label>${ui("Full Address", "ಪೂರ್ಣ ವಿಳಾಸ")}</label><textarea class="textarea" data-rfield="fullAddress">${esc(r.fullAddress)}</textarea></div>
          </div>

          <!-- Career Objective -->
          <div class="card stack-sm">
            <h3 style="font-size:0.98rem;font-weight:800;">🎯 ${ui("Career Objective", "ವೃತ್ತಿ ಗುರಿ (Career Objective)")}</h3>
            <div class="chip-wrap">
              ${DATA.objectivePresets
                .map(
                  (p) => `
                  <button class="chip ${r.careerObjective === p.text ? "active" : ""}" data-obj-preset="${esc(p.id)}">
                    ${esc(t(p.label))}
                  </button>`
                )
                .join("")}
            </div>
            <textarea class="textarea" data-rfield="careerObjective">${esc(r.careerObjective)}</textarea>
          </div>

          <!-- Educations -->
          <div class="card stack-sm">
            <h3 style="font-size:0.98rem;font-weight:800;">🎓 ${ui("Educational Qualifications", "ಶೈಕ್ಷಣಿಕ ವಿದ್ಯಾರ್ಹತೆಗಳು")}</h3>
            ${r.educations
              .map(
                (edu, idx) => `
                <div style="padding:12px;border:1px solid var(--border);border-radius:14px;background:var(--bg);" class="stack-sm">
                  <div style="display:flex;justify-content:space-between;align-items:center;">
                    <strong style="font-size:0.84rem;color:var(--primary);">${ui(`Qualification #${idx + 1}`, `ವಿದ್ಯಾರ್ಹತೆ #${idx + 1}`)}</strong>
                    ${r.educations.length > 1 ? `<button class="text-link-btn" style="color:var(--danger);" data-remove-edu="${esc(edu.id)}">🗑 ${ui("Remove", "ತೆಗೆಯಿರಿ")}</button>` : ""}
                  </div>
                  <div class="grid-2 collapse-xs">
                    <input class="input" data-edu-id="${esc(edu.id)}" data-edu-field="qualification" value="${esc(edu.qualification)}" placeholder="SSLC / PUC / B.A. / B.Com" />
                    <input class="input" data-edu-id="${esc(edu.id)}" data-edu-field="boardOrUniversity" value="${esc(edu.boardOrUniversity)}" placeholder="Board / University" />
                    <input class="input" data-edu-id="${esc(edu.id)}" data-edu-field="year" value="${esc(edu.year)}" placeholder="Passing Year (e.g. 2024)" />
                    <input class="input" data-edu-id="${esc(edu.id)}" data-edu-field="percentage" value="${esc(edu.percentage)}" placeholder="Percentage / CGPA (e.g. 82%)" />
                  </div>
                </div>`
              )
              .join("")}
            <div style="font-size:0.8rem;font-weight:700;color:var(--text-secondary);">${ui("Quick add qualification:", "ತ್ವರಿತವಾಗಿ ಕೋರ್ಸ್ ಸೇರಿಸಿ:")}</div>
            <div class="chip-wrap">
              ${DATA.quickQualifications.map((q) => `<button class="chip" data-add-edu="${esc(q)}">+ ${esc(q)}</button>`).join("")}
            </div>
          </div>

          <!-- Skills -->
          <div class="card stack-sm">
            <h3 style="font-size:0.98rem;font-weight:800;">💻 ${ui("Computer & Technical Skills", "ಕಂಪ್ಯೂಟರ್ ಮತ್ತು ತಾಂತ್ರಿಕ ಕೌಶಲ್ಯಗಳು")}</h3>
            <div class="chip-wrap">
              ${DATA.quickComputerSkills
                .map((sk) => {
                  const sel = r.computerSkills.includes(sk);
                  return `<button class="chip ${sel ? "active" : ""}" data-toggle-skill="${esc(sk)}">${sel ? "✓ " : ""}${esc(sk)}</button>`;
                })
                .join("")}
            </div>
            <div class="field"><label>${ui("Additional Skills (comma separated)", "ಇತರೆ ಕೌಶಲ್ಯಗಳು")}</label><input class="input" data-rfield="customSkillsText" value="${esc(r.customSkillsText)}" placeholder="AutoCAD, GST Filing, Spoken English" /></div>
          </div>

          <!-- Experience & Declaration -->
          <div class="card stack-sm">
            <h3 style="font-size:0.98rem;font-weight:800;">💼 ${ui("Experience, Achievements & Declaration", "ಅನುಭವ, ಸಾಧನೆಗಳು ಮತ್ತು ಘೋಷಣೆ")}</h3>
            <div class="field"><label>${ui("Work Experience", "ಕೆಲಸದ ಅನುಭವ")}</label><textarea class="textarea" data-rfield="workExperience">${esc(r.workExperience)}</textarea></div>
            <div class="field"><label>${ui("Achievements & Certifications", "ಸಾಧನೆಗಳು / ಪ್ರಮಾಣಪತ್ರಗಳು")}</label><textarea class="textarea" data-rfield="achievements">${esc(r.achievements)}</textarea></div>
            <div class="field"><label>${ui("Declaration", "ಘೋಷಣೆ")}</label><textarea class="textarea" data-rfield="declaration">${esc(r.declaration)}</textarea></div>
            <div class="grid-2">
              <div class="field"><label>${ui("Place", "ಸ್ಥಳ")}</label><input class="input" data-rfield="signaturePlace" value="${esc(r.signaturePlace)}" /></div>
              <div class="field"><label>${ui("Date", "ದಿನಾಂಕ")}</label><input class="input" data-rfield="signatureDate" value="${esc(r.signatureDate)}" /></div>
            </div>
          </div>

          <button class="btn btn-primary" data-resume-tab="preview">
            👁️ ${ui("Preview 10 A4 Templates & Download PDF →", "10 A4 ವಿನ್ಯಾಸ ನೋಡಿ & PDF ಡೌನ್‌ಲೋಡ್ ಮಾಡಿ →")}
          </button>
        `
          : `
          <!-- 10 Templates Carousel -->
          <div class="stack-sm">
            <div style="font-weight:800;font-size:0.95rem;">🎨 ${ui("Choose from 10 Professional A4 Templates:", "10 ವಿಧದ ರೆಸ್ಯೂಮ್ ವಿನ್ಯಾಸಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ:")}</div>
            <div class="chip-scroll" style="padding:4px 0 8px;">
              ${DATA.resumeTemplates
                .map(
                  (tpl) => `
                  <button class="template-card ${tpl.id === r.selectedTemplate ? "active" : ""}" data-select-tpl="${esc(tpl.id)}">
                    <div style="display:flex;align-items:center;justify-content:space-between;">
                      <span class="badge" style="background:${tpl.accent};color:#fff;">#${tpl.number}</span>
                      ${tpl.id === r.selectedTemplate ? `<span style="color:var(--primary);font-weight:800;">✓</span>` : ""}
                    </div>
                    <div style="font-weight:800;font-size:0.86rem;color:var(--text-primary);">${esc(t(tpl.title))}</div>
                    <div style="font-size:0.75rem;color:var(--text-secondary);">${esc(t(tpl.desc))}</div>
                  </button>`
                )
                .join("")}
            </div>
          </div>

          <!-- Export Actions -->
          <div class="card stack-sm">
            <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
              <div>
                <div style="font-weight:800;font-size:0.95rem;">#${activeTpl.number} ${esc(t(activeTpl.title))}</div>
                <div style="font-size:0.8rem;color:var(--text-secondary);">${ui("Print-ready A4 layout • Save as PDF from Print dialog", "ಪ್ರಿಂಟ್-ರೆಡಿ A4 ವಿನ್ಯಾಸ • ಪ್ರಿಂಟ್ ಆಯ್ಕೆಯಲ್ಲಿ Save as PDF ಒತ್ತಿ")}</div>
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <button class="btn btn-primary btn-sm" id="btn-print-resume">⬇️ ${ui("Download / Print A4 PDF", "A4 PDF ಡೌನ್‌ಲೋಡ್ / ಪ್ರಿಂಟ್")}</button>
                <button class="btn btn-emerald btn-sm" id="btn-whatsapp-resume">💬 ${ui("Send to Shop", "ಅಂಗಡಿಗೆ ಕಳುಹಿಸಿ")}</button>
              </div>
            </div>
          </div>

          <div class="a4-preview-wrapper">
            ${RENDERER.renderResumeHtml(r)}
          </div>
        `
      }
    `;
  }

  function renderSelfPrintView() {
    const cfg = DATA.selfPrintConfig;
    const d = state.printDraft;
    const est = calcPrintEstimate(d);
    const qrUrl = `https://api.qrserver.com/v1/create-qr-code/?size=240x240&margin=8&data=${encodeURIComponent(cfg.portalUrl)}`;

    return `
      <div class="stack-sm">
        <div style="display:flex;align-items:center;gap:10px;">
          <button class="pill-btn" data-go-route="home">← ${ui("Home", "ಮುಖಪುಟ")}</button>
          <div>
            <h1 style="font-size:1.25rem;font-weight:800;">${ui("QR Self-Print & Upload", "QR ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ & ಅಪ್‌ಲೋಡ್")}</h1>
            <p style="font-size:0.8rem;color:var(--text-secondary);">${ui("Scan QR or upload files for instant pickup token", "QR ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ಅಥವಾ ಫೈಲ್ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ ಟೋಕನ್ ಪಡೆಯಿರಿ")}</p>
          </div>
        </div>

        <div class="segmented three">
          <button class="seg-btn ${state.selfPrintTab === "portal" ? "active" : ""}" data-sp-tab="portal">📲 ${ui("Shop QR", "ಶಾಪ್ QR")}</button>
          <button class="seg-btn ${state.selfPrintTab === "upload" ? "active" : ""}" data-sp-tab="upload">📤 ${ui("Upload", "ಅಪ್‌ಲೋಡ್")}</button>
          <button class="seg-btn ${state.selfPrintTab === "queue" ? "active" : ""}" data-sp-tab="queue">🧾 ${ui(`Queue (${state.printQueue.length})`, `ಸರದಿ (${state.printQueue.length})`)}</button>
        </div>
      </div>

      ${
        state.selfPrintTab === "portal"
          ? `
          <div class="glow-card">
            <div class="glow-card-inner executive-card" style="text-align:center;border:none;">
              <div class="stack" style="align-items:center;">
                <span class="badge badge-emerald-solid badge-pulse">${ui("LIVE • SCAN TO INSTANT SELF-PRINT", "LIVE • ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ತಕ್ಷಣ ಪ್ರಿಂಟ್ ಪಡೆಯಿರಿ")}</span>
                <h2 style="font-size:1.35rem;font-weight:800;color:#fff;">${ui("Basavashree Cyber Cafe — QR Portal", "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ — QR ಪೋಸ್ಟರ್")}</h2>
                <div class="qr-frame">
                  <img src="${qrUrl}" alt="Basavashree Cyber Cafe QR Code" />
                  <div class="qr-scan-beam"></div>
                </div>
                <div style="background:rgba(255,255,255,0.08);border:1px solid var(--hero-border);padding:8px 14px;border-radius:12px;font-size:0.84rem;color:#93C5FD;font-weight:700;word-break:break-all;">
                  ${esc(cfg.portalUrl)}
                </div>
                <div class="btn-row stack-mobile" style="width:100%;">
                  <button class="btn btn-outline-light btn-sm" id="btn-copy-print-link">📋 ${ui("Copy Print Link", "ಲಿಂಕ್ ಕಾಪಿ ಮಾಡಿ")}</button>
                  <button class="btn btn-primary btn-sm" id="btn-open-poster-modal">🖨️ ${ui("Print Shop QR Poster", "QR ಪೋಸ್ಟರ್ ಪ್ರಿಂಟ್")}</button>
                </div>
                <button class="btn btn-emerald" style="width:100%;" data-sp-tab="upload">
                  📤 ${ui("Upload Files Directly Here →", "ಇಲ್ಲೇ ನೇರವಾಗಿ ಫೈಲ್ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ →")}
                </button>
              </div>
            </div>
          </div>
        `
          : state.selfPrintTab === "upload"
            ? `
            ${
              state.latestTokenJob
                ? `
                <div class="card" style="background:var(--emerald-soft);border-color:var(--emerald);">
                  <div class="stack-sm">
                    <div style="display:flex;justify-content:space-between;align-items:center;">
                      <span class="badge badge-emerald-solid">✔ ${ui("PRINT TOKEN GENERATED", "ಪ್ರಿಂಟ್ ಟೋಕನ್ ಸಿದ್ಧವಾಗಿದೆ")}</span>
                      <strong style="font-size:1.25rem;color:var(--emerald-soft-text);">${esc(state.latestTokenJob.tokenId)}</strong>
                    </div>
                    <p style="font-size:0.86rem;color:var(--text-primary);">
                      ${esc(state.latestTokenJob.customerName)} • ${state.latestTokenJob.totalPages} ${ui("pages", "ಪುಟ")} × ${state.latestTokenJob.copies} ${ui("copies", "ಪ್ರತಿ")} • <strong>₹${state.latestTokenJob.estimatedTotal}</strong>
                    </p>
                    <button class="btn btn-emerald btn-sm" id="btn-send-token-wa">💬 ${ui("Send Token & Details to Shop WhatsApp", "ಟೋಕನ್ ವಿವರವನ್ನು ವಾಟ್ಸಾಪ್‌ಗೆ ಕಳುಹಿಸಿ")}</button>
                  </div>
                </div>`
                : ""
            }

            <div class="card stack-sm">
              <h3 style="font-size:1rem;font-weight:800;">👤 ${ui("Customer Details", "ಗ್ರಾಹಕರ ವಿವರ")}</h3>
              <div class="grid-2 collapse-xs">
                <div class="field"><label>${ui("Your Name", "ನಿಮ್ಮ ಹೆಸರು")}</label><input class="input" id="sp-name" value="${esc(d.customerName)}" placeholder="e.g., Kiran Patil" /></div>
                <div class="field"><label>${ui("Mobile Number", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ")}</label><input class="input" id="sp-mobile" value="${esc(d.mobileNumber)}" placeholder="+91 98XXXXXXXX" /></div>
              </div>
            </div>

            <div class="card stack-sm">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;">
                <h3 style="font-size:1rem;font-weight:800;">📎 ${ui("Select Files (PDF, JPG, PNG, DOCX)", "ಫೈಲ್‌ಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ (PDF, JPG, PNG, DOCX)")}</h3>
                <label class="btn btn-tonal btn-sm" style="cursor:pointer;">
                  + ${ui("Add Files", "ಫೈಲ್ ಸೇರಿಸಿ")}
                  <input type="file" id="sp-file-input" multiple accept=".pdf,.doc,.docx,image/*" hidden />
                </label>
              </div>
              ${
                d.files.length
                  ? d.files
                      .map(
                        (f) => `
                      <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;padding:10px 12px;border:1px solid var(--border);border-radius:12px;background:var(--bg);">
                        <div style="min-width:0;flex:1;">
                          <div style="font-weight:700;font-size:0.86rem;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">📄 ${esc(f.name)}</div>
                          <div style="font-size:0.75rem;color:var(--text-secondary);">${f.sizeKb} KB</div>
                        </div>
                        <div style="display:flex;align-items:center;gap:6px;">
                          <button class="pill-btn" style="min-height:32px;padding:0 10px;" data-page-delta="-1" data-file-id="${esc(f.id)}">−</button>
                          <span style="font-size:0.82rem;font-weight:800;min-width:44px;text-align:center;">${f.pages} pg</span>
                          <button class="pill-btn" style="min-height:32px;padding:0 10px;" data-page-delta="1" data-file-id="${esc(f.id)}">+</button>
                          <button class="text-link-btn" style="color:var(--danger);" data-remove-file="${esc(f.id)}">✕</button>
                        </div>
                      </div>`
                      )
                      .join("")
                  : `<div style="padding:18px;text-align:center;border:1.5px dashed var(--border-strong);border-radius:14px;color:var(--text-secondary);font-size:0.86rem;">
                      ${ui("No files selected yet. Tap '+ Add Files' above to upload documents.", "ಇನ್ನೂ ಯಾವುದೇ ಫೈಲ್ ಆಯ್ಕೆ ಮಾಡಿಲ್ಲ. ಮೇಲಿನ '+ ಫೈಲ್ ಸೇರಿಸಿ' ಒತ್ತಿ.")}
                    </div>`
              }
            </div>

            <div class="card stack-sm">
              <h3 style="font-size:1rem;font-weight:800;">⚙️ ${ui("Print Preferences", "ಪ್ರಿಂಟ್ ಆಯ್ಕೆಗಳು")}</h3>
              <div>
                <div style="font-size:0.8rem;font-weight:700;color:var(--text-secondary);margin-bottom:6px;">${ui("Print Type", "ಪ್ರಿಂಟ್ ವಿಧ")}</div>
                <div class="chip-wrap">
                  <button class="chip ${d.printType === "bw" ? "active" : ""}" data-sp-opt="printType" data-val="bw">${ui("Black & White (₹2/pg)", "ಕಪ್ಪು-ಬಿಳುಪು (₹2/ಪುಟ)")}</button>
                  <button class="chip ${d.printType === "color" ? "active" : ""}" data-sp-opt="printType" data-val="color">${ui("Color Print (₹10/pg)", "ಕಲರ್ ಪ್ರಿಂಟ್ (₹10/ಪುಟ)")}</button>
                </div>
              </div>
              <div>
                <div style="font-size:0.8rem;font-weight:700;color:var(--text-secondary);margin-bottom:6px;">${ui("Paper Size", "ಪೇಪರ್ ಅಳತೆ")}</div>
                <div class="chip-wrap">
                  ${[
                    ["A4", ui("A4 Standard", "A4 ಸ್ಟ್ಯಾಂಡರ್ಡ್")],
                    ["Legal", ui("Legal Size", "ಲೀಗಲ್ ಸೈಜ್")],
                    ["Glossy", ui("12×18 Glossy", "12×18 ಗ್ಲಾಸಿ")]
                  ]
                    .map(([v, lbl]) => `<button class="chip ${d.paperSize === v ? "active" : ""}" data-sp-opt="paperSize" data-val="${v}">${lbl}</button>`)
                    .join("")}
                </div>
              </div>
              <div>
                <div style="font-size:0.8rem;font-weight:700;color:var(--text-secondary);margin-bottom:6px;">${ui("Sides", "ಪುಟದ ಬದಿ")}</div>
                <div class="chip-wrap">
                  <button class="chip ${d.sides === "single" ? "active" : ""}" data-sp-opt="sides" data-val="single">${ui("Single-Sided", "ಒಂದು ಬದಿ")}</button>
                  <button class="chip ${d.sides === "duplex" ? "active" : ""}" data-sp-opt="sides" data-val="duplex">${ui("Front & Back", "ಎರಡು ಬದಿ")}</button>
                </div>
              </div>
              <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;padding-top:6px;">
                <div>
                  <div style="font-size:0.8rem;font-weight:700;color:var(--text-secondary);">${ui("Number of Copies", "ಪ್ರತಿಗಳ ಸಂಖ್ಯೆ")}</div>
                  <div class="chip-wrap" style="margin-top:6px;">
                    ${[1, 2, 5, 10].map((c) => `<button class="chip ${d.copies === c ? "active" : ""}" data-sp-copies="${c}">${c}</button>`).join("")}
                  </div>
                </div>
                <div style="text-align:right;">
                  <div style="font-size:0.78rem;color:var(--text-secondary);font-weight:700;">${ui("Estimated Total", "ಅಂದಾಜು ಮೊತ್ತ")} (${est.totalPages} pg × ₹${est.rate} × ${d.copies})</div>
                  <div class="price-hero">₹${est.total}</div>
                </div>
              </div>
              <button class="btn btn-primary" id="btn-submit-print-job">
                🎟️ ${ui("Generate Instant Print Token (#BS-XXXX)", "ತಕ್ಷಣದ ಪ್ರಿಂಟ್ ಟೋಕನ್ ಪಡೆಯಿರಿ (#BS-XXXX)")}
              </button>
            </div>
          `
            : `
            <div class="stack-sm">
              ${
                state.printQueue.length
                  ? state.printQueue
                      .map(
                        (job) => `
                      <div class="card stack-sm">
                        <div style="display:flex;justify-content:space-between;align-items:center;">
                          <span class="badge badge-blue" style="font-size:0.9rem;">${esc(job.tokenId)}</span>
                          <span class="badge ${job.status === "PRINTED" ? "badge-emerald" : "badge-amber"}">${job.status === "PRINTED" ? ui("Printed", "ಪ್ರಿಂಟ್ ಆಗಿದೆ") : ui("Pending", "ಬಾಕಿ ಇದೆ")}</span>
                        </div>
                        <div style="font-weight:800;">${esc(job.customerName)} • <span style="color:var(--text-secondary);font-weight:600;">${esc(job.mobileNumber)}</span></div>
                        <div style="font-size:0.82rem;color:var(--text-secondary);">
                          ${job.printType === "color" ? "Color" : "B&W"} • ${esc(job.paperSize)} • ${job.sides === "duplex" ? "Front & Back" : "Single"} • ${job.totalPages} pg × ${job.copies} copies • <strong>₹${job.estimatedTotal}</strong>
                        </div>
                        <div style="font-size:0.76rem;color:var(--text-muted);">${esc(job.submittedAt)} • ${job.fileNames.map((n) => esc(n)).join(", ") || "Counter Print"}</div>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                          ${job.status !== "PRINTED" ? `<button class="btn btn-emerald btn-sm" data-mark-printed="${esc(job.tokenId)}">✔ ${ui("Mark Printed", "ಪ್ರಿಂಟ್ ಆಯಿತು")}</button>` : ""}
                          <button class="btn btn-outline btn-sm" data-del-job="${esc(job.tokenId)}">🗑 ${ui("Remove", "ತೆಗೆಯಿರಿ")}</button>
                        </div>
                      </div>`
                      )
                      .join("")
                  : `<div class="card" style="text-align:center;padding:30px;color:var(--text-secondary);">
                      <div style="font-size:2rem;margin-bottom:6px;">🧾</div>
                      <div style="font-weight:700;">${ui("No print tokens in queue yet", "ಸರದಿಯಲ್ಲಿ ಯಾವುದೇ ಪ್ರಿಂಟ್ ಟೋಕನ್ ಇಲ್ಲ")}</div>
                    </div>`
              }
            </div>
          `
      }
    `;
  }

  function renderAiView() {
    const hasKey = Boolean(state.geminiApiKey.trim());
    return `
      <div class="stack-sm">
        <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap;">
          <div style="display:flex;align-items:center;gap:10px;">
            <button class="pill-btn" data-go-route="home">← ${ui("Home", "ಮುಖಪುಟ")}</button>
            <div>
              <h1 style="font-size:1.22rem;font-weight:800;">✨ ${ui("AI Seva & Exam Assistant", "AI ಸೇವಾ & ಪರೀಕ್ಷಾ ಸಹಾಯಕ")}</h1>
              <p style="font-size:0.78rem;color:var(--text-secondary);">${ui("Basavashree Cyber Cafe • English & ಕನ್ನಡ", "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ • ಇಂಗ್ಲಿಷ್ & ಕನ್ನಡ")}</p>
            </div>
          </div>
          <div style="display:flex;gap:6px;">
            <button class="pill-btn" id="btn-toggle-key-panel">🔑 ${hasKey ? ui("API Key Set", "ಕೀ ಸಿದ್ಧ") : ui("Set Gemini Key", "Gemini ಕೀ ಸೇರಿಸಿ")}</button>
            ${state.aiMessages.length ? `<button class="pill-btn" id="btn-clear-ai">🗑</button>` : ""}
          </div>
        </div>

        ${
          state.showApiKeyPanel || !hasKey
            ? `
            <div class="card stack-sm" style="border-color:color-mix(in srgb,var(--primary) 45%,var(--border));background:color-mix(in srgb,var(--primary-soft) 45%,var(--surface));">
              <div style="font-weight:800;font-size:0.9rem;">🔑 ${ui("Connect Gemini API for GitHub Pages (Stored Locally in Your Browser)", "GitHub Pages ಗಾಗಿ Gemini API ಕೀ ಸಂಪರ್ಕಿಸಿ (ನಿಮ್ಮ ಬ್ರೌಸರ್‌ನಲ್ಲಿ ಮಾತ್ರ ಉಳಿಯುತ್ತದೆ)")}</div>
              <p style="font-size:0.8rem;color:var(--text-secondary);">
                ${ui("For security on static GitHub Pages, no API key is embedded in the code. Paste your own Gemini API key from Google AI Studio to enable live chat, photo scanning & Resume AI Polish.", "ಸುರಕ್ಷತೆಗಾಗಿ ಕೋಡ್‌ನಲ್ಲಿ ಯಾವುದೇ API ಕೀ ಸೇರಿಸಿಲ್ಲ. ಲೈವ್ AI ಚಾಟ್ ಮತ್ತು ಫೋಟೋ ಸ್ಕ್ಯಾನ್‌ಗಾಗಿ ನಿಮ್ಮ Google AI Studio Gemini API ಕೀ ನಮೂದಿಸಿ.")}
              </p>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <input type="password" id="gemini-key-input" class="input" style="flex:1;min-width:210px;" value="${esc(state.geminiApiKey)}" placeholder="AIza..." />
                <button class="btn btn-primary btn-sm" id="btn-save-gemini-key">${ui("Save Key", "ಉಳಿಸಿ")}</button>
              </div>
            </div>`
            : ""
        }
      </div>

      ${
        state.aiMessages.length === 0
          ? `
          <div class="glow-card">
            <div class="glow-card-inner executive-card" style="border:none;">
              <div class="stack-sm">
                <span class="badge badge-emerald-solid badge-pulse" style="align-self:flex-start;">${ui("LIVE • 24/7 BILINGUAL AI DESK", "LIVE • 24/7 AI ಮಾರ್ಗದರ್ಶಕ")}</span>
                <h2 style="font-size:1.18rem;font-weight:800;color:#fff;">${ui("Instant Guidance for Govt Services, Scholarships & Exams", "ಸರ್ಕಾರಿ ಸೇವೆಗಳು, ವಿದ್ಯಾರ್ಥಿವೇತನ ಮತ್ತು ಪರೀಕ್ಷಾ ಮಾರ್ಗದರ್ಶನ")}</h2>
                <p style="font-size:0.86rem;color:var(--hero-muted);">${ui("Ask anything in English or Kannada — or attach a photo of any govt circular, job notification, or scholarship notice for an instant summary.", "ಇಂಗ್ಲಿಷ್ ಅಥವಾ ಕನ್ನಡದಲ್ಲಿ ಪ್ರಶ್ನೆ ಕೇಳಿ — ಅಥವಾ ಯಾವುದೇ ಸರ್ಕಾರಿ ಸುತ್ತೋಲೆ / ಉದ್ಯೋಗ ಪ್ರಕಟಣೆಯ ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ.")}</p>
              </div>
            </div>
          </div>

          <div class="grid-2 collapse-xs">
            ${DATA.aiQuickPrompts
              .map(
                (p) => `
                <button class="card lift-card" style="text-align:left;cursor:pointer;" data-ai-prompt="${esc(t(p.prompt))}">
                  <div style="font-weight:800;font-size:0.9rem;color:var(--primary);">✨ ${esc(t(p.label))}</div>
                  <div style="font-size:0.8rem;color:var(--text-secondary);margin-top:4px;">${esc(t(p.prompt))}</div>
                </button>`
              )
              .join("")}
          </div>`
          : `
          <div class="chat-feed">
            ${state.aiMessages
              .map(
                (m) => `
                <div class="chat-bubble ${m.role}">
                  ${m.role === "assistant" ? `<div style="font-size:0.76rem;font-weight:800;color:var(--primary);margin-bottom:5px;">✨ ${ui("Basavashree AI Assistant", "ಬಸವಶ್ರೀ AI ಸಹಾಯಕ")}</div>` : ""}
                  ${m.imageDataUrl ? `<img src="${m.imageDataUrl}" alt="Attached" style="max-width:240px;border-radius:10px;display:block;margin-bottom:8px;" />` : ""}
                  <div>${esc(m.text)}</div>
                  ${
                    m.role === "assistant"
                      ? `<div style="display:flex;gap:10px;margin-top:8px;padding-top:6px;border-top:1px solid var(--border);font-size:0.76rem;">
                          <button class="text-link-btn" style="padding:2px 6px;" data-copy-text="${esc(m.text)}">📋 ${ui("Copy", "ಕಾಪಿ")}</button>
                          <button class="text-link-btn" style="padding:2px 6px;color:var(--emerald);" data-wa-text="${esc(m.text)}">📤 WhatsApp</button>
                        </div>`
                      : ""
                  }
                </div>`
              )
              .join("")}
            ${state.aiBusy ? `<div class="chat-bubble assistant">⏳ ${ui("Preparing your answer...", "ಉತ್ತರ ಸಿದ್ಧಪಡಿಸಲಾಗುತ್ತಿದೆ...")}</div>` : ""}
            ${state.aiError ? `<div class="card" style="background:var(--danger-soft);border-color:var(--danger);color:var(--danger-text);font-size:0.86rem;">⚠ ${esc(state.aiError)}</div>` : ""}
          </div>`
      }

      <div class="chat-composer">
        ${
          state.aiAttachedDataUrl
            ? `
            <div style="display:flex;align-items:center;gap:10px;background:var(--primary-soft);padding:6px 10px;border-radius:12px;">
              <img src="${state.aiAttachedDataUrl}" alt="Attached" style="width:40px;height:40px;object-fit:cover;border-radius:8px;" />
              <span style="flex:1;font-size:0.8rem;font-weight:700;color:var(--primary-soft-text);">${ui("Notice photo attached", "ಚಿತ್ರ ಲಗತ್ತಿಸಲಾಗಿದೆ")}</span>
              <button class="text-link-btn" id="btn-remove-ai-img">✕</button>
            </div>`
            : ""
        }
        <div style="display:flex;align-items:center;gap:8px;">
          <label class="pill-btn" style="cursor:pointer;min-height:46px;" title="${esc(ui("Attach notice photo", "ಚಿತ್ರ ಲಗತ್ತಿಸಿ"))}">
            🖼️
            <input type="file" id="ai-photo-input" accept="image/*" hidden />
          </label>
          <input id="ai-prompt-input" class="input" style="flex:1;" placeholder="${esc(ui("Ask about Seva Sindhu, SSP, KPSC, documents...", "ಸೇವಾ ಸಿಂಧು, SSP, KPSC ಅಥವಾ ದಾಖಲೆಗಳ ಬಗ್ಗೆ ಕೇಳಿ..."))}" ${state.aiBusy ? "disabled" : ""} />
          <button class="btn btn-primary btn-sm" id="btn-ai-send" style="min-height:46px;" ${state.aiBusy ? "disabled" : ""}>➤</button>
        </div>
      </div>
    `;
  }

  function renderAlertCardHtml(alert) {
    const badgeClass =
      alert.urgency === "CLOSING_SOON" ? "badge-amber badge-pulse" : alert.urgency === "OPEN_NOW" ? "badge-emerald" : "badge-blue";
    return `
      <article class="card lift-card stack-sm">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
          <span class="badge badge-blue">${esc(t(alert.categoryTag))}</span>
          <span class="badge ${badgeClass}">${esc(t(alert.deadlineLabel))}</span>
        </div>
        <h3 style="font-size:1.02rem;font-weight:800;">${esc(t(alert.title))}</h3>
        <div style="font-size:0.8rem;font-weight:700;color:var(--primary);">${esc(t(alert.department))}</div>
        <p style="font-size:0.84rem;color:var(--text-secondary);">${esc(t(alert.eligibility))}</p>
        <div class="btn-row" style="margin-top:4px;">
          <button class="btn btn-outline btn-sm" data-open-service="${esc(alert.linkedServiceId)}">📋 ${ui("Checklist", "ದಾಖಲೆ ಪಟ್ಟಿ")}</button>
          <button class="btn btn-emerald btn-sm" data-wa-alert="${esc(t(alert.title))}">💬 ${ui("Apply via WhatsApp", "ವಾಟ್ಸಾಪ್ ಅರ್ಜಿ")}</button>
        </div>
      </article>
    `;
  }

  function renderAlertsView() {
    return `
      <div class="stack-sm">
        <h1 style="font-size:1.35rem;font-weight:800;">📢 ${ui("Job & Scholarship Alerts", "ಉದ್ಯೋಗ ಮತ್ತು ವಿದ್ಯಾರ್ಥಿವೇತನ ಅಧಿಸೂಚನೆಗಳು")}</h1>
        <p style="font-size:0.86rem;color:var(--text-secondary);">${ui("Active Karnataka & Central exam cycles, scholarship deadlines, and document checklists.", "ಕರ್ನಾಟಕ ಮತ್ತು ಕೇಂದ್ರ ಸರ್ಕಾರದ ಪರೀಕ್ಷಾ ಅರ್ಜಿಗಳು ಮತ್ತು ವಿದ್ಯಾರ್ಥಿವೇತನದ ಕೊನೆಯ ದಿನಾಂಕಗಳು.")}</p>
      </div>
      <div class="stack-sm">
        ${DATA.alerts.map((a) => renderAlertCardHtml(a)).join("")}
      </div>
    `;
  }

  function renderContactView() {
    const info = DATA.businessInfo;
    return `
      <div class="executive-card">
        <div class="stack-sm">
          <div style="display:flex;align-items:center;gap:14px;">
            <img src="app/src/main/res/drawable/ic_app_logo_1796625928621.jpg" alt="Basavashree Cyber Cafe" class="brand-logo-img" style="width:58px;height:58px;border-radius:16px;" onerror="this.style.display='none'" />
            <div>
              <h1 style="font-size:1.38rem;font-weight:800;color:#fff;">${esc(t(info.shopName))}</h1>
              <div style="font-size:0.84rem;color:var(--hero-accent);font-weight:700;">${esc(t(info.timings))}</div>
            </div>
          </div>
          <p style="font-size:0.88rem;color:var(--hero-muted);">${esc(t(info.tagline))}</p>
        </div>
      </div>

      <div class="card stack-sm">
        <h2 style="font-size:1.05rem;font-weight:800;">📍 ${ui("Shop Location & Landmark", "ಅಂಗಡಿ ವಿಳಾಸ ಮತ್ತು ಗುರುತು")}</h2>
        <p style="font-size:0.9rem;color:var(--text-primary);font-weight:600;">${esc(t(info.address))}</p>
        <p style="font-size:0.84rem;color:var(--text-secondary);"><strong>${ui("Landmark:", "ಗುರುತು:")}</strong> ${esc(t(info.landmark))}</p>
        <a class="btn btn-primary" target="_blank" rel="noopener noreferrer" href="https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(info.mapsQuery)}">
          🗺️ ${ui("Open in Google Maps", "ಗೂಗಲ್ ಮ್ಯಾಪ್ಸ್‌ನಲ್ಲಿ ತೆರೆಯಿರಿ")}
        </a>
      </div>

      <div class="card stack-sm">
        <h2 style="font-size:1.05rem;font-weight:800;">📞 ${ui("Direct Phone, WhatsApp & Email", "ನೇರ ಫೋನ್, ವಾಟ್ಸಾಪ್ ಮತ್ತು ಇಮೇಲ್")}</h2>
        <div class="btn-row stack-mobile">
          <a class="btn btn-primary btn-sm" href="tel:+${esc(info.primaryPhoneRaw)}">📞 ${esc(info.primaryPhoneDisplay)}</a>
          <a class="btn btn-outline btn-sm" href="tel:+${esc(info.secondaryPhoneRaw)}">📞 ${esc(info.secondaryPhoneDisplay)}</a>
        </div>
        <button class="btn btn-emerald" id="btn-contact-whatsapp">💬 ${ui("Chat on WhatsApp Now", "ಈಗಲೇ ವಾಟ್ಸಾಪ್ ಚಾಟ್ ಮಾಡಿ")}</button>
        <div style="display:flex;flex-direction:column;gap:6px;padding-top:6px;font-size:0.86rem;">
          <a href="mailto:${esc(info.primaryEmail)}" style="color:var(--primary);font-weight:700;">✉️ ${esc(info.primaryEmail)}</a>
          <a href="mailto:${esc(info.secondaryEmail)}" style="color:var(--primary);font-weight:700;">✉️ ${esc(info.secondaryEmail)}</a>
        </div>
      </div>

      <div class="card stack-sm">
        <h2 style="font-size:1.05rem;font-weight:800;">🏅 ${ui("Leadership & Management", "ಸ್ಥಾಪಕರು ಮತ್ತು ನಿರ್ವಹಣೆ")}</h2>
        <div class="grid-2 collapse-xs">
          <div style="padding:12px;border-radius:14px;background:var(--surface-subtle);">
            <div style="font-size:0.76rem;color:var(--text-secondary);font-weight:700;">${ui("FOUNDER", "ಸ್ಥಾಪಕರು")}</div>
            <div style="font-size:1rem;font-weight:800;margin-top:2px;">${esc(t(info.founder))}</div>
          </div>
          <div style="padding:12px;border-radius:14px;background:var(--surface-subtle);">
            <div style="font-size:0.76rem;color:var(--text-secondary);font-weight:700;">${ui("MANAGED BY", "ನಿರ್ವಹಣೆ")}</div>
            <div style="font-size:1rem;font-weight:800;margin-top:2px;">${esc(t(info.managedBy))}</div>
          </div>
        </div>
      </div>
    `;
  }

  /* ==========================================================================
     Interactive Document Checklist Modal
     ========================================================================== */
  function openChecklistModal(serviceId) {
    state.activeChecklistServiceId = serviceId;
    renderChecklistModal();
    document.getElementById("checklist-modal").classList.add("open");
  }

  function closeChecklistModal() {
    state.activeChecklistServiceId = null;
    document.getElementById("checklist-modal").classList.remove("open");
  }

  function renderChecklistModal() {
    const body = document.getElementById("checklist-modal-body");
    const service = DATA.services.find((s) => s.id === state.activeChecklistServiceId);
    if (!body || !service) return;

    const total = service.documents.length;
    const checked = service.documents.filter((d) => state.checkedDocIds.has(d.id)).length;
    const pct = total ? Math.round((checked / total) * 100) : 0;

    body.innerHTML = `
      <div class="stack-sm">
        <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px;">
          <div>
            <span class="badge badge-blue">${ui("DOCUMENT CHECKLIST", "ದಾಖಲೆಗಳ ಪಟ್ಟಿ")}</span>
            <h2 style="font-size:1.18rem;font-weight:800;margin-top:6px;">${esc(t(service.name))}</h2>
          </div>
          <button class="pill-btn" id="btn-close-checklist" style="min-height:38px;">✕</button>
        </div>

        <p style="font-size:0.84rem;color:var(--text-secondary);">${esc(t(service.shortDescription))}</p>

        <div class="card" style="padding:12px;background:var(--surface-subtle);">
          <div style="display:flex;justify-content:space-between;font-size:0.8rem;font-weight:800;margin-bottom:6px;">
            <span>${ui("Readiness Progress", "ದಾಖಲೆ ಸಿದ್ಧತೆ")}</span>
            <span style="color:var(--emerald);">${checked}/${total} (${pct}%)</span>
          </div>
          <div class="progress-track"><div class="progress-fill" style="width:${pct}%;"></div></div>
        </div>

        <div class="stack-sm">
          ${service.documents
            .map((doc) => {
              const isChecked = state.checkedDocIds.has(doc.id);
              return `
                <div class="check-row ${isChecked ? "checked" : ""}" data-toggle-doc="${esc(doc.id)}">
                  <div class="check-box">${isChecked ? "✓" : ""}</div>
                  <div style="flex:1;">
                    <div style="font-size:0.88rem;font-weight:700;color:var(--text-primary);">${esc(t(doc.label))}</div>
                    <div style="font-size:0.74rem;color:${doc.mandatory ? "var(--amber)" : "var(--text-muted)"};font-weight:700;">
                      ${doc.mandatory ? ui("Required", "ಕಡ್ಡಾಯ") : ui("Optional / If applicable", "ಐಚ್ಛಿಕ / ಅನ್ವಯಿಸಿದರೆ")}
                    </div>
                  </div>
                </div>`;
            })
            .join("")}
        </div>

        <div class="card" style="padding:12px;background:var(--amber-soft);border-color:color-mix(in srgb,var(--amber) 45%,transparent);font-size:0.82rem;color:var(--amber-soft-text);">
          <strong>💡 ${ui("Pro Tip:", "ಸಲಹೆ:")}</strong> ${esc(t(service.visitTip))}
        </div>

        <div class="btn-row">
          <button class="btn btn-outline btn-sm" id="btn-reset-checklist">↺ ${ui("Reset", "ಮರುಹೊಂದಿಸಿ")}</button>
          <button class="btn btn-emerald btn-sm" id="btn-checklist-wa">💬 ${ui("Inquire on WhatsApp", "ವಾಟ್ಸಾಪ್ ವಿಚಾರಣೆ")}</button>
        </div>
      </div>
    `;

    document.getElementById("btn-close-checklist")?.addEventListener("click", closeChecklistModal);
    body.querySelectorAll("[data-toggle-doc]").forEach((row) => {
      row.addEventListener("click", () => {
        const id = row.getAttribute("data-toggle-doc");
        if (state.checkedDocIds.has(id)) state.checkedDocIds.delete(id);
        else state.checkedDocIds.add(id);
        persist();
        renderChecklistModal();
        if (state.route === "home" || state.route === "services") renderMain();
      });
    });
    document.getElementById("btn-reset-checklist")?.addEventListener("click", () => {
      service.documents.forEach((d) => state.checkedDocIds.delete(d.id));
      persist();
      renderChecklistModal();
      if (state.route === "home" || state.route === "services") renderMain();
    });
    document.getElementById("btn-checklist-wa")?.addEventListener("click", () => {
      openWhatsApp(
        ui(
          `Hello Basavashree Cyber Cafe, Talikoti! I want to apply for "${service.name.en}". I have ${checked}/${total} documents ready.`,
          `ನಮಸ್ಕಾರ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, ತಾಳಿಕೋಟಿ! ನನಗೆ "${service.name.kn}" ಸೇವೆಗೆ ಅರ್ಜಿ ಸಲ್ಲಿಸಬೇಕಾಗಿದೆ. ${checked}/${total} ದಾಖಲೆಗಳು ಸಿದ್ಧವಿವೆ.`
        )
      );
    });
  }

  /* ==========================================================================
     Shop Counter QR Poster Print Modal & A4 Print Trigger
     ========================================================================== */
  function openPosterModal() {
    const body = document.getElementById("poster-modal-body");
    if (!body) return;
    body.innerHTML = `
      <div class="stack-sm">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <h2 style="font-size:1.1rem;font-weight:800;">🖨️ ${ui("Shop Counter QR Poster (A4)", "ಅಂಗಡಿ ಕೌಂಟರ್ QR ಪೋಸ್ಟರ್ (A4)")}</h2>
          <button class="pill-btn" id="btn-close-poster" style="min-height:36px;">✕</button>
        </div>
        <div style="max-height:56dvh;overflow:auto;border:1px solid var(--border);border-radius:14px;padding:8px;background:#f1f5f9;">
          ${RENDERER.renderShopQrPosterHtml()}
        </div>
        <button class="btn btn-primary" id="btn-print-poster-now">🖨️ ${ui("Print / Save A4 Poster PDF", "A4 ಪೋಸ್ಟರ್ ಪ್ರಿಂಟ್ / PDF")}</button>
      </div>
    `;
    document.getElementById("poster-modal").classList.add("open");
    document.getElementById("btn-close-poster")?.addEventListener("click", () => {
      document.getElementById("poster-modal").classList.remove("open");
    });
    document.getElementById("btn-print-poster-now")?.addEventListener("click", () => {
      triggerA4Print(RENDERER.renderShopQrPosterHtml());
    });
  }

  function triggerA4Print(htmlContent) {
    const stage = document.getElementById("print-stage");
    if (!stage) return;
    stage.innerHTML = htmlContent;
    setTimeout(() => window.print(), 180);
  }

  /* ==========================================================================
     Gemini REST API Calls (User-provided key on static GitHub Pages)
     ========================================================================== */
  async function callGeminiRest({ prompt, imageDataUrl, imageMime, jsonMode }) {
    const apiKey = state.geminiApiKey.trim();
    if (!apiKey) {
      throw new Error(
        ui(
          "Please enter your Gemini API key above first (from Google AI Studio) to use live AI on GitHub Pages.",
          "ಲೈವ್ AI ಬಳಸಲು ದಯವಿಟ್ಟು ಮೇಲಿನ ಬಾಕ್ಸ್‌ನಲ್ಲಿ ನಿಮ್ಮ Gemini API ಕೀ ನಮೂದಿಸಿ."
        )
      );
    }

    const parts = [];
    if (imageDataUrl && imageMime) {
      const base64 = imageDataUrl.split(",")[1];
      if (base64) {
        parts.push({ inline_data: { mime_type: imageMime, data: base64 } });
      }
    }
    parts.push({ text: prompt });

    const body = {
      system_instruction: {
        parts: [
          {
            text:
              'You are the official bilingual AI Citizen & Career Assistant for "Basavashree Cyber Cafe" (ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ), Near S.K. Degree College, Opposite Trends Shopping Mall (Downside), Devara Hipparagi Road, Talikoti, Karnataka - 586214. Open 8 AM – 10 PM daily. Founder: A.G. Hugar. Managed by: Devaraj Hugar & Shrishail Hugar. Services: Seva Sindhu, Nadakacheri, Bhoomi RTC, PAN, Kaveri 2.0, RTI, KPSC/Police/Banking/SSC/KEA exam applications, SSP/NSP scholarships, Competitive Exam Books, Computer Training, QR Self-Print (B&W ₹2/pg, Color ₹10/pg), Instant Resume Builder. Reply concisely in Kannada when requested or English otherwise.'
          }
        ]
      },
      contents: [{ role: "user", parts }]
    };

    if (jsonMode) {
      body.generationConfig = { responseMimeType: "application/json" };
    }

    const res = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${encodeURIComponent(apiKey)}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
      }
    );

    const data = await res.json();
    if (!res.ok) {
      throw new Error(data?.error?.message || `Gemini API Error (${res.status})`);
    }
    const text = data?.candidates?.[0]?.content?.parts?.map((p) => p.text || "").join("") || "";
    if (!text.trim()) throw new Error("Gemini returned an empty response.");
    return text.trim();
  }

  async function sendAiChatMessage(text) {
    const cleaned = (text || "").trim();
    const imgUrl = state.aiAttachedDataUrl;
    const imgMime = state.aiAttachedMime;
    const effective =
      cleaned ||
      (imgUrl
        ? ui(
            "Analyze this notice/document photo and summarize eligibility, required documents, and deadlines.",
            "ಈ ಚಿತ್ರದಲ್ಲಿರುವ ಮಾಹಿತಿ, ಬೇಕಾದ ದಾಖಲೆಗಳು ಮತ್ತು ಕೊನೆಯ ದಿನಾಂಕವನ್ನು ಕನ್ನಡದಲ್ಲಿ ವಿವರಿಸಿ."
          )
        : "");
    if (!effective || state.aiBusy) return;

    state.aiError = null;
    state.aiMessages.push({ role: "user", text: effective, imageDataUrl: imgUrl });
    state.aiAttachedDataUrl = null;
    state.aiAttachedMime = null;
    state.aiBusy = true;
    renderMain();

    try {
      const langHint =
        state.lang === "kn"
          ? "[Respond clearly in Kannada unless asked strictly in English]\n"
          : "[Respond clearly in English unless asked in Kannada]\n";
      const reply = await callGeminiRest({
        prompt: langHint + effective,
        imageDataUrl: imgUrl,
        imageMime: imgMime,
        jsonMode: false
      });
      state.aiMessages.push({ role: "assistant", text: reply });
    } catch (err) {
      state.aiError = err.message || "AI request failed.";
    } finally {
      state.aiBusy = false;
      renderMain();
    }
  }

  async function polishResumeWithAi() {
    if (state.resumeAiBusy) return;
    if (!state.geminiApiKey.trim()) {
      state.resumeAiError = ui(
        "Set your Gemini API key in the AI Assistant screen (✨) first to use AI Resume Polish.",
        "AI ರೆಸ್ಯೂಮ್ ಸುಧಾರಣೆಗೆ ಮೊದಲು AI ಸಹಾಯಕ (✨) ಪರದೆಯಲ್ಲಿ ನಿಮ್ಮ Gemini API ಕೀ ನಮೂದಿಸಿ."
      );
      state.resumeAiMessage = null;
      renderMain();
      return;
    }

    state.resumeAiBusy = true;
    state.resumeAiError = null;
    state.resumeAiMessage = null;
    renderMain();

    try {
      const r = state.resume;
      const eduText = r.educations.map((e) => `${e.qualification} (${e.boardOrUniversity}, ${e.year}, ${e.percentage})`).join("; ");
      const prompt = `Return strictly valid JSON with keys "careerObjective" (string), "polishedExperience" (string), "achievements" (string), "suggestedSkills" (array of up to 4 short skill strings). Polish this Indian job candidate's resume into crisp ATS English without inventing fake facts.
Name: ${r.fullName || "Candidate"}
Education: ${eduText}
Objective: ${r.careerObjective}
Skills: ${RENDERER.allSkills(r).join(", ")}
Experience: ${r.workExperience}
Achievements: ${r.achievements}`;

      const rawJson = await callGeminiRest({ prompt, jsonMode: true });
      const parsed = JSON.parse(rawJson);
      if (parsed.careerObjective) r.careerObjective = parsed.careerObjective;
      if (parsed.polishedExperience) r.workExperience = parsed.polishedExperience;
      if (parsed.achievements) r.achievements = parsed.achievements;
      if (Array.isArray(parsed.suggestedSkills)) {
        const existing = new Set(RENDERER.allSkills(r).map((s) => s.toLowerCase()));
        const extras = parsed.suggestedSkills.filter((s) => typeof s === "string" && !existing.has(s.toLowerCase()));
        if (extras.length) {
          r.customSkillsText = [r.customSkillsText.trim(), extras.join(", ")].filter(Boolean).join(", ");
        }
      }
      persist();
      state.resumeAiMessage = ui(
        "Gemini AI polished your Objective, Experience, Achievements & Skills!",
        "AI ನಿಮ್ಮ ವೃತ್ತಿ ಗುರಿ, ಅನುಭವ ಮತ್ತು ಕೌಶಲ್ಯಗಳನ್ನು ಸುಧಾರಿಸಿದೆ!"
      );
    } catch (err) {
      state.resumeAiError = err.message || "Failed to polish resume.";
    } finally {
      state.resumeAiBusy = false;
      renderMain();
    }
  }

  /* ==========================================================================
     Event Binding per Rendered View
     ========================================================================== */
  function bindViewEvents() {
    const root = document.getElementById("main-view");
    if (!root) return;

    // Generic navigation triggers
    root.querySelectorAll("[data-go-route]").forEach((el) => {
      el.addEventListener("click", () => navigate(el.getAttribute("data-go-route")));
    });

    root.querySelectorAll("[data-go-services]").forEach((el) => {
      el.addEventListener("click", () => {
        const cat = el.getAttribute("data-go-services");
        navigate("services", { category: cat === "all" ? null : cat, clearSearch: true });
      });
    });

    root.querySelectorAll("[data-open-service]").forEach((el) => {
      el.addEventListener("click", () => openChecklistModal(el.getAttribute("data-open-service")));
    });

    root.querySelectorAll("[data-wa-alert]").forEach((el) => {
      el.addEventListener("click", () => {
        const title = el.getAttribute("data-wa-alert");
        openWhatsApp(
          ui(
            `Hello Basavashree Cyber Cafe, Talikoti! I want to apply for "${title}". Please share application timing & fees.`,
            `ನಮಸ್ಕಾರ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, ತಾಳಿಕೋಟಿ! ನನಗೆ "${title}" ಅರ್ಜಿ ಸಲ್ಲಿಸಬೇಕಾಗಿದೆ.`
          )
        );
      });
    });

    // Home actions
    document.getElementById("btn-next-quote")?.addEventListener("click", () => {
      state.quoteOffset += 1;
      renderMain();
    });

    document.getElementById("btn-share-quote")?.addEventListener("click", () => {
      const idx = (todayIndex() + state.quoteOffset) % DATA.thoughts.length;
      const th = DATA.thoughts[idx];
      openWhatsApp(`✨ "${t(th.quote)}"\n— ${t(th.author)}\n\nShared via ${t(DATA.businessInfo.shopName)}, Talikoti`);
    });

    document.getElementById("btn-hero-whatsapp")?.addEventListener("click", () => openWhatsApp(generalWhatsAppGreeting()));
    document.getElementById("btn-contact-whatsapp")?.addEventListener("click", () => openWhatsApp(generalWhatsAppGreeting()));

    // Services filter & search
    const searchInput = document.getElementById("service-search-input");
    if (searchInput) {
      searchInput.addEventListener("input", (e) => {
        state.searchQuery = e.target.value;
        const pos = e.target.selectionStart;
        renderMain();
        const fresh = document.getElementById("service-search-input");
        if (fresh) {
          fresh.focus();
          fresh.setSelectionRange(pos, pos);
        }
      });
    }
    document.getElementById("btn-clear-search")?.addEventListener("click", () => {
      state.searchQuery = "";
      renderMain();
    });
    root.querySelectorAll("[data-filter-cat]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const c = btn.getAttribute("data-filter-cat");
        state.selectedCategory = c || null;
        renderMain();
      });
    });

    // Resume Builder bindings
    root.querySelectorAll("[data-resume-tab]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.resumeTab = btn.getAttribute("data-resume-tab");
        renderMain();
      });
    });
    document.getElementById("btn-resume-sample")?.addEventListener("click", () => {
      const curTpl = state.resume.selectedTemplate;
      const curPhoto = state.resume.photoDataUrl;
      state.resume = { ...sampleResume(), selectedTemplate: curTpl, photoDataUrl: curPhoto };
      persist();
      renderMain();
      showToast(ui("Sample profile filled!", "ಮಾದರಿ ವಿವರ ಭರ್ತಿ ಮಾಡಲಾಗಿದೆ!"));
    });
    document.getElementById("btn-resume-clear")?.addEventListener("click", () => {
      const curTpl = state.resume.selectedTemplate;
      state.resume = { ...defaultResume(), selectedTemplate: curTpl };
      persist();
      renderMain();
      showToast(ui("Resume form cleared", "ಫಾರ್ಮ್ ತೆರವುಗೊಳಿಸಲಾಗಿದೆ"));
    });
    document.getElementById("btn-resume-ai-polish")?.addEventListener("click", polishResumeWithAi);

    document.getElementById("resume-photo-input")?.addEventListener("change", (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        state.resume.photoDataUrl = String(reader.result || "");
        renderMain();
      };
      reader.readAsDataURL(file);
    });
    document.getElementById("btn-remove-photo")?.addEventListener("click", () => {
      state.resume.photoDataUrl = "";
      renderMain();
    });

    root.querySelectorAll("[data-rfield]").forEach((input) => {
      input.addEventListener("input", (e) => {
        state.resume[input.getAttribute("data-rfield")] = e.target.value;
        persist();
      });
    });
    root.querySelectorAll("[data-obj-preset]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const p = DATA.objectivePresets.find((o) => o.id === btn.getAttribute("data-obj-preset"));
        if (p) {
          state.resume.careerObjective = p.text;
          persist();
          renderMain();
        }
      });
    });
    root.querySelectorAll("[data-edu-id]").forEach((input) => {
      input.addEventListener("input", (e) => {
        const id = input.getAttribute("data-edu-id");
        const field = input.getAttribute("data-edu-field");
        state.resume.educations = state.resume.educations.map((ed) => (ed.id === id ? { ...ed, [field]: e.target.value } : ed));
        persist();
      });
    });
    root.querySelectorAll("[data-remove-edu]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = btn.getAttribute("data-remove-edu");
        state.resume.educations = state.resume.educations.filter((ed) => ed.id !== id);
        persist();
        renderMain();
      });
    });
    root.querySelectorAll("[data-add-edu]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.resume.educations.push({
          id: `edu_${Date.now()}`,
          qualification: btn.getAttribute("data-add-edu"),
          boardOrUniversity: "",
          year: "",
          percentage: ""
        });
        persist();
        renderMain();
      });
    });
    root.querySelectorAll("[data-toggle-skill]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const sk = btn.getAttribute("data-toggle-skill");
        if (state.resume.computerSkills.includes(sk)) {
          state.resume.computerSkills = state.resume.computerSkills.filter((s) => s !== sk);
        } else {
          state.resume.computerSkills.push(sk);
        }
        persist();
        renderMain();
      });
    });
    root.querySelectorAll("[data-select-tpl]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.resume.selectedTemplate = btn.getAttribute("data-select-tpl");
        persist();
        renderMain();
      });
    });
    document.getElementById("btn-print-resume")?.addEventListener("click", () => {
      triggerA4Print(RENDERER.renderResumeHtml(state.resume));
    });
    document.getElementById("btn-whatsapp-resume")?.addEventListener("click", () => {
      openWhatsApp(
        `Hello Basavashree Cyber Cafe! I created my resume (${state.resume.fullName || "Applicant"}) using Template #${
          DATA.resumeTemplates.find((tpl) => tpl.id === state.resume.selectedTemplate)?.number || 1
        } and would like to print copies.`
      );
    });

    // QR Self-Print bindings
    root.querySelectorAll("[data-sp-tab]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.selfPrintTab = btn.getAttribute("data-sp-tab");
        renderMain();
      });
    });
    document.getElementById("btn-copy-print-link")?.addEventListener("click", async () => {
      try {
        await navigator.clipboard.writeText(DATA.selfPrintConfig.portalUrl);
        showToast(ui("Self-Print portal link copied!", "ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ ಲಿಂಕ್ ಕಾಪಿ ಮಾಡಲಾಗಿದೆ!"));
      } catch {
        showToast(DATA.selfPrintConfig.portalUrl);
      }
    });
    document.getElementById("btn-open-poster-modal")?.addEventListener("click", openPosterModal);

    document.getElementById("sp-name")?.addEventListener("input", (e) => {
      state.printDraft.customerName = e.target.value;
    });
    document.getElementById("sp-mobile")?.addEventListener("input", (e) => {
      state.printDraft.mobileNumber = e.target.value;
    });
    document.getElementById("sp-file-input")?.addEventListener("change", (e) => {
      const files = Array.from(e.target.files || []);
      files.forEach((f, idx) => {
        state.printDraft.files.push({
          id: `f_${Date.now()}_${idx}`,
          name: f.name,
          sizeKb: Math.max(1, Math.round(f.size / 1024)),
          pages: 1
        });
      });
      renderMain();
    });
    root.querySelectorAll("[data-page-delta]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = btn.getAttribute("data-file-id");
        const delta = Number(btn.getAttribute("data-page-delta"));
        state.printDraft.files = state.printDraft.files.map((f) => (f.id === id ? { ...f, pages: Math.max(1, Math.min(500, f.pages + delta)) } : f));
        renderMain();
      });
    });
    root.querySelectorAll("[data-remove-file]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = btn.getAttribute("data-remove-file");
        state.printDraft.files = state.printDraft.files.filter((f) => f.id !== id);
        renderMain();
      });
    });
    root.querySelectorAll("[data-sp-opt]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.printDraft[btn.getAttribute("data-sp-opt")] = btn.getAttribute("data-val");
        renderMain();
      });
    });
    root.querySelectorAll("[data-sp-copies]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.printDraft.copies = Number(btn.getAttribute("data-sp-copies"));
        renderMain();
      });
    });
    document.getElementById("btn-submit-print-job")?.addEventListener("click", () => {
      const est = calcPrintEstimate(state.printDraft);
      const tokenId = `#BS-${Math.floor(1000 + Math.random() * 9000)}`;
      const job = {
        tokenId,
        customerName: state.printDraft.customerName.trim() || "Walk-in Customer",
        mobileNumber: state.printDraft.mobileNumber.trim() || "Not provided",
        fileNames: state.printDraft.files.map((f) => f.name),
        printType: state.printDraft.printType,
        paperSize: state.printDraft.paperSize,
        sides: state.printDraft.sides,
        copies: state.printDraft.copies,
        totalPages: est.totalPages,
        estimatedTotal: est.total,
        submittedAt: new Date().toLocaleString("en-IN", { hour: "2-digit", minute: "2-digit", day: "2-digit", month: "short" }),
        status: "PENDING"
      };
      state.printQueue.unshift(job);
      state.latestTokenJob = job;
      state.printDraft.files = [];
      persist();
      renderMain();
      showToast(ui(`Token ${tokenId} created!`, `ಟೋಕನ್ ${tokenId} ಸಿದ್ಧವಾಗಿದೆ!`));
    });
    document.getElementById("btn-send-token-wa")?.addEventListener("click", () => {
      const j = state.latestTokenJob;
      if (!j) return;
      openWhatsApp(
        `🖨️ Basavashree Cyber Cafe Self-Print Order\nToken: ${j.tokenId}\nName: ${j.customerName}\nPhone: ${j.mobileNumber}\nType: ${
          j.printType === "color" ? "Color" : "B&W"
        } | ${j.paperSize} | ${j.sides}\nPages: ${j.totalPages} × ${j.copies} copies\nEst. Total: ₹${j.estimatedTotal}\nFiles: ${
          j.fileNames.join(", ") || "Sending now"
        }`
      );
    });
    root.querySelectorAll("[data-mark-printed]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = btn.getAttribute("data-mark-printed");
        state.printQueue = state.printQueue.map((j) => (j.tokenId === id ? { ...j, status: "PRINTED" } : j));
        persist();
        renderMain();
      });
    });
    root.querySelectorAll("[data-del-job]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = btn.getAttribute("data-del-job");
        state.printQueue = state.printQueue.filter((j) => j.tokenId !== id);
        persist();
        renderMain();
      });
    });

    // AI Assistant bindings
    document.getElementById("btn-toggle-key-panel")?.addEventListener("click", () => {
      state.showApiKeyPanel = !state.showApiKeyPanel;
      renderMain();
    });
    document.getElementById("btn-save-gemini-key")?.addEventListener("click", () => {
      const val = document.getElementById("gemini-key-input")?.value.trim() || "";
      state.geminiApiKey = val;
      state.showApiKeyPanel = false;
      persist();
      renderMain();
      showToast(val ? ui("Gemini API key saved locally", "Gemini ಕೀ ಉಳಿಸಲಾಗಿದೆ") : ui("Gemini API key cleared", "ಕೀ ತೆಗೆಯಲಾಗಿದೆ"));
    });
    document.getElementById("btn-clear-ai")?.addEventListener("click", () => {
      state.aiMessages = [];
      state.aiError = null;
      renderMain();
    });
    root.querySelectorAll("[data-ai-prompt]").forEach((btn) => {
      btn.addEventListener("click", () => sendAiChatMessage(btn.getAttribute("data-ai-prompt")));
    });
    document.getElementById("ai-photo-input")?.addEventListener("change", (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        state.aiAttachedDataUrl = String(reader.result || "");
        state.aiAttachedMime = file.type || "image/jpeg";
        renderMain();
      };
      reader.readAsDataURL(file);
    });
    document.getElementById("btn-remove-ai-img")?.addEventListener("click", () => {
      state.aiAttachedDataUrl = null;
      state.aiAttachedMime = null;
      renderMain();
    });
    const sendAction = () => {
      const input = document.getElementById("ai-prompt-input");
      sendAiChatMessage(input ? input.value : "");
    };
    document.getElementById("btn-ai-send")?.addEventListener("click", sendAction);
    document.getElementById("ai-prompt-input")?.addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        sendAction();
      }
    });
    root.querySelectorAll("[data-copy-text]").forEach((btn) => {
      btn.addEventListener("click", async () => {
        try {
          await navigator.clipboard.writeText(btn.getAttribute("data-copy-text"));
          showToast(ui("Answer copied!", "ಉತ್ತರ ಕಾಪಿ ಮಾಡಲಾಗಿದೆ!"));
        } catch {
          showToast(ui("Copy failed", "ಕಾಪಿ ವಿಫಲವಾಗಿದೆ"));
        }
      });
    });
    root.querySelectorAll("[data-wa-text]").forEach((btn) => {
      btn.addEventListener("click", () => {
        openWhatsApp(`${btn.getAttribute("data-wa-text")}\n\n— Basavashree Cyber Cafe, Talikoti`);
      });
    });
  }

  /* ==========================================================================
     Global Shell Boot
     ========================================================================== */
  function init() {
    document.getElementById("brand-home-trigger")?.addEventListener("click", () => navigate("home"));

    document.getElementById("btn-theme-toggle")?.addEventListener("click", () => {
      state.theme = state.theme === "light" ? "dark" : "light";
      persist();
      applyThemeAndHeader();
      showToast(state.theme === "dark" ? ui("Theme: Pro Dark", "ಥೀಮ್: ಪ್ರೊ ಡಾರ್ಕ್") : ui("Theme: Pro Light", "ಥೀಮ್: ಪ್ರೊ ಲೈಟ್"));
    });

    document.getElementById("btn-lang-toggle")?.addEventListener("click", () => {
      state.lang = state.lang === "en" ? "kn" : "en";
      persist();
      applyThemeAndHeader();
      renderMain();
      if (state.activeChecklistServiceId) renderChecklistModal();
    });

    document.querySelectorAll("[data-nav]").forEach((btn) => {
      btn.addEventListener("click", () => navigate(btn.getAttribute("data-nav")));
    });

    document.getElementById("ai-fab")?.addEventListener("click", () => navigate("ai"));

    // Close modals on backdrop click or Escape
    document.getElementById("checklist-modal")?.addEventListener("click", (e) => {
      if (e.target.id === "checklist-modal") closeChecklistModal();
    });
    document.getElementById("poster-modal")?.addEventListener("click", (e) => {
      if (e.target.id === "poster-modal") e.target.classList.remove("open");
    });
    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape") {
        closeChecklistModal();
        document.getElementById("poster-modal")?.classList.remove("open");
      }
    });

    applyThemeAndHeader();
    renderMain();
  }

  document.addEventListener("DOMContentLoaded", init);
})();
