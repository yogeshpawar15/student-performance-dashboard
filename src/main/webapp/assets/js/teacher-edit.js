document.addEventListener("DOMContentLoaded", async () => {
  const schedule = location.pathname.endsWith("/timetable"),
    main = document.querySelector("main");
  const panel = document.createElement("section");
  panel.className = "dashboard-panel";
  main.append(panel);
  const heading = document.createElement("h3");
  heading.textContent = schedule
    ? "Schedule a lecture"
    : "Edit a draft assessment";
  panel.append(heading);
  const form = document.createElement("form");
  form.className = "spd-controls";
  const status = document.createElement("p");
  status.setAttribute("role", "status");
  status.textContent = "Loading…";
  panel.append(status, form);
  const control = (label, name, type, options) => {
    const l = document.createElement("label");
    l.textContent = label;
    const input = document.createElement(options ? "select" : "input");
    input.name = name;
    if (options) {
      for (const item of options)
        input.add(
          Array.isArray(item) ? new Option(...item) : new Option(item, item),
        );
    } else input.type = type;
    input.required = !["room", "effectiveTo"].includes(name);
    l.append(input);
    form.append(l);
    return input;
  };
  async function get(key) {
    const r = await fetch("api/" + key);
    if (!r.ok) throw Error();
    return r.json();
  }
  try {
    const classes = await get("classes");
    const label = (x) =>
      [x.class_name, x.subject_name, x.term_name].join(" · ");
    const items = await get(schedule ? "timetable" : "assessments");
    const choices = schedule
      ? items
      : items.filter((x) => x.status === "DRAFT");
    const selector = control("Record", "record", null, [
      [schedule ? "New lecture" : "Choose draft", ""],
      ...choices.map((x, i) => [
        schedule
          ? label(x) +
            " · " +
            x.day_of_week +
            " " +
            x.start_time +
            " · " +
            x.effective_from
          : x.assessmentName +
            " · " +
            x.assessmentDate +
            " · #" +
            x.assessmentId,
        String(i),
      ]),
    ]);
    selector.required = !schedule;
    const fields = schedule
      ? {
          teacherAssignmentId: [
            "Assignment",
            null,
            classes.map((x) => [label(x), x.teacher_assignment_id]),
          ],
          dayOfWeek: [
            "Day",
            null,
            [
              "MONDAY",
              "TUESDAY",
              "WEDNESDAY",
              "THURSDAY",
              "FRIDAY",
              "SATURDAY",
              "SUNDAY",
            ],
          ],
          startTime: ["Start", "time"],
          endTime: ["End", "time"],
          room: ["Room", "text"],
          effectiveFrom: ["From", "date"],
          effectiveTo: ["Until", "date"],
        }
      : {
          name: ["Name", "text"],
          type: [
            "Type",
            null,
            [
              "INTERNAL",
              "ASSIGNMENT",
              "PRACTICAL",
              "MIDTERM",
              "FINAL",
              "OTHER",
            ],
          ],
          assessmentDate: ["Date", "date"],
          maxMarks: ["Maximum marks", "number"],
        };
    for (const [key, [title, type, options]] of Object.entries(fields)) {
      const input = control(title, key, type, options);
      if (type === "time") input.step = 1;
      if (type === "number") {
        input.min = "0.01";
        input.max = "99999.99";
        input.step = "0.01";
      }
      if (type === "text") input.maxLength = schedule ? 50 : 100;
    }
    const save = document.createElement("button"),
      cancel = document.createElement("button");
    save.textContent = "Save";
    cancel.textContent = "Cancel";
    cancel.type = "button";
    form.append(save, cancel);
    selector.onchange = () => {
      const row = choices[selector.value];
      if (!row) form.reset();
      else
        for (const key of Object.keys(fields)) {
          const prop = schedule
            ? key.replace(/[A-Z]/g, (m) => "_" + m.toLowerCase())
            : { type: "assessmentType", name: "assessmentName" }[key] || key;
          form.elements.namedItem(key).value = row[prop] ?? "";
        }
      save.disabled = schedule ? !classes.length : !row;
      status.textContent = !classes.length
        ? "No assignments."
        : !schedule && !choices.length
          ? "No drafts yet."
          : row
            ? "Editing selected record."
            : "";
    };
    cancel.onclick = () => {
      selector.value = "";
      selector.onchange();
    };
    selector.onchange();
    form.onsubmit = async (e) => {
      e.preventDefault();
      if (save.disabled) return;
      const row = choices[selector.value],
        data = new URLSearchParams(new FormData(form));
      data.delete("record");
      data.set("csrfToken", document.querySelector("[name=csrfToken]").value);
      if (row)
        data.set("id", schedule ? row.timetable_entry_id : row.assessmentId);
      save.disabled = true;
      status.textContent = "Saving…";
      try {
        const r = await fetch(
          (row ? "update/" : "api/") + (schedule ? "timetable" : "assessments"),
          { method: "POST", body: data },
        );
        const result = await r.json();
        if (!r.ok) throw Error(result.error || "Unable to save.");
        location.reload();
      } catch (err) {
        status.textContent = err.message;
        save.disabled = false;
      }
    };
  } catch (e) {
    status.textContent = "Could not load editor. Refresh or sign in again.";
  }
});
