document.addEventListener("DOMContentLoaded", () => {
  const name = document.getElementById("teacherName").value;
  document.getElementById("teacherDisplayName").textContent =
    name && name !== "null" ? name : "Teacher";
  const panel = document.getElementById("teacherClasses");
  const status = document.getElementById("teacherClassesStatus");
  const rows = document.getElementById("teacherClassesRows");
  const refresh = document.getElementById("teacherClassesRefresh");
  const search = document.getElementById("classSearch");
  function filterRows() {
    const query = search.value.trim().toLowerCase();
    let visible = 0;
    for (const row of rows.rows) {
      row.hidden = !Array.from(row.cells).some(cell => cell.textContent.toLowerCase().includes(query));
      if (!row.hidden) visible++;
    }
    status.textContent = !rows.rows.length ? "No assigned classes yet." :
      !visible ? "No matching assignments." :
      (query ? visible + " of " : "") + rows.rows.length +
      (rows.rows.length === 1 ? " assignment" : " assignments");
  }
  search.addEventListener("input", filterRows);
  async function load() {
    refresh.disabled = search.disabled = true;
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
      filterRows();
      search.disabled = false;
    } catch (error) {
      status.textContent = error.message;
    } finally {
      refresh.disabled = false;
    }
  }
  refresh.addEventListener("click", load);
  load();
});
