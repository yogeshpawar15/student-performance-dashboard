(async () => {
  const el = (tag, t) => {
    const n = document.createElement(tag);
    if (t != null) n.textContent = t;
    return n;
  };
  const $ = (id) => document.getElementById(id),
    tools = $("tools"),
    note = $("notice"),
    summary = $("overview"),
    details = $("details");
  const attendance =
    new URLSearchParams(location.search).get("view") === "attendance";
  const button = (label, fn) => {
    const b = el("button", label);
    b.type = "button";
    b.onclick = fn;
    return b;
  };
  async function update(op, fields) {
    fields.csrfToken = document.querySelector("[name=csrfToken]").value;
    const r = await fetch("update/" + op, {
      method: "POST",
      body: new URLSearchParams(fields),
    });
    const result = await r.json();
    if (!result.updated) throw Error(result.error || "Update failed.");
  }
  if (location.pathname.endsWith("/settings")) {
    $("viewTitle").textContent = "Change password";
    note.textContent =
      "Use 8 or more characters, up to 72 UTF-8 bytes. Sign in again after saving.";
    const form = el("form");
    form.className = "spd-controls";
    for (const [name, text] of [
      ["currentPassword", "Current password"],
      ["newPassword", "New password"],
      ["repeat", "Confirm new password"],
    ]) {
      const label = el("label", text),
        input = el("input");
      input.type = "password";
      input.name = name;
      input.required = true;
      input.autocomplete =
        name === "currentPassword" ? "current-password" : "new-password";
      if (name !== "currentPassword") input.minLength = 8;
      label.append(input);
      form.append(label);
    }
    const save = el("button", "Save password");
    form.append(save);
    tools.append(form);
    form.onsubmit = async (e) => {
      e.preventDefault();
      const data = Object.fromEntries(new FormData(form));
      if (data.repeat !== data.newPassword) {
        note.textContent = "New passwords do not match.";
        return;
      }
      save.disabled = true;
      try {
        await update("password", data);
        location.replace("../login");
      } catch (e) {
        note.textContent =
          "Check your current password and the new password length.";
        save.disabled = false;
      }
    };
    return;
  }
  $("viewTitle").textContent = attendance
    ? "Attendance history"
    : "Published results";
  try {
    const r = await fetch(
      "api/progress" + (attendance ? "?view=attendance" : ""),
    );
    if (!r.ok) throw Error();
    const all = await r.json();
    if (!all.length) {
      note.textContent = "No records available.";
      return;
    }
    const columns = Object.keys(all[0]).filter((k) => !k.endsWith("_id"));
    let rows = all;
    tools.classList.add("spd-controls");
    function select(title, values) {
      const label = el("label", title),
        s = el("select");
      label.append(s);
      tools.append(label);
      for (const v of values) s.add(new Option(v || "All", v));
      s.onchange = render;
      return s;
    }
    const filters = {};
    for (const k of [
      "academic_year",
      "term_name",
      "class_name",
      "subject_name",
      attendance ? "attendance" : "assessment",
      "event_date",
    ]) {
      filters[k] = select(k.replaceAll("_", " "), [
        "",
        ...new Set(all.map((x) => x[k])),
      ]);
    }
    const search = el("input");
    search.placeholder = "Name or roll number";
    search.setAttribute("aria-label", search.placeholder);
    search.oninput = render;
    const grouping = select("Group by", [
      "student",
      "subject_name",
      "class_name",
      "event_date",
      ...(attendance ? [] : ["assessment"]),
    ]);
    const threshold = el("input");
    threshold.type = "number";
    threshold.min = 0;
    threshold.max = 100;
    threshold.value = attendance ? 75 : 40;
    threshold.oninput = render;
    const label = el("label", "Review below (%)");
    label.append(threshold);
    tools.append(
      search,
      label,
      button("Print", () => window.print()),
      button("Export CSV", () => {
        const quote = (v) => {
          let s = String(v ?? "");
          if (/^\s*[=+@-]/.test(s)) s = "'" + s;
          return '"' + s.replaceAll('"', '""') + '"';
        };
        const csv = [columns, ...rows.map((x) => columns.map((k) => x[k]))]
          .map((row) => row.map(quote).join(","))
          .join("\r\n");
        const a = el("a");
        a.download = attendance ? "attendance.csv" : "results.csv";
        a.href = URL.createObjectURL(
          new Blob([csv], { type: "text/csv;charset=utf-8" }),
        );
        a.click();
        setTimeout(() => URL.revokeObjectURL(a.href), 1000);
      }),
    );
    function render() {
      rows = all.filter(
        (x) =>
          Object.entries(filters).every(
            ([k, s]) => !s.value || String(x[k]) === s.value,
          ) &&
          [x.student, x.roll_number]
            .join(" ")
            .toLowerCase()
            .includes(search.value.toLowerCase()),
      );
      note.textContent =
        rows.length +
        " records · " +
        (attendance
          ? "Present and late count as attended. All scheduled sessions count."
          : "Mean of assessment percentages. Missing marks are excluded.") +
        " Review thresholds are adjustable guidance.";
      summary.replaceChildren();
      details.replaceChildren();
      const groups = new Map();
      for (const x of rows) {
        const key =
          grouping.value === "student"
            ? x.student + " · #" + x.enrollment_id
            : x[grouping.value];
        if (!groups.has(key)) groups.set(key, []);
        groups.get(key).push(x);
      }
      for (const [key, list] of groups) {
        const scores = attendance
          ? list.map((x) =>
              ["PRESENT", "LATE"].includes(x.attendance) ? 100 : 0,
            )
          : list
              .filter((x) => x.marks != null)
              .map((x) => (100 * x.marks) / x.max_marks);
        const mean = scores.length
          ? scores.reduce((a, b) => a + b, 0) / scores.length
          : null;
        const card = el("article");
        card.className = "dashboard-panel";
        card.append(
          el(
            "strong",
            key +
              " · " +
              (mean == null
                ? "No grades"
                : mean.toFixed(2) +
                  "%" +
                  (mean < Number(threshold.value) ? " · Review" : "")),
          ),
        );
        if (mean != null) {
          const bar = el("progress");
          bar.max = 100;
          bar.value = mean;
          bar.setAttribute("aria-label", String(key));
          card.append(bar);
        }
        if (attendance)
          card.append(
            el(
              "p",
              ["PRESENT", "LATE", "ABSENT", "EXCUSED", "MISSING"]
                .map(
                  (s) =>
                    s + " " + list.filter((x) => x.attendance === s).length,
                )
                .join(" · "),
            ),
          );
        else if (scores.length) {
          const m = list
            .filter((x) => x.marks != null)
            .map((x) => Number(x.marks));
          card.append(
            el(
              "p",
              "Raw marks · min " +
                Math.min(...m) +
                " · mean " +
                (m.reduce((a, b) => a + b, 0) / m.length).toFixed(2) +
                " · max " +
                Math.max(...m),
            ),
          );
        }
        summary.append(card);
      }
      const table = el("table");
      table.className = "timetable-table";
      const head = table.createTHead().insertRow();
      const canEdit = attendance && $("progress").dataset.role === "TEACHER";
      for (const k of [...columns, ...(canEdit ? ["action"] : [])])
        head.append(el("th", k.replaceAll("_", " ")));
      const body = table.createTBody();
      for (const x of rows) {
        const tr = body.insertRow();
        for (const k of columns) tr.insertCell().textContent = x[k] ?? "—";
        if (canEdit && x.attendance_record_id) {
          const cell = tr.insertCell(),
            s = el("select");
          s.setAttribute("aria-label", "Attendance for " + x.student);
          for (const v of ["PRESENT", "ABSENT", "LATE", "EXCUSED"])
            s.add(new Option(v, v));
          s.value = x.attendance;
          cell.append(
            s,
            button("Save", async () => {
              if (!confirm("Update attendance for " + x.student + "?")) return;
              try {
                await update("attendance", {
                  id: x.attendance_record_id,
                  attendanceStatus: s.value,
                });
                x.attendance = s.value;
                render();
              } catch (e) {
                note.textContent = e.message;
              }
            }),
          );
        }
      }
      details.append(table);
    }
    render();
  } catch (e) {
    note.textContent = "Could not load records. Refresh or sign in again.";
  }
})();
