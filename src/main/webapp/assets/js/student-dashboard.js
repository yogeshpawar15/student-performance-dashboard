document.addEventListener("DOMContentLoaded", async () => {
  const page = document.getElementById("studentDashboard"),
    status = document.getElementById("studentDashboardStatus");
  if (!page) return;
  try {
    const r = await fetch(page.dataset.api, {
      credentials: "same-origin",
      cache: "no-store",
    });
    if (
      !r.ok ||
      r.redirected ||
      !r.headers.get("content-type")?.includes("application/json")
    )
      throw Error();
    const d = await r.json();
    const keys = [
      "attendanceSessions",
      "presentSessions",
      "activeEnrollments",
      "publishedAssessments",
      "pendingCorrectionRequests",
    ];
    if (!keys.every((k) => Number.isSafeInteger(d[k]) && d[k] >= 0))
      throw Error();
    const values = [
      d.attendanceSessions
        ? `${d.presentSessions}/${d.attendanceSessions}`
        : "No sessions",
      d.activeEnrollments,
      d.publishedAssessments,
      d.pendingCorrectionRequests,
    ];
    const labels = [
      "Present or late / total sessions",
      "Active academic enrollments",
      "Published assessment records",
      "Requests awaiting review",
    ];
    page
      .querySelectorAll(".stat-value")
      .forEach((el, i) => (el.textContent = values[i]));
    page
      .querySelectorAll(".stat-description")
      .forEach((el, i) => (el.textContent = labels[i]));
    status.textContent = "Academic overview loaded (all terms).";
  } catch (e) {
    status.textContent =
      "Unable to load academic overview. Refresh or sign in again.";
  }
});
