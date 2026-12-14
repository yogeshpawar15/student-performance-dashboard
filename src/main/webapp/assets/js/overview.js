document.addEventListener("DOMContentLoaded", async () => {
  const root = document.querySelector("main"),
    role = location.pathname.split("/").at(-2);
  const el = (tag, text) => {
    const n = document.createElement(tag);
    if (text != null) n.textContent = text;
    return n;
  };
  const grid = el("section");
  grid.className = "dashboard-panels";
  root.append(grid);
  function card(title) {
    const panel = el("article");
    panel.className = "dashboard-panel";
    panel.append(el("h3", title));
    grid.append(panel);
    return panel;
  }
  async function get(path) {
    const r = await fetch("api/" + path);
    if (!r.ok) throw Error();
    return r.json();
  }
  async function metrics() {
    const panel = card("Academic performance");
    try {
      const [grades, attendance] = await Promise.all([
        get("progress"),
        get("progress?view=attendance"),
      ]);
      for (const [title, list] of [
        [
          "Published marks",
          grades
            .filter((x) => x.marks != null)
            .map((x) => (100 * x.marks) / x.max_marks),
        ],
        [
          "Attendance",
          attendance.map((x) =>
            ["PRESENT", "LATE"].includes(x.attendance) ? 100 : 0,
          ),
        ],
      ]) {
        if (!list.length) {
          panel.append(el("p", title + " · no data"));
          continue;
        }
        const value = list.reduce((a, b) => a + b, 0) / list.length;
        panel.append(el("p", title + " · " + value.toFixed(1) + "%"));
        const meter = el("progress");
        meter.max = 100;
        meter.value = value;
        meter.setAttribute("aria-label", title);
        panel.append(meter);
      }
      if (role === "admin") {
        const grouped = new Map();
        for (const x of attendance) {
          const g = grouped.get(x.class_name) || [0, 0];
          g[0] += Number(["PRESENT", "LATE"].includes(x.attendance));
          g[1]++;
          grouped.set(x.class_name, g);
        }
        for (const [name, [n, d]] of grouped)
          panel.append(
            el("p", name + " · " + ((100 * n) / d).toFixed(1) + "% attended"),
          );
      } else {
        const recent = card("Recent published results");
        for (const x of grades.slice(-5).reverse())
          recent.append(
            el(
              "p",
              [
                x.event_date,
                role === "teacher" ? x.student : x.subject_name,
                x.assessment,
                (x.marks ?? "—") + "/" + x.max_marks,
              ].join(" · "),
            ),
          );
        if (!grades.length) recent.append(el("p", "No published results yet."));
      }
    } catch {
      panel.append(el("p", "Summary unavailable."));
    }
  }
  async function lectures() {
    const panel = card("Upcoming lectures");
    try {
      let entries;
      if (role === "student") {
        const [profile] = await get("profile");
        document.querySelector(".dashboard-welcome h1").textContent =
          "Welcome, " + profile.full_name;
        document.querySelector(".dashboard-welcome p").textContent = [
          profile.admission_number,
          profile.class_name,
          profile.term_name,
          profile.academic_year,
        ]
          .filter(Boolean)
          .join(" · ");
        const terms = (await get("terms")).filter(
          (t) => t.enrollment_status === "ACTIVE",
        );
        entries = (
          await Promise.all(
            terms.map((t) => get("timetable?termId=" + t.academic_term_id)),
          )
        ).flat();
      } else entries = await get("timetable");
      const now = new Date(),
        upcoming = [];
      for (const x of entries) {
        const start = new Date(x.effective_from + "T" + x.start_time);
        const d = new Date(Math.max(start, now));
        d.setHours(...x.start_time.split(":").map(Number), 0);
        const day = [
          "SUNDAY",
          "MONDAY",
          "TUESDAY",
          "WEDNESDAY",
          "THURSDAY",
          "FRIDAY",
          "SATURDAY",
        ].indexOf(x.day_of_week);
        d.setDate(d.getDate() + ((day - d.getDay() + 7) % 7));
        if (d < now) d.setDate(d.getDate() + 7);
        if (!x.effective_to || d <= new Date(x.effective_to + "T23:59:59"))
          upcoming.push({ d, x });
      }
      for (const { d, x } of upcoming.sort((a, b) => a.d - b.d).slice(0, 4))
        panel.append(
          el(
            "p",
            [
              d.toLocaleDateString(),
              x.start_time.slice(0, 5),
              x.subject_name,
              x.room,
            ]
              .filter(Boolean)
              .join(" · "),
          ),
        );
      if (!upcoming.length) panel.append(el("p", "No upcoming lectures."));
    } catch {
      panel.append(el("p", "Schedule unavailable."));
    }
  }
  metrics();
  if (role !== "admin") lectures();
});
