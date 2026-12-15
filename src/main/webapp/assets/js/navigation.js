document.addEventListener("DOMContentLoaded", () => {
  const sidebar = document.getElementById("sidebar");
  const menuToggle = document.getElementById("menuToggle");
  const themeButton = document.getElementById("themeToggle");

  // 1. Open and close mobile sidebar
  function setSidebarOpen(isOpen) {
    if (!sidebar || !menuToggle) return;

    sidebar.classList.toggle("open", isOpen);
    menuToggle.setAttribute("aria-expanded", String(isOpen));
  }

  if (sidebar && menuToggle) {
    menuToggle.textContent="☰";
    menuToggle.setAttribute("aria-label","Toggle navigation");
    // Menu button click
    menuToggle.addEventListener("click", () => {
      const isOpen = sidebar.classList.contains("open");
      setSidebarOpen(!isOpen);
    });

    // Click outside sidebar to close
    document.addEventListener("click", (event) => {
      if (
        sidebar.classList.contains("open") &&
        !sidebar.contains(event.target) &&
        !menuToggle.contains(event.target)
      ) {
        setSidebarOpen(false);
      }
    });

    // Escape key to close
    document.addEventListener("keydown", (event) => {
      if (event.key === "Escape") {
        setSidebarOpen(false);
      }
    });

    // Reset mobile sidebar when resizing to desktop
    window.addEventListener("resize", () => {
      if (window.innerWidth > 768) {
        setSidebarOpen(false);
      }
    });
  }

  // 2. Restore saved dark mode
  try {
    if (localStorage.getItem("spd-theme") === "dark") {
      document.body.classList.add("dark-mode");
    }
  } catch (error) {
    console.warn("Theme preference unavailable.");
  }

  // Explicit theme choices, retaining the existing saved preference.
  if (themeButton) {
    const group = document.createElement("div");
    group.className = "theme-choice";
    group.setAttribute("role", "group");
    group.setAttribute("aria-label", "Appearance");
    const choices = ["light", "dark"].map((mode) => {
      const button = document.createElement("button");
      button.type = "button";
      button.textContent = mode === "light" ? "Light" : "Dark";
      button.addEventListener("click", () => {
        document.body.classList.toggle("dark-mode", mode === "dark");
        sync();
        try {
          localStorage.setItem("spd-theme", mode);
        } catch (_) {}
      });
      group.append(button);
      return button;
    });
    function sync() {
      const dark = document.body.classList.contains("dark-mode");
      choices.forEach((button, i) =>
        button.setAttribute("aria-pressed", String(i === Number(dark))),
      );
    }
    themeButton.replaceWith(group);
    sync();
  }
  const date=document.querySelector(".campus-date");
  if(date) date.textContent=new Intl.DateTimeFormat("en-GB",{weekday:"long",day:"numeric",month:"long",year:"numeric"}).format(new Date());
  document.querySelectorAll(".stat-card").forEach(card=>{
    if(!card.querySelector(".stat-icon")){
      const badge=document.createElement("span");
      badge.className="stat-icon";
      card.prepend(badge);
    }
  });
  const paths = {
    dashboard:
      '<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>',
    calendar:
      '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4m10-4v4M3 10h18"/>',
    people:
      '<circle cx="9" cy="8" r="3"/><path d="M3 20v-2a6 6 0 0 1 12 0v2M16 5a3 3 0 0 1 0 6m2 3a5 5 0 0 1 3 4v2"/>',
    report: '<path d="M4 3h12l4 4v14H4zM15 3v5h5M8 12h8m-8 4h8"/>',
    check:
      '<rect x="4" y="4" width="16" height="17" rx="2"/><path d="m8 12 3 3 5-6"/>',
    book: '<path d="M3 4h7a3 3 0 0 1 2 2 3 3 0 0 1 2-2h7v15h-7l-2 2-2-2H3zM12 6v15"/>',
    request: '<path d="M3 4h18v13H9l-5 4v-4H3zM7 8h10M7 12h7"/>',
    chart: '<path d="M4 3v17h17M8 16v-5m5 5V7m5 9V4"/>',
  };
  function icon(kind) {
    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("aria-hidden", "true");
    svg.setAttribute("class", "portal-icon");
    svg.innerHTML = paths[kind] || paths.report;
    return svg;
  }
  function kindFor(text) {
    text = text.toLowerCase();
    if (text.includes("dashboard")) return "dashboard";
    if (/timetable|term/.test(text)) return "calendar";
    if (/student|teacher|enrollment|profile/.test(text)) return "people";
    if (/attendance/.test(text)) return "check";
    if (/correction|request/.test(text)) return "request";
    if (/result|mark|report/.test(text)) return "chart";
    if (/class|subject|assessment/.test(text)) return "book";
    return "report";
  }
  document
    .querySelectorAll(".sidebar a.nav-item")
    .forEach((link) => link.prepend(icon(kindFor(link.textContent))));
  document.querySelectorAll(".stat-card .stat-icon").forEach((el) => {
    el.replaceChildren(
      icon(
        kindFor(
          el.closest(".stat-card").querySelector("h3")?.textContent || "",
        ),
      ),
    );
  });
  document.querySelectorAll(".academic-link").forEach(link=>{
    link.closest("article")?.prepend(icon(kindFor(link.textContent)));
  });
  // Account menu reuses the existing secure logout form, never changes its token.
  const actions = document.querySelector(".topbar-actions");
  const logout = actions?.querySelector('form[action$="/logout"]');
  if (actions && logout) {
    const menu = document.createElement("details");
    menu.className = "account-menu";
    const summary = document.createElement("summary");
    summary.textContent = "Account";
    summary.prepend(icon("people"));
    const panel = document.createElement("div");
    panel.className = "account-menu-panel";
    menu.append(summary, panel);
    logout.before(menu);
    panel.append(logout);
    document.addEventListener("click", (e) => {
      if (!menu.contains(e.target)) menu.open = false;
    });
    menu.addEventListener("keydown", (e) => {
      if (e.key === "Escape") {
        menu.open = false;
        summary.focus();
      }
    });
  }

  // 4. Highlight real navigation links only
  function highlightNavigation() {
    document.querySelectorAll(".sidebar a[href]").forEach((link) => {
      const href = link.getAttribute("href");

      if (!href || href === "#" || href.startsWith("#")) {
        return;
      }

      const target = new URL(link.href);

      if (
        target.origin === window.location.origin &&
        target.pathname === window.location.pathname &&
        target.search === window.location.search &&
        target.hash === window.location.hash
      ) {
        link.classList.add("active");
        link.setAttribute("aria-current", "page");
      } else {
        link.classList.remove("active");
        link.removeAttribute("aria-current");
      }
    });
  }
  highlightNavigation();
  window.addEventListener("hashchange", highlightNavigation);
});
