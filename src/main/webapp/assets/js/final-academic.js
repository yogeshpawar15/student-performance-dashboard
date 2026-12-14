document.addEventListener("DOMContentLoaded", async () => {
  const p = document.getElementById("academicPage");
  if (!p) return;
  const status = document.getElementById("academicStatus"),
    term = document.getElementById("academicTerm");
  const get = async (path) => {
    const r = await fetch(p.dataset.base + path, {
      credentials: "same-origin",
      cache: "no-store",
    });
    if (
      !r.ok ||
      r.redirected ||
      !r.headers.get("content-type")?.includes("application/json")
    )
      throw Error("Unable to load data (HTTP " + r.status + ").");
    return r.json();
  };
  function table(host, rows, cols) {
    host.replaceChildren();
    if (!rows.length) {
      host.textContent = "No records available.";
      return;
    }
    const t = document.createElement("table");
    t.className = "timetable-table";
    const h = t.createTHead().insertRow();
    for (const [label] of cols) {
      const th = document.createElement("th");
      th.textContent = label;
      h.append(th);
    }
    const b = t.createTBody();
    for (const item of rows) {
      const tr = b.insertRow();
      for (const [, key] of cols)
        tr.insertCell().textContent =
          (typeof key === "function" ? key(item) : item[key]) ?? "—";
    }
    host.classList.add("timetable-wrapper");
    host.append(t);
    if (p.dataset.kind.endsWith("timetable")) {
      const filter = document.createElement("input");
      filter.type = "search";
      filter.placeholder = "Filter day, subject or room";
      filter.setAttribute("aria-label", filter.placeholder);
      filter.oninput = () => {
        for (const tr of b.rows)
          tr.hidden = !tr.textContent
            .toLowerCase()
            .includes(filter.value.toLowerCase());
      };
      host.prepend(filter);
    }
  }
  const subjectCols = [
    ["Subject", "subject_name"],
    ["Total", "totalSessions"],
    ["Attended", "attended"],
    ["Absent", "absent"],
    ["Excused", "excused"],
    ["Attendance %", "attendancePercent"],
  ];
  const marksCols = [
    ["Subject", "subjectName"],
    ["Assessment", "assessment"],
    ["Type", "type"],
    ["Date", "date"],
    ["Marks", "marks"],
    ["Maximum", "maxMarks"],
    ["Remarks", "remarks"],
  ];
  const panels = [...p.querySelectorAll(".dashboard-panels .empty-state")],
    values = [...p.querySelectorAll(".stat-value")];
  let seq = 0;
  async function load() {
    const n = ++seq;
    status.textContent = "Loading…";
    if (term && !term.value) {
      status.textContent = "No enrolled academic term.";
      return;
    }
    try {
      const kind = p.dataset.kind,
        api = "/student/api/",
        q = "?termId=" + encodeURIComponent(term?.value || "");
      if (kind.endsWith("timetable")) {
        const rows = await get(
          kind.startsWith("teacher")
            ? "/teacher/api/timetable"
            : api + "timetable" + q,
        );
        if (n !== seq) return;
        table(p.querySelector(".timetable-wrapper"), rows, [
          ["Day", "day_of_week"],
          ["Time", (r) => r.start_time + " – " + r.end_time],
          ["Subject", "subject_name"],
          [
            kind.startsWith("teacher") ? "Class" : "Teacher",
            kind.startsWith("teacher") ? "class_name" : "teacher_name",
          ],
          ["Room", "room"],
          ["Effective from", "effective_from"],
          ["Effective to", "effective_to"],
        ]);
      } else {
        const [summary, subjects, detail] = await Promise.all([
          get(api + "reports/attendance" + q),
          get(api + "reports/attendance/subjects" + q),
          get(
            api +
              (kind.endsWith("attendance")
                ? "reports/attendance/history"
                : "reports/marks") +
              q,
          ),
        ]);
        if (n !== seq) return;
        if (kind.endsWith("attendance")) {
          [
            summary.totalSessions ? summary.attendancePercent + "%" : "N/A",
            summary.attended,
            summary.totalSessions,
            subjects.reduce((a, r) => a + Number(r.absent || 0), 0),
          ].forEach((v, i) => (values[i].textContent = v));
          table(panels[0], subjects, subjectCols);
          table(panels[1], detail, [
            ["Date", "session_date"],
            ["Subject", "subject_name"],
            ["Session", "session_number"],
            ["Status", "attendance_status"],
            ["Remarks", "remarks"],
          ]);
        } else {
          const graded = detail.filter(
              (r) => r.marks != null && Number(r.maxMarks) > 0,
            ),
            avg = graded.length
              ? graded.reduce(
                  (a, r) => a + (100 * Number(r.marks)) / Number(r.maxMarks),
                  0,
                ) / graded.length
              : null;
          [
            summary.totalSessions ? summary.attendancePercent + "%" : "N/A",
            avg == null ? "—" : avg.toFixed(2) + "%",
            new Set(graded.map((r) => r.subjectCode)).size,
            avg == null ? "—" : avg.toFixed(2) + "%",
          ].forEach((v, i) => (values[i].textContent = v));
          table(panels[0], subjects, subjectCols);
          table(panels[1], detail, marksCols);
          const grouped = new Map();
          for (const r of graded) {
            const k = r.subjectCode || r.subjectName;
            const v = grouped.get(k) || {
              subject: r.subjectName,
              count: 0,
              sum: 0,
            };
            v.count++;
            v.sum += (100 * Number(r.marks)) / Number(r.maxMarks);
            grouped.set(k, v);
          }
          table(
            panels[2],
            [...grouped.values()].map((v) => ({
              ...v,
              average: (v.sum / v.count).toFixed(2) + "%",
            })),
            [
              ["Subject", "subject"],
              ["Assessments", "count"],
              ["Mean percentage", "average"],
            ],
          );
          panels[3].textContent =
            "Overall performance is the mean percentage of graded published assessments.";
        }
      }
      status.textContent = "Data loaded.";
    } catch (e) {
      if (n === seq) {
        status.textContent = e.message;
        values.forEach((v) => (v.textContent = "—"));
        panels.forEach((v) => (v.textContent = "Data unavailable."));
        const t = p.querySelector(".timetable-wrapper");
        if (t && p.dataset.kind.endsWith("timetable"))
          t.textContent = "Data unavailable.";
      }
    }
  }
  try {
    if (term) {
      const terms = await get("/student/api/terms");
      term.replaceChildren(
        ...terms.map(
          (r) =>
            new Option(
              r.term_name + " — " + r.academic_year,
              r.academic_term_id,
            ),
        ),
      );
      term.addEventListener("change", load);
    }
    await load();
  } catch (e) {
    status.textContent = e.message;
  }
});
