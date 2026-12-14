"use strict";
// Field definitions follow AdminAcademicApiServlet and AcademicReadDAO.
const field = (
  name,
  label,
  column,
  type = "text",
  required = true,
  extra = {},
) => ({ name, label, column, type, required, ...extra });
const text = (n, l, c, max, required = true) =>
  field(n, l, c, "text", required, { max });
const ref = (n, l, c, resource, id, labels) =>
  field(n, l, c, "select", true, { resource, id, labels });
const student = ref(
  "studentId",
  "Student",
  "student_id",
  "students",
  "student_id",
  ["full_name", "admission_number"],
);
const cls = ref("classId", "Class", "class_id", "classes", "class_id", [
  "class_name",
  "class_code",
]);
const term = ref(
  "academicTermId",
  "Academic term",
  "academic_term_id",
  "terms",
  "academic_term_id",
  ["term_name", "academic_year"],
);
const account = [
  text("username", "Username", "username", 50),
  field("password", "Password", null, "password", true, {
    min: 8,
    createOnly: true,
  }),
  text("fullName", "Full name", "full_name", 100),
  field("email", "Email", "email", "email", false, { max: 100 }),
];
account[0].createOnly = true;
const config = {
  students: {
    title: "Students",
    id: "student_id",
    edit: true,
    fields: [
      ...account,
      text("admissionNumber", "Admission number", "admission_number", 30),
      field("dateOfBirth", "Date of birth", "date_of_birth", "date", false),
      text("phone", "Phone", "phone", 15, false),
    ],
  },
  teachers: {
    title: "Teachers",
    id: "teacher_id",
    edit: true,
    fields: [
      ...account,
      text("employeeNumber", "Employee number", "employee_number", 30),
      text("phone", "Phone", "phone", 15, false),
      text("designation", "Designation", "designation", 100, false),
    ],
  },
  classes: {
    title: "Classes",
    id: "class_id",
    edit: true,
    fields: [
      text("classCode", "Class code", "class_code", 30),
      text("className", "Class name", "class_name", 100),
      text("programName", "Program", "program_name", 100),
      field("yearLevel", "Year level", "year_level", "number", true, {
        min: 1,
        max: 10,
        step: 1,
      }),
      text("section", "Section", "section", 20, false),
    ],
  },
  subjects: {
    title: "Subjects",
    id: "subject_id",
    edit: true,
    fields: [
      text("subjectCode", "Subject code", "subject_code", 30),
      text("subjectName", "Subject name", "subject_name", 100),
      field("credits", "Credits", "credits", "number", true, {
        min: 0,
        max: 999.9,
        step: 0.1,
      }),
    ],
  },
  terms: {
    title: "Academic Terms",
    id: "academic_term_id",
    edit: true,
    fields: [
      text("termName", "Term name", "term_name", 50),
      text("academicYear", "Academic year", "academic_year", 20),
      field("startDate", "Start date", "start_date", "date"),
      field("endDate", "End date", "end_date", "date"),
      field("status", "Status", "status", "select", true, {
        options: ["UPCOMING", "ACTIVE", "COMPLETED"],
      }),
    ],
  },
  enrollments: {
    title: "Enrollments",
    id: "enrollment_id",
    fields: [
      student,
      cls,
      term,
      text("rollNumber", "Roll number", "roll_number", 30, false),
      field("enrollmentDate", "Enrollment date", "enrollment_date", "date"),
    ],
    columns: [
      "enrollment_id",
      "student_name",
      "class_name",
      "term_name",
      "roll_number",
      "enrollment_date",
      "status",
    ],
  },
  "class-subjects": {
    title: "Class-Subject Mapping",
    id: "class_subject_id",
    fields: [
      cls,
      ref("subjectId", "Subject", "subject_id", "subjects", "subject_id", [
        "subject_code",
        "subject_name",
      ]),
      term,
    ],
    columns: [
      "class_subject_id",
      "class_name",
      "subject_code",
      "subject_name",
      "term_name",
    ],
  },
  "teacher-assignments": {
    title: "Teacher Assignments",
    id: "teacher_assignment_id",
    fields: [
      ref("teacherId", "Teacher", "teacher_id", "teachers", "teacher_id", [
        "full_name",
        "employee_number",
      ]),
      ref(
        "classSubjectId",
        "Class subject",
        "class_subject_id",
        "class-subjects",
        "class_subject_id",
        ["class_name", "subject_name", "term_name"],
      ),
    ],
    columns: [
      "teacher_assignment_id",
      "teacher_name",
      "class_name",
      "subject_name",
      "term_name",
    ],
  },
  timetable: {
    title: "Timetable Management",
    id: "timetable_entry_id",
    fields: [
      ref(
        "teacherAssignmentId",
        "Teacher assignment",
        "teacher_assignment_id",
        "teacher-assignments",
        "teacher_assignment_id",
        ["teacher_name", "class_name", "subject_name", "term_name"],
      ),
      field("dayOfWeek", "Day", "day_of_week", "select", true, {
        options: [
          "MONDAY",
          "TUESDAY",
          "WEDNESDAY",
          "THURSDAY",
          "FRIDAY",
          "SATURDAY",
          "SUNDAY",
        ],
      }),
      field("startTime", "Start time", "start_time", "time"),
      field("endTime", "End time", "end_time", "time"),
      text("room", "Room", "room", 50, false),
      field("effectiveFrom", "Effective from", "effective_from", "date"),
      field("effectiveTo", "Effective to", "effective_to", "date", false),
    ],
    columns: [
      "timetable_entry_id",
      "class_name",
      "subject_name",
      "teacher_name",
      "day_of_week",
      "start_time",
      "end_time",
      "room",
      "effective_from",
      "effective_to",
    ],
  },
};
for (const k of [
  "enrollments",
  "teacher-assignments",
  "class-subjects",
  "timetable",
])
  config[k].edit = true;
