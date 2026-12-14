document.addEventListener("DOMContentLoaded", async () => {
  const p = document.getElementById("profilePage"),
    s = document.getElementById("profileStatus"),
    d = document.getElementById("profileDetails");
  try {
    const r = await fetch(p.dataset.api, {
      credentials: "same-origin",
      cache: "no-store",
    });
    if (!r.ok || r.redirected) throw Error();
    const [row] = await r.json();
    if (!row) {
      s.textContent = "No student profile found.";
      return;
    }
    for (const [key, label] of Object.entries({
      full_name: "Full name",
      username: "Username",
      email: "Email",
      admission_number: "Admission number",
      date_of_birth: "Date of birth",
      phone: "Phone",
      class_name: "Class",
      roll_number: "Roll number",
      term_name: "Term",
      academic_year: "Academic year",
      status: "Enrollment status",
    })) {
      const dt = document.createElement("dt"),
        dd = document.createElement("dd");
      dt.textContent = label;
      dd.textContent = row[key] ?? "Not provided";
      d.append(dt, dd);
    }
    s.textContent = "";
  } catch (e) {
    s.textContent = "Unable to load profile.";
  }
});
