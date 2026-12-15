document.addEventListener("DOMContentLoaded", async () => {
  const p = document.getElementById("studentCorrectionPage");
  if (!p) return;
  const $ = (id) => document.getElementById(id),
    form = $("correctionRequestForm"),
    en = $("enrollment"),
    type = $("correctionType"),
    record = $("record"),
    value = $("requestedValue"),
    msg = $("correctionFormMessage"),
    history = $("correctionHistory"),
    button = form.querySelector("button");
  let enrollments = [],
    records = [],
    seq = 0,
    busy = false;
  async function req(path, body) {
    const r = await fetch(p.dataset.base + path, {
      credentials: "same-origin",
      cache: "no-store",
      ...(body ? { method: "POST", body } : {}),
    });
    if (
      !r.ok ||
      r.redirected ||
      !r.headers.get("content-type")?.includes("application/json")
    )
      throw Error(
        "Request failed (HTTP " +
          r.status +
          "). Check values or sign in again.",
      );
    return r.json();
  }
  async function loadHistory() {
    try {
      const rows = await req("/student/api/correction-requests");
      history.replaceChildren();
      if (!rows.length) {
        history.textContent = "No correction requests yet.";
        return;
      }
      const t = document.createElement("table");
      t.className = "timetable-table";
      const ui = requestDisplay;
      const h = t.createTHead().insertRow();
      for (const title of ["Request ID", "Type", "Before review", "Requested", "Reason", "Status", "Submitted", "Comment"]) {
        const th = document.createElement("th");
        th.textContent = title;
        h.append(th);
      }
      const b = t.createTBody();
      for (const r of rows) {
        const tr = b.insertRow();
        ui.line(tr.insertCell(),ui.id(r.correction_request_id),"id");
        tr.insertCell().textContent = ui.label(r.request_type);
        tr.insertCell().textContent = r.request_type === "PROFILE" || r.status === "PENDING"
          ? "—" : ui.value(r,r.previous_value);
        tr.insertCell().textContent = ui.value(r,r.requested_value);
        tr.insertCell().textContent = r.reason;
        const statusCell = tr.insertCell();
        ui.badge(statusCell,r.status);
        if (r.reviewed_at) ui.line(statusCell,ui.date(r.reviewed_at));
        tr.insertCell().textContent = ui.date(r.submitted_at);
        tr.insertCell().textContent = r.reviewer_comment || "—";
      }
      history.className = "timetable-wrapper";
      history.append(t);
    } catch (e) {
      history.textContent = e.message;
    }
  }
  async function choices() {
    const n = ++seq;
    button.disabled = true;
    record.replaceChildren();
    records = [];
    const profile = type.value === "PROFILE";
    $("recordGroup").hidden = profile;
    record.disabled = profile;
    record.required = !profile;
    value.placeholder =
      type.value === "ATTENDANCE"
        ? "PRESENT, ABSENT, LATE or EXCUSED"
        : type.value === "MARKS"
          ? "Correct marks"
          : "Correct profile information";
    const e = enrollments.find((r) => String(r.enrollment_id) === en.value);
    if (!e) return;
    if (profile) {
      button.disabled = busy;
      return;
    }
    try {
      const attendance = type.value === "ATTENDANCE";
      const rows = await req(
        "/student/api/reports/" +
          (attendance ? "attendance/history" : "marks") +
          "?termId=" +
          encodeURIComponent(e.academic_term_id),
      );
      if (n !== seq) return;
      const key = attendance ? "attendance_record_id" : "assessment_mark_id";
      records = rows.filter(
        (r) => r[key] != null && String(r.enrollment_id) === en.value,
      );
      record.append(
        ...records.map(
          (r) =>
            new Option(
              attendance
                ? `${r.subject_name} — ${r.session_date} — ${r.attendance_status}`
                : `${r.subjectName} — ${r.assessment} — ${r.marks ?? "—"}/${r.maxMarks}`,
              r[key],
            ),
        ),
      );
      button.disabled = busy || !records.length;
      msg.textContent = records.length
        ? ""
        : "No eligible records for this enrollment.";
    } catch (e) {
      if (n === seq) msg.textContent = e.message;
    }
  }
  en.onchange = type.onchange = () => {
    msg.textContent = "";
    choices();
  };
  form.onsubmit = async (e) => {
    e.preventDefault();
    if (busy || button.disabled) return;
    const body = new URLSearchParams(new FormData(form));
    if (type.value === "ATTENDANCE") {
      const v = value.value.trim().toUpperCase();
      if (!["PRESENT", "ABSENT", "LATE", "EXCUSED"].includes(v)) {
        msg.textContent = "Enter a valid attendance status.";
        return;
      }
      body.set("requestedValue", v);
    }
    if (type.value === "MARKS") {
      const r = records.find(
          (x) => String(x.assessment_mark_id) === record.value,
        ),
        v = Number(value.value);
      if (
        !r ||
        !value.value.trim() ||
        !Number.isFinite(v) ||
        v < 0 ||
        v > Number(r.maxMarks)
      ) {
        msg.textContent = "Enter marks within the assessment maximum.";
        return;
      }
    }
    busy = true;
    button.disabled = true;
    en.disabled = type.disabled = record.disabled = true;
    try {
      const result = await req("/student/api/correction-requests", body);
      if (result.status !== "PENDING") throw Error("Submission not confirmed.");
      msg.textContent = requestDisplay.id(result.id) + " submitted.";
      value.value = $("reason").value = "";
      await loadHistory();
    } catch (e) {
      msg.textContent = e.message;
    } finally {
      busy = false;
      en.disabled = type.disabled = false;
      const notice = msg.textContent;
      await choices();
      msg.textContent = notice;
    }
  };
  await loadHistory();
  try {
    enrollments = await req("/student/api/enrollments");
    en.append(
      ...enrollments.map(
        (r) =>
          new Option(
            r.class_name + " — " + r.term_name + " — " + r.roll_number,
            r.enrollment_id,
          ),
      ),
    );
    await choices();
  } catch (e) {
    msg.textContent = e.message;
  }
});