config.enrollments.fields.push(
  field("status", "Status", "status", "select", true, {
    editOnly: true,
    options: ["ACTIVE", "COMPLETED", "CANCELLED"],
  }),
);
if (typeof document !== "undefined")
  document.addEventListener("DOMContentLoaded", () => {
    const $ = (id) => document.getElementById(id),
      root = $("management");
    if (!root) return;
    const key = root.dataset.resource,
      c = config[key],
      base = root.dataset.context,
      form = $("managementForm"),
      fields = $("managementFields"),
      status = $("managementStatus"),
      list = $("listStatus"),
      save = $("saveRecord"),
      cancel = $("cancelEdit");
    if (!c) return;
    let editing = null,
      busy = false,
      ready = false;
    const options = new Map();
    $("managementTitle").textContent = c.title;
    $("managementNote").textContent = c.readOnly
      ? "Read-only timetable. Admin scheduling changes are not supported by the existing write contract."
      : "Manage real academic records. Required fields are marked with an asterisk.";
    const say = (el, msg, error = false) => {
      el.textContent = msg;
      el.classList.toggle("management-error", error);
    };
    async function request(path, body) {
      const res = await fetch(base + path, {
        method: body ? "POST" : "GET",
        credentials: "same-origin",
        redirect: "error",
        headers: {
          Accept: "application/json",
          ...(body
            ? {
                "Content-Type":
                  "application/x-www-form-urlencoded;charset=UTF-8",
              }
            : {}),
        },
        ...(body ? { body } : {}),
      });
      if (!res.ok) {
        if (
          [400, 409].includes(res.status) &&
          (res.headers.get("content-type") || "").includes("application/json")
        ) {
          const problem = await res.json();
          throw Error(problem.error || "Invalid record.");
        }
        throw Error(
          `Request failed (HTTP ${res.status}). ${res.status === 403 ? "Check session and permissions." : res.status === 409 ? "Conflicting record." : "Check entered data or contact the administrator."}`,
        );
      }
      if (!(res.headers.get("content-type") || "").includes("application/json"))
        throw Error(
          "Unexpected server response. Sign in again if your session expired.",
        );
      return res.json();
    }
    const el = (tag, value) => {
      const e = document.createElement(tag);
      if (value !== undefined) e.textContent = String(value);
      return e;
    };
    function renderForm(row = null) {
      editing = row;
      fields.replaceChildren();
      $("formTitle").textContent = row ? "Edit record" : "Add record";
      cancel.hidden = !row;
      for (const f of c.fields) {
        if (
          (row && f.createOnly) ||
          (!row && f.editOnly) ||
          (row &&
            key === "enrollments" &&
            !["status", "rollNumber"].includes(f.name))
        )
          continue;
        const wrap = el("div");
        wrap.className = "form-group";
        const label = el("label", f.label + (f.required ? " *" : ""));
        label.htmlFor = "field-" + f.name;
        const input = el(f.type === "select" ? "select" : "input");
        input.id = label.htmlFor;
        input.name = f.name;
        input.required = f.required;
        if (f.type === "select") {
          input.append(new Option("Select " + f.label, ""));
          for (const o of f.options || options.get(f.resource) || []) {
            input.append(
              typeof o === "string"
                ? new Option(o, o)
                : new Option(
                    f.labels.map((k) => o[k] ?? "").join(" — "),
                    String(o[f.id]),
                  ),
            );
          }
        } else {
          input.type = f.type;
          if (f.max !== undefined) {
            if (f.type === "number") input.max = f.max;
            else input.maxLength = f.max;
          }
          if (f.min !== undefined) {
            if (f.type === "number") input.min = f.min;
            else input.minLength = f.min;
          }
          if (f.step) input.step = f.step;
          if (f.type === "password") input.autocomplete = "new-password";
        }
        if (row) input.value = row[f.column] ?? "";
        if (f.type === "time") input.step = 1;
        wrap.append(label, input);
        fields.append(wrap);
      }
      form.hidden = false;
      save.disabled = busy || !ready;
    }
    const search = el("input");
    search.type = "search";
    search.placeholder = "Search these records";
    search.setAttribute("aria-label", search.placeholder);
    list.before(search);
    function filterRows() {
      for (const tr of $("recordBody").rows)
        tr.hidden = !search.value
          .toLowerCase()
          .split(/\s+/)
          .every(
            (x) =>
              tr.innerText.toLowerCase().includes(x) ||
              tr.textContent.toLowerCase().includes(x),
          );
    }
    search.oninput = filterRows;
    async function load() {
      say(list, "Loading records…");
      $("recordBody").replaceChildren();
      try {
        const rows = await request("/admin/api/" + key);
        if (!Array.isArray(rows)) throw Error("Invalid list response.");
        const cols = c.columns || [
          c.id,
          ...c.fields.map((f) => f.column).filter(Boolean),
          ...(["students", "teachers"].includes(key) ? ["account_status"] : []),
        ];
        const head = el("tr");
        for (const col of cols) head.append(el("th", col.replaceAll("_", " ")));
        if (c.edit) head.append(el("th", "Actions"));
        $("recordHead").replaceChildren(head);
        for (const row of rows) {
          const tr = el("tr");
          if (
            key === "students" &&
            String(row.student_id) ===
              new URLSearchParams(location.search).get("student")
          )
            renderForm(row);
          for (const col of cols) tr.append(el("td", row[col] ?? "—"));
          if (c.edit) {
            const td = el("td"),
              b = el("button", "Edit");
            b.type = "button";
            b.addEventListener("click", () => {
              if (!busy && ready) {
                renderForm(row);
                say(status, "Editing record " + row[c.id]);
                form.scrollIntoView({ block: "nearest" });
              }
            });
            td.append(b);
            if (row.user_id) {
              const state =
                row.account_status === "ACTIVE" ? "INACTIVE" : "ACTIVE";
              const toggle = el(
                "button",
                state === "ACTIVE" ? "Activate" : "Deactivate",
              );
              toggle.type = "button";
              toggle.onclick = async () => {
                if (!confirm("Set " + row.username + " to " + state + "?"))
                  return;
                toggle.disabled = true;
                try {
                  await request(
                    "/admin/update/account",
                    new URLSearchParams({
                      id: row.user_id,
                      accountStatus: state,
                      csrfToken: $("managementCsrf").value,
                    }),
                  );
                  await load();
                } catch (e) {
                  say(status, e.message, true);
                  toggle.disabled = false;
                }
              };
              td.append(toggle);
            }
            tr.append(td);
          }
          $("recordBody").append(tr);
        }
        filterRows();
        say(list, rows.length ? `${rows.length} record(s)` : "No records yet.");
      } catch (e) {
        say(list, e.message, true);
      }
    }
    async function initialize() {
      if (c.readOnly) {
        $("formTitle").textContent = "Scheduling changes unavailable";
        say(
          status,
          "Existing teacher-only write API cannot be used by administrators.",
        );
      } else {
        try {
          for (const resource of new Set(
            c.fields.map((f) => f.resource).filter(Boolean),
          )) {
            const rows = await request("/admin/api/" + resource);
            if (!Array.isArray(rows))
              throw Error("Invalid selection response.");
            options.set(resource, rows);
          }
          ready = true;
          renderForm();
          if ([...options.values()].some((x) => !x.length))
            say(
              status,
              "Create the required academic records before adding this record.",
            );
        } catch (e) {
          say(status, e.message, true);
        }
      }
      await load();
    }
    cancel.addEventListener("click", () => {
      if (!busy) {
        renderForm();
        say(status, "Edit cancelled.");
      }
    });
    $("reloadRecords").addEventListener("click", () => {
      if (!busy) initialize();
    });
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      if (busy || !ready || !form.reportValidity()) return;
      const body = new URLSearchParams(new FormData(form));
      if (key === "terms" && body.get("endDate") <= body.get("startDate")) {
        say(status, "End date must be after start date.", true);
        return;
      }
      if (
        key === "timetable" &&
        (body.get("endTime") <= body.get("startTime") ||
          (body.get("effectiveTo") &&
            body.get("effectiveTo") < body.get("effectiveFrom")))
      ) {
        say(status, "Check time and effective date range.", true);
        return;
      }
      body.set("csrfToken", $("managementCsrf").value);
      if (editing) body.set("id", editing[c.id]);
      busy = true;
      save.disabled = true;
      cancel.disabled = true;
      for (const input of fields.querySelectorAll("input,select"))
        input.disabled = true;
      say(status, "Saving…");
      try {
        const result = await request(
          "/admin/" + (editing ? "update/" : "api/") + key,
          body,
        );
        if (editing ? result.updated !== true : result.created !== true)
          throw Error("Server did not confirm the operation.");
        say(status, editing ? "Record updated." : "Record created.");
        renderForm();
        await load();
      } catch (e) {
        say(status, e.message, true);
      } finally {
        busy = false;
        save.disabled = false;
        cancel.disabled = false;
        for (const input of fields.querySelectorAll("input,select"))
          input.disabled = false;
      }
    });
    initialize();
  });
if (typeof module !== "undefined") module.exports = config;
