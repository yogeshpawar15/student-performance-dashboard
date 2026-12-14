document.addEventListener("DOMContentLoaded", () => {
  const roles = document.querySelectorAll('input[name="loginRole"]');
  function update() {
    const selected = document.querySelector('input[name="loginRole"]:checked');
    if (!selected) return;
    const role = { STUDENT: "Student", TEACHER: "Teacher", ADMIN: "Admin" }[
      selected.value
    ];
    document.getElementById("loginHeading").textContent = role + " Login";
    document.getElementById("username").placeholder =
      "Enter " + role.toLowerCase() + " username";
    document.getElementById("signIn").textContent = "Sign in as " + role;
  }
  roles.forEach((r) => r.addEventListener("change", update));
  update();
});
document.addEventListener("DOMContentLoaded", () => {
  const show = document.getElementById("showPassword");
  show.onchange = () =>
    (document.getElementById("password").type = show.checked
      ? "text"
      : "password");
});
