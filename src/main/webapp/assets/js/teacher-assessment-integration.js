document.addEventListener("DOMContentLoaded", async () => {
  const $ = (id) => document.getElementById(id),
    page = $("assessmentPage") || $("marksPage");
  if (!page) return;
  const cls = $("classSubject"),
    creating = !!$("assessmentForm"),
    status = creating ? $("assessmentStatus") : $("selectionStatus");
  let classes = [],
    assessments = [],
    selected = null,
    entries = [],
    busy = false,
    generation = 0;
  async function api(path, params) {
    const r = await fetch(page.dataset.api + path, {
      credentials: "same-origin",
      cache: "no-store",
      headers: { Accept: "application/json" },
      ...(params ? { method: "POST", body: params } : {}),
    });
    if (r.redirected) throw Error("Session expired. Please log in again.");
    if (!r.ok)
      throw Error(
        `Request failed (HTTP ${r.status}). Check data or contact administrator.`,
      );
    if (!r.headers.get("content-type")?.includes("application/json"))
      throw Error("Unexpected server response.");
    return r.json();
  }
  const label = (c) => [c.class_name, c.subject_name, c.term_name].join(" / ");
  function option(select, value, text) {
    select.add(new Option(text, value));
  }
  function cell(row, value) {
    const td = row.insertCell();
    td.textContent = value ?? "—";
    return td;
  }
  function empty(body, n, msg) {
    body.replaceChildren();
    cell(body.insertRow(), msg).colSpan = n;
  }
  async function list() {
    const data = await api(
      "assessments" +
        (creating ? "" : "?classSubjectId=" + encodeURIComponent(cls.value)),
    );
    if (!Array.isArray(data)) throw Error("Invalid assessment list.");
    return data;
  }
  async function renderAssessments() {
    const body = $("assessmentRows");
    empty(body, 6, "Loading assessments...");
    try {
      const data = await list();
      body.replaceChildren();
      for (const a of data) {
        const r = body.insertRow();
        const c = classes.find(
          (c) => String(c.class_subject_id) === String(a.classSubjectId),
        );
        [
          a.assessmentName,
          c ? label(c) : a.classSubjectId,
          a.assessmentType,
          a.maxMarks,
          a.assessmentDate,
          a.status,
        ].forEach((v) => cell(r, v));
      }
      if (!data.length) empty(body, 6, "No assessments yet.");
    } catch (e) {
      empty(body, 6, e.message);
    }
  }
  function resetRows() {
    entries = [];
    $("saveMarks").disabled = true;
    $("publishAssessment").disabled = true;
    empty($("studentMarksRows"), 6, "Select an assessment to load students.");
  }
  if (creating) {
    $("assessmentForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      if (busy) return;
      busy = true;
      $("saveAssessment").disabled = true;
      try {
        await api("assessments", new URLSearchParams(new FormData(e.target)));
        e.target.reset();
        status.textContent = "Assessment created.";
        await renderAssessments();
        location.reload();
      } catch (err) {
        status.textContent = err.message;
      } finally {
        busy = false;
        $("saveAssessment").disabled = !classes.length;
      }
    });
  } else {
    const select = $("assessmentId");
    cls.addEventListener("change", async () => {
      const token = ++generation;
      select.replaceChildren(new Option("Select assessment", ""));
      select.disabled = true;
      selected = null;
      $("maximumMarks").value = "";
      $("loadStudents").disabled = true;
      resetRows();
      if (!cls.value) return;
      status.textContent = "Loading assessments...";
      try {
        const data = await list();
        if (token !== generation) return;
        assessments = data;
        for (const a of data)
          option(select, a.assessmentId, `${a.assessmentName} (${a.status})`);
        select.disabled = !data.length;
        status.textContent = data.length
          ? "Select assessment."
          : "No assessments for this subject.";
      } catch (e) {
        if (token === generation) status.textContent = e.message;
      }
    });
    select.addEventListener("change", () => {
      generation++;
      selected = assessments.find(
        (a) => String(a.assessmentId) === select.value,
      );
      $("maximumMarks").value = selected?.maxMarks ?? "";
      $("loadStudents").disabled = !selected;
      resetRows();
    });
    async function load() {
      if (!selected) return;
      const token = ++generation,
        a = selected;
      resetRows();
      $("loadStudents").disabled = true;
      try {
        const data = await api(
          "gradebook?assessmentId=" + encodeURIComponent(a.assessmentId),
        );
        if (token !== generation) return;
        const body = $("studentMarksRows");
        body.replaceChildren();
        for (const item of data) {
          const r = body.insertRow();
          [item.rollNumber, item.studentName, item.maxMarks].forEach((v) =>
            cell(r, v),
          );
          const mark = document.createElement("input");
          mark.type = "number";
          mark.min = "0";
          mark.max = String(item.maxMarks);
          mark.step = "0.01";
          mark.value = item.marks ?? "";
          mark.disabled = a.status !== "DRAFT";
          cell(r, "").append(mark);
          const remarks = document.createElement("input");
          remarks.maxLength = 255;
          remarks.value = item.remarks ?? "";
          remarks.disabled = mark.disabled;
          cell(r, "").append(remarks);
          mark.addEventListener("input", () => {
            $("publishAssessment").disabled = true;
          });
          remarks.addEventListener("input", () => {
            $("publishAssessment").disabled = true;
          });
          const state = cell(r, item.marks == null ? "Missing" : "Saved");
          entries.push({ item, mark, remarks, state });
        }
        if (!data.length) empty(body, 6, "No eligible students.");
        $("saveMarks").disabled = a.status !== "DRAFT" || !entries.length;
        $("publishAssessment").disabled =
          a.status !== "DRAFT" ||
          !entries.length ||
          data.some((x) => x.marks == null);
        $("marksStatus").textContent =
          a.status === "DRAFT" ? "Draft assessment." : "Published — read only.";
      } catch (e) {
        if (token === generation) $("marksStatus").textContent = e.message;
      } finally {
        if (token === generation) $("loadStudents").disabled = false;
      }
    }
    $("loadStudents").addEventListener("click", load);
    function lock(on) {
      busy = on;
      cls.disabled = on;
      select.disabled = on;
      $("loadStudents").disabled = on;
      $("saveMarks").disabled = on;
      $("publishAssessment").disabled = true;
      for (const e of entries) {
        e.mark.disabled = on;
        e.remarks.disabled = on;
      }
    }
    $("marksForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      if (busy || selected?.status !== "DRAFT" || !entries.length) return;
      if (entries.some((x) => !x.mark.checkValidity())) return;
      const csrf = e.target.elements.csrfToken.value;
      let saved = 0;
      lock(true);
      try {
        for (const x of entries) {
          await api(
            "marks",
            new URLSearchParams({
              csrfToken: csrf,
              assessmentId: selected.assessmentId,
              enrollmentId: x.item.enrollmentId,
              marks: x.mark.value,
              remarks: x.remarks.value,
            }),
          );
          saved++;
          x.state.textContent = x.mark.value === "" ? "Missing" : "Saved";
        }
        await load();
        $("marksStatus").textContent = `${saved} marks saved.`;
      } catch (err) {
        $("marksStatus").textContent =
          `${saved} of ${entries.length} rows saved. ${err.message} Retry or reload to verify.`;
      } finally {
        busy = false;
        cls.disabled = false;
        select.disabled = false;
        $("loadStudents").disabled = false;
        $("saveMarks").disabled = false;
        for (const x of entries) {
          x.mark.disabled = false;
          x.remarks.disabled = false;
        }
      }
    });
    $("publishAssessment").addEventListener("click", async () => {
      if (
        busy ||
        selected?.status !== "DRAFT" ||
        !confirm(
          "Publish saved marks? Published assessments cannot be edited here.",
        )
      )
        return;
      lock(true);
      try {
        await api(
          "publish-assessment",
          new URLSearchParams({
            csrfToken: $("marksForm").elements.csrfToken.value,
            assessmentId: selected.assessmentId,
          }),
        );
        selected.status = "PUBLISHED";
        select.selectedOptions[0].textContent =
          selected.assessmentName + " (PUBLISHED)";
        await load();
        $("marksStatus").textContent = "Assessment published.";
      } catch (e) {
        await load();
        $("marksStatus").textContent = e.message;
      } finally {
        busy = false;
        cls.disabled = false;
        select.disabled = false;
        $("loadStudents").disabled = false;
      }
    });
  }
  try {
    classes = await api("classes");
    for (const c of classes) option(cls, c.class_subject_id, label(c));
    status.textContent = classes.length
      ? "Select assigned subject."
      : "No assigned subjects.";
    if (creating) {
      $("saveAssessment").disabled = !classes.length;
      await renderAssessments();
    }
  } catch (e) {
    status.textContent = e.message;
  }
});
