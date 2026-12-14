document.addEventListener("DOMContentLoaded", () => {
  const name = document.getElementById("teacherName").value;
  document.getElementById("teacherDisplayName").textContent =
    name && name !== "null" ? name : "Teacher";
  const panel = document.getElementById("teacherClasses");
  const status = document.getElementById("teacherClassesStatus");
  const rows = document.getElementById("teacherClassesRows");
  const refresh = document.getElementById("teacherClassesRefresh");
  async function load() {
    refresh.disabled = true;
    rows.replaceChildren();
    status.textContent = "Loading assigned classes...";
    try {
      const response = await fetch(panel.dataset.url, {
        credentials: "same-origin",
        cache: "no-store",
        headers: { Accept: "application/json" },
      });
      if (!response.ok || response.redirected)
        throw new Error(
          "Unable to load assigned classes. Please check your login.",
        );
      const data = await response.json();
      if (!Array.isArray(data)) throw new Error("Unexpected response.");
      for (const item of data) {
        const row = document.createElement("tr");
        for (const key of [
          "class_name",
          "class_code",
          "subject_name",
          "subject_code",
          "term_name",
        ]) {
          const cell = document.createElement("td");
          cell.textContent = item[key] ?? "—";
          row.append(cell);
        }
        rows.append(row);
      }
      status.textContent = data.length
        ? `${data.length} assignment(s)`
        : "No assigned classes yet.";
    } catch (error) {
      status.textContent = error.message;
    } finally {
      refresh.disabled = false;
    }
  }
  refresh.addEventListener("click", load);
  load();
});
document.addEventListener("DOMContentLoaded", () => {
  const table = document.getElementById("teacherClassesRows"),
    q = document.createElement("input");
  q.type = "search";
  q.placeholder = "Search classes, subjects or terms";
  q.setAttribute("aria-label", q.placeholder);
  table.closest("table").before(q);
  q.oninput = () => {
    for (const tr of table.rows)
      tr.hidden = !tr.textContent.toLowerCase().includes(q.value.toLowerCase());
  };
});
