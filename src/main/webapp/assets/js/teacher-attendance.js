document.addEventListener("DOMContentLoaded", () => {
  const api = document.getElementById("attendancePage").dataset.api;
  const form = document.getElementById("attendanceForm"),
    assignment = document.getElementById("classSubject"),
    rows = document.getElementById("rosterRows"),
    rosterStatus = document.getElementById("rosterStatus"),
    status = document.getElementById("attendanceStatus"),
    save = document.getElementById("saveAttendance");
  const allPresent = document.createElement("button");
  allPresent.type = "button";
  allPresent.textContent = "Mark all present";
  allPresent.onclick = () => {
    for (const select of rows.querySelectorAll("select"))
      select.value = "PRESENT";
  };
  rosterStatus.after(allPresent);
  let generation = 0,
    loaded = "",
    busy = false;
  const date = new Date();
  document.getElementById("attendanceDate").value =
    `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
  async function read(path) {
    const r = await fetch(api + path, {
      credentials: "same-origin",
      cache: "no-store",
      headers: { Accept: "application/json" },
    });
    if (!r.ok || r.redirected)
      throw new Error("Unable to load data. Check your login or assignment.");
    const data = await r.json();
    if (!Array.isArray(data)) throw new Error("Unexpected response.");
    return data;
  }
  async function loadAssignments() {
    try {
      const data = await read("classes");
      assignment.replaceChildren(new Option("Select assignment", ""));
      for (const item of data)
        assignment.add(
          new Option(
            `${item.class_name} — ${item.subject_name} — ${item.term_name}`,
            String(item.class_subject_id),
          ),
        );
      rosterStatus.textContent = data.length
        ? "Choose an assignment."
        : "No assigned classes.";
    } catch (e) {
      assignment.replaceChildren(new Option("Assignments unavailable", ""));
      rosterStatus.textContent = e.message;
    }
  }
  async function loadRoster() {
    const token = ++generation;
    loaded = "";
    save.disabled = true;
    rows.replaceChildren();
    status.textContent = "";
    const id = assignment.value;
    if (!id) {
      rosterStatus.textContent = "Choose an assignment.";
      return;
    }
    rosterStatus.textContent = "Loading students...";
    try {
      const data = await read(
        "roster?classSubjectId=" + encodeURIComponent(id),
      );
      if (token !== generation) return;
      for (const student of data) {
        const tr = document.createElement("tr");
        for (const value of [student.roll_number, student.student_name]) {
          const td = document.createElement("td");
          td.textContent = value ?? "—";
          tr.append(td);
        }
        const td = document.createElement("td"),
          select = document.createElement("select");
        select.required = true;
        select.dataset.enrollment = String(student.enrollment_id);
        select.setAttribute(
          "aria-label",
          `Attendance for ${student.student_name}`,
        );
        select.add(new Option("Select status", ""));
        for (const value of ["PRESENT", "ABSENT", "LATE", "EXCUSED"])
          select.add(new Option(value, value));
        td.append(select);
        tr.append(td);
        rows.append(tr);
      }
      loaded = id;
      rosterStatus.textContent = data.length
        ? `${data.length} active student(s)`
        : "No active students enrolled.";
      save.disabled = !data.length;
    } catch (e) {
      if (token === generation) rosterStatus.textContent = e.message;
    }
  }
  assignment.addEventListener("change", loadRoster);
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (
      busy ||
      !loaded ||
      loaded !== assignment.value ||
      !form.reportValidity()
    )
      return;
    const marks = [...rows.querySelectorAll("select")];
    if (!marks.length || marks.some((m) => !m.value)) return;
    const body = new URLSearchParams(new FormData(form));
    for (const m of marks)
      body.append("attendance", `${m.dataset.enrollment}:${m.value}`);
    busy = true;
    save.disabled = true;
    assignment.disabled = true;
    status.textContent = "Saving attendance...";
    status.classList.remove("management-error");
    try {
      const r = await fetch(api + "attendance-sessions", {
        method: "POST",
        credentials: "same-origin",
        body,
        headers: { Accept: "application/json" },
      });
      if (r.redirected)
        throw new Error("Session expired. Please log in again.");
      if (!r.ok)
        throw new Error(
          r.status === 409
            ? "This attendance session already exists or conflicts with existing records."
            : r.status === 403
              ? "Request denied. Refresh and log in again."
              : r.status === 400
                ? "Invalid attendance details. Check the form."
                : "Attendance could not be saved. Check server logs.",
        );
      const data = await r.json();
      if (!data.saved) throw new Error("Save not confirmed.");
      status.textContent = `Attendance saved. Session ID: ${data.id}`;
      for (const m of marks) m.value = "";
      history();
    } catch (err) {
      status.classList.add("management-error");
      status.textContent = err.message;
    } finally {
      busy = false;
      assignment.disabled = false;
      save.disabled = false;
    }
  });
  const historyRows = document.getElementById("historyRows"),
    historyStatus = document.getElementById("historyStatus");
  async function history() {
    const id = assignment.value;
    historyRows.replaceChildren();
    if (!id) {
      historyStatus.textContent = "Select an assignment.";
      return;
    }
    try {
      const data = await read(
        "attendance-history?classSubjectId=" + encodeURIComponent(id),
      );
      if (id !== assignment.value) return;
      historyRows.replaceChildren();
      for (const row of data) {
        const tr = document.createElement("tr");
        for (const key of [
          "session_date",
          "session_number",
          "student_name",
          "roll_number",
          "attendance_status",
          "topic",
        ])
          tr.insertCell().textContent = row[key] ?? "—";
        historyRows.append(tr);
      }
      historyStatus.textContent = data.length
        ? `${data.length} records`
        : "No attendance records.";
    } catch (e) {
      historyStatus.textContent = e.message;
    }
  }
  assignment.addEventListener("change", history);
  document.getElementById("loadHistory").addEventListener("click", history);
  loadAssignments();
});
