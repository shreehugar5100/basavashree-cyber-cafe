/* ==========================================================================
   Basavashree Cyber Cafe — 10-Template A4 Resume & Shop QR Poster Renderer
   Safe HTML escaping + Crisp A4 Print/PDF Output
   ========================================================================== */

(function () {
  function esc(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function nl2br(str) {
    return esc(str).replace(/\n/g, "<br>");
  }

  function allSkills(resume) {
    const extras = (resume.customSkillsText || "")
      .split(/,|\n/)
      .map((s) => s.trim())
      .filter(Boolean);
    return Array.from(new Set([...(resume.computerSkills || []), ...extras]));
  }

  function renderEducationTable(educations, accent, borderStyle) {
    const rows = (educations || [])
      .filter((e) => e.qualification || e.boardOrUniversity || e.year || e.percentage)
      .map(
        (e) => `
          <tr>
            <td style="padding:7px 8px;border:1px solid #cbd5e1;font-weight:700;">${esc(e.qualification || "-")}</td>
            <td style="padding:7px 8px;border:1px solid #cbd5e1;">${esc(e.boardOrUniversity || "-")}</td>
            <td style="padding:7px 8px;border:1px solid #cbd5e1;text-align:center;">${esc(e.year || "-")}</td>
            <td style="padding:7px 8px;border:1px solid #cbd5e1;text-align:center;font-weight:700;">${esc(e.percentage || "-")}</td>
          </tr>`
      )
      .join("");

    return `
      <table style="width:100%;border-collapse:collapse;font-size:12px;margin-top:6px;">
        <thead>
          <tr style="background:${borderStyle ? "#f1f5f9" : accent};color:${borderStyle ? "#0f172a" : "#ffffff"};">
            <th style="padding:7px 8px;border:1px solid #cbd5e1;text-align:left;">Qualification</th>
            <th style="padding:7px 8px;border:1px solid #cbd5e1;text-align:left;">Board / University</th>
            <th style="padding:7px 8px;border:1px solid #cbd5e1;text-align:center;width:72px;">Year</th>
            <th style="padding:7px 8px;border:1px solid #cbd5e1;text-align:center;width:84px;">Score</th>
          </tr>
        </thead>
        <tbody>${rows || `<tr><td colspan="4" style="padding:8px;border:1px solid #cbd5e1;text-align:center;color:#64748b;">Add your educational qualifications</td></tr>`}</tbody>
      </table>
    `;
  }

  function renderPersonalTable(r) {
    const items = [
      ["Father's Name", r.fatherName || "-"],
      ["Date of Birth", r.dateOfBirth || "-"],
      ["Gender", r.gender || "-"],
      ["Marital Status", r.maritalStatus || "-"],
      ["Languages Known", r.languagesKnown || "-"],
      ["Address", r.fullAddress || "-"]
    ];
    return `
      <table style="width:100%;border-collapse:collapse;font-size:12px;margin-top:6px;">
        <tbody>
          ${items
            .map(
              ([k, v]) => `
            <tr>
              <td style="padding:4px 8px 4px 0;width:155px;font-weight:700;color:#334155;vertical-align:top;">${esc(k)}</td>
              <td style="padding:4px 6px;width:14px;color:#64748b;vertical-align:top;">:</td>
              <td style="padding:4px 0;color:#0f172a;vertical-align:top;">${nl2br(v)}</td>
            </tr>`
            )
            .join("")}
        </tbody>
      </table>
    `;
  }

  function renderDeclarationFooter(r, accent) {
    return `
      <div style="margin-top:16px;padding-top:10px;border-top:1px solid #e2e8f0;">
        <div style="font-size:11px;font-weight:800;letter-spacing:0.06em;text-transform:uppercase;color:${accent};margin-bottom:4px;">Declaration</div>
        <p style="font-size:12px;color:#334155;margin:0 0 18px;">${nl2br(r.declaration || "")}</p>
        <div style="display:flex;justify-content:space-between;align-items:flex-end;font-size:12px;color:#0f172a;">
          <div>
            <div><strong>Place:</strong> ${esc(r.signaturePlace || "Talikoti")}</div>
            <div><strong>Date:</strong> ${esc(r.signatureDate || new Date().toLocaleDateString("en-IN"))}</div>
          </div>
          <div style="text-align:right;">
            <div style="margin-bottom:20px;color:#64748b;font-size:11px;">Signature</div>
            <div style="font-weight:800;border-top:1px solid #94a3b8;padding-top:4px;min-width:150px;">(${esc(r.fullName || "Applicant Name")})</div>
          </div>
        </div>
        <div style="margin-top:14px;text-align:center;font-size:9.5px;color:#94a3b8;border-top:1px dashed #e2e8f0;padding-top:6px;">
          Prepared at Basavashree Cyber Cafe, Talikoti • +91 88848 96371
        </div>
      </div>
    `;
  }

  function renderPhoto(photoDataUrl, shape, borderColor) {
    if (!photoDataUrl) return "";
    const radius = shape === "circle" ? "50%" : "8px";
    return `<img src="${photoDataUrl}" alt="Profile Photo" style="width:94px;height:110px;object-fit:cover;border-radius:${radius};border:2.5px solid ${borderColor};background:#f8fafc;flex-shrink:0;" />`;
  }

  function sectionHeading(title, accent, styleType) {
    if (styleType === "pill") {
      return `<div style="display:inline-block;background:${accent};color:#fff;font-size:11px;font-weight:800;letter-spacing:0.06em;text-transform:uppercase;padding:4px 10px;border-radius:4px;margin:14px 0 6px;">${esc(title)}</div>`;
    }
    if (styleType === "bar") {
      return `<div style="border-left:4px solid ${accent};background:#f8fafc;padding:5px 10px;font-size:11.5px;font-weight:800;letter-spacing:0.05em;text-transform:uppercase;color:${accent};margin:14px 0 6px;">${esc(title)}</div>`;
    }
    if (styleType === "mono") {
      return `<div style="border-bottom:2px solid #111827;padding-bottom:3px;font-size:11.5px;font-weight:800;letter-spacing:0.08em;text-transform:uppercase;color:#111827;margin:14px 0 6px;">${esc(title)}</div>`;
    }
    return `<div style="border-bottom:1.5px solid ${accent};padding-bottom:3px;font-size:11.5px;font-weight:800;letter-spacing:0.06em;text-transform:uppercase;color:${accent};margin:14px 0 6px;">${esc(title)}</div>`;
  }

  function renderResumeHtml(resume) {
    const templates = window.BASAVASHREE_DATA.resumeTemplates;
    const tpl = templates.find((t) => t.id === resume.selectedTemplate) || templates[0];
    const accent = tpl.accent;
    const skills = allSkills(resume);
    const name = resume.fullName || "Ramesh A. Hugar";
    const contactLine = [resume.mobileNumber, resume.emailId].filter(Boolean).join("  |  ") || "+91 88848 96371  |  applicant@gmail.com";

    // Two-column sidebar templates (#5 Creative Designer & IT, #8 Two-Column Left Sidebar)
    if (tpl.id === "creative_it" || tpl.id === "left_sidebar") {
      const sideBg = tpl.id === "creative_it" ? "#0F766E" : "#1E293B";
      const chipBg = tpl.id === "creative_it" ? "rgba(255,255,255,0.16)" : "rgba(255,255,255,0.12)";
      return `
        <div class="a4-sheet" style="display:grid;grid-template-columns:235px 1fr;min-height:980px;">
          <aside style="background:${sideBg};color:#ffffff;padding:24px 18px;display:flex;flex-direction:column;gap:14px;">
            <div style="text-align:center;">
              ${renderPhoto(resume.photoDataUrl, "circle", "#ffffff")}
              <div style="font-size:19px;font-weight:800;margin-top:10px;line-height:1.2;">${esc(name)}</div>
              <div style="font-size:11px;opacity:0.86;margin-top:4px;">${esc(resume.signaturePlace || "Talikoti, Karnataka")}</div>
            </div>
            <div style="border-top:1px solid rgba(255,255,255,0.22);padding-top:12px;">
              <div style="font-size:10.5px;font-weight:800;letter-spacing:0.08em;text-transform:uppercase;opacity:0.85;margin-bottom:6px;">Contact</div>
              <div style="font-size:11.5px;line-height:1.6;">
                <div>📞 ${esc(resume.mobileNumber || "-")}</div>
                <div style="word-break:break-all;">✉️ ${esc(resume.emailId || "-")}</div>
                <div style="margin-top:4px;">📍 ${nl2br(resume.fullAddress || "-")}</div>
              </div>
            </div>
            <div style="border-top:1px solid rgba(255,255,255,0.22);padding-top:12px;">
              <div style="font-size:10.5px;font-weight:800;letter-spacing:0.08em;text-transform:uppercase;opacity:0.85;margin-bottom:6px;">Personal Profile</div>
              <div style="font-size:11.5px;line-height:1.6;">
                <div><strong>Father:</strong> ${esc(resume.fatherName || "-")}</div>
                <div><strong>DOB:</strong> ${esc(resume.dateOfBirth || "-")}</div>
                <div><strong>Gender:</strong> ${esc(resume.gender || "-")}</div>
                <div><strong>Status:</strong> ${esc(resume.maritalStatus || "-")}</div>
                <div><strong>Languages:</strong> ${esc(resume.languagesKnown || "-")}</div>
              </div>
            </div>
            <div style="border-top:1px solid rgba(255,255,255,0.22);padding-top:12px;">
              <div style="font-size:10.5px;font-weight:800;letter-spacing:0.08em;text-transform:uppercase;opacity:0.85;margin-bottom:8px;">Skills</div>
              <div style="display:flex;flex-wrap:wrap;gap:6px;">
                ${skills.map((s) => `<span style="background:${chipBg};padding:4px 8px;border-radius:6px;font-size:11px;font-weight:600;">${esc(s)}</span>`).join("")}
              </div>
            </div>
          </aside>
          <main style="padding:26px 24px;color:#0f172a;">
            ${sectionHeading("Career Objective", accent, "bar")}
            <p style="font-size:12.5px;color:#334155;">${nl2br(resume.careerObjective || "")}</p>

            ${sectionHeading("Educational Qualifications", accent, "bar")}
            ${renderEducationTable(resume.educations, accent, false)}

            ${sectionHeading("Work Experience", accent, "bar")}
            <p style="font-size:12.5px;color:#334155;">${nl2br(resume.workExperience || "Fresher")}</p>

            ${resume.achievements ? `${sectionHeading("Achievements & Certifications", accent, "bar")}<p style="font-size:12.5px;color:#334155;">${nl2br(resume.achievements)}</p>` : ""}

            ${renderDeclarationFooter(resume, accent)}
          </main>
        </div>
      `;
    }

    // Header variations for the remaining 8 templates
    const isClassicBorder = tpl.id === "classic_govt";
    const isDarkHeader = ["modern_blue", "academic_teacher", "royal_gold_navy", "banking_pro"].includes(tpl.id);
    const isMono = tpl.id === "monochrome_print" || tpl.id === "minimal_corp";
    const headingStyle = tpl.id === "compact_fresher" ? "pill" : isMono ? "mono" : isDarkHeader ? "bar" : "line";
    const goldBorder = tpl.id === "royal_gold_navy" ? "#D97706" : accent;

    const headerHtml = isDarkHeader
      ? `
        <div style="background:${accent};color:#ffffff;padding:24px 28px;border-bottom:4px solid ${goldBorder};display:flex;justify-content:space-between;align-items:center;gap:16px;">
          <div>
            <div style="font-size:10px;letter-spacing:0.14em;text-transform:uppercase;opacity:0.85;margin-bottom:4px;">${tpl.id === "academic_teacher" ? "CURRICULUM VITAE • ACADEMIC PROFILE" : tpl.id === "banking_pro" ? "PROFESSIONAL RESUME • BANKING & OFFICE" : "CURRICULUM VITAE"}</div>
            <div style="font-size:24px;font-weight:800;line-height:1.18;">${esc(name)}</div>
            <div style="font-size:12px;opacity:0.92;margin-top:6px;">${esc(contactLine)}</div>
            <div style="font-size:11.5px;opacity:0.84;margin-top:3px;">${esc(resume.fullAddress || "")}</div>
          </div>
          ${renderPhoto(resume.photoDataUrl, "rect", "#ffffff")}
        </div>
      `
      : `
        <div style="padding:24px 28px 14px;border-bottom:${isMono ? "2.5px solid #111827" : `3px solid ${accent}`};display:flex;justify-content:space-between;align-items:center;gap:16px;">
          <div>
            ${isClassicBorder ? `<div style="font-size:11px;font-weight:800;letter-spacing:0.16em;color:${accent};margin-bottom:4px;">RESUME / BIO-DATA</div>` : ""}
            <div style="font-size:24px;font-weight:800;color:#0f172a;line-height:1.18;">${esc(name)}</div>
            <div style="font-size:12px;color:#334155;margin-top:5px;">${esc(contactLine)}</div>
            <div style="font-size:11.5px;color:#475569;margin-top:2px;">${esc(resume.fullAddress || "")}</div>
          </div>
          ${renderPhoto(resume.photoDataUrl, "rect", accent)}
        </div>
      `;

    const outerPadding = isClassicBorder ? "padding:14px;background:#ffffff;" : "";
    const innerBorder = isClassicBorder ? `border:2.5px double ${accent};border-radius:4px;` : "";

    return `
      <div class="a4-sheet" style="${outerPadding}">
        <div style="${innerBorder}min-height:${isClassicBorder ? "950px" : "980px"};">
          ${headerHtml}
          <div style="padding:18px 28px 26px;">
            ${sectionHeading("Career Objective", accent, headingStyle)}
            <p style="font-size:12.5px;color:#1e293b;">${nl2br(resume.careerObjective || "")}</p>

            ${sectionHeading("Educational Qualifications", accent, headingStyle)}
            ${renderEducationTable(resume.educations, accent, isMono)}

            ${sectionHeading("Computer & Technical Skills", accent, headingStyle)}
            <div style="display:flex;flex-wrap:wrap;gap:6px;margin-top:6px;">
              ${skills
                .map(
                  (s) =>
                    `<span style="background:${isMono ? "#f1f5f9" : "#eff6ff"};color:${isMono ? "#111827" : accent};border:1px solid ${isMono ? "#cbd5e1" : "#bfdbfe"};padding:4px 10px;border-radius:999px;font-size:11.5px;font-weight:700;">${esc(s)}</span>`
                )
                .join("")}
            </div>

            ${sectionHeading("Work Experience", accent, headingStyle)}
            <p style="font-size:12.5px;color:#1e293b;">${nl2br(resume.workExperience || "Fresher")}</p>

            ${
              resume.achievements
                ? `${sectionHeading("Achievements & Certifications", accent, headingStyle)}<p style="font-size:12.5px;color:#1e293b;">${nl2br(resume.achievements)}</p>`
                : ""
            }

            ${sectionHeading("Personal Details", accent, headingStyle)}
            ${renderPersonalTable(resume)}

            ${renderDeclarationFooter(resume, accent)}
          </div>
        </div>
      </div>
    `;
  }

  function renderShopQrPosterHtml() {
    const info = window.BASAVASHREE_DATA.businessInfo;
    const cfg = window.BASAVASHREE_DATA.selfPrintConfig;
    const qrUrl = `https://api.qrserver.com/v1/create-qr-code/?size=360x360&margin=10&data=${encodeURIComponent(cfg.portalUrl)}`;
    return `
      <div class="a4-sheet" style="display:flex;flex-direction:column;justify-content:space-between;background:#ffffff;">
        <div style="background:linear-gradient(135deg,#0F172A,#1E3A8A);color:#ffffff;padding:34px 28px;text-align:center;">
          <div style="display:inline-block;background:#059669;color:#ffffff;padding:6px 16px;border-radius:999px;font-size:13px;font-weight:800;letter-spacing:0.06em;">SCAN • UPLOAD • INSTANT PRINT</div>
          <h1 style="font-size:32px;font-weight:800;margin:14px 0 6px;color:#ffffff;">${esc(info.shopName.en)}</h1>
          <div style="font-size:18px;font-weight:700;color:#93C5FD;">${esc(info.shopName.kn)} • QR Self-Print Counter</div>
        </div>

        <div style="padding:28px 34px;text-align:center;flex:1;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:18px;">
          <div style="padding:18px;border:3px solid #2563EB;border-radius:24px;background:#ffffff;box-shadow:0 12px 30px rgba(15,23,42,0.12);">
            <img src="${qrUrl}" alt="Basavashree Cyber Cafe Self-Print QR" style="width:270px;height:270px;display:block;" />
          </div>
          <div style="background:#EFF6FF;border:1.5px solid #BFDBFE;border-radius:14px;padding:12px 22px;color:#1E3A8A;font-weight:800;font-size:15px;">
            ${esc(cfg.portalUrl)}
          </div>
          <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:12px;width:100%;max-width:600px;margin-top:6px;">
            <div style="background:#F8FAFC;border:1px solid #CBD5E1;border-radius:14px;padding:14px;">
              <div style="font-size:20px;font-weight:800;color:#2563EB;">1. Scan QR</div>
              <div style="font-size:12px;color:#475569;margin-top:4px;">Open camera or QR scanner on your phone</div>
            </div>
            <div style="background:#F8FAFC;border:1px solid #CBD5E1;border-radius:14px;padding:14px;">
              <div style="font-size:20px;font-weight:800;color:#2563EB;">2. Upload File</div>
              <div style="font-size:12px;color:#475569;margin-top:4px;">Send PDF, Photo or DOCX & pick B&W / Color</div>
            </div>
            <div style="background:#F8FAFC;border:1px solid #CBD5E1;border-radius:14px;padding:14px;">
              <div style="font-size:20px;font-weight:800;color:#059669;">3. Show Token</div>
              <div style="font-size:12px;color:#475569;margin-top:4px;">Collect crisp prints instantly at the desk</div>
            </div>
          </div>
          <div style="display:flex;gap:14px;flex-wrap:wrap;justify-content:center;font-size:14px;font-weight:800;color:#0F172A;margin-top:4px;">
            <span style="background:#ECFDF5;color:#047857;padding:7px 14px;border-radius:10px;">B&amp;W Print: ₹2 / page</span>
            <span style="background:#DBEAFE;color:#1E3A8A;padding:7px 14px;border-radius:10px;">Color Print: ₹10 / page</span>
            <span style="background:#FEF3C7;color:#B45309;padding:7px 14px;border-radius:10px;">A4 • Legal • 12×18 Glossy</span>
          </div>
        </div>

        <div style="background:#0F172A;color:#CBD5E1;padding:18px 28px;text-align:center;font-size:12.5px;">
          <div style="color:#FFFFFF;font-weight:800;font-size:14px;margin-bottom:4px;">${esc(info.shopName.en)} • Talikoti</div>
          <div>${esc(info.address.en)}</div>
          <div style="margin-top:4px;color:#60A5FA;font-weight:700;">WhatsApp / Call: ${esc(info.primaryPhoneDisplay)} • ${esc(info.timings.en)}</div>
        </div>
      </div>
    `;
  }

  window.BASAVASHREE_RENDERER = {
    esc,
    allSkills,
    renderResumeHtml,
    renderShopQrPosterHtml
  };
})();
