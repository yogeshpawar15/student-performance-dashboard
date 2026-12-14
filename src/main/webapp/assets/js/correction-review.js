document.addEventListener("DOMContentLoaded", () => {
  const page = document.getElementById("reviewPage");
  if (!page) return;
  const rows = document.getElementById("reviewRows"),
    status = document.getElementById("reviewStatus"),
    refresh = document.getElementById("refreshReview");
  async function request(options = {}) {
    const r = await fetch(page.dataset.api, {
      credentials: "same-origin",
      cache: "no-store",
      ...options,
    });
    if (
      !r.ok ||
      r.redirected ||
      !r.headers.get("content-type")?.includes("application/json")
    )
      throw Error();
    return r.json();
  }
  function cell(tr, value) {
    const td = tr.insertCell();
    td.textContent = value ?? "—";
    return td;
  }
  async function load() {
    refresh.disabled = true;
    rows.replaceChildren();
    status.textContent = "Loading queue…";
    try {
      const data = await request();
      if (!Array.isArray(data)) throw Error();
      for (const item of data) {
        const tr = rows.insertRow();
        tr.dataset.status = item.status;
        cell(
          tr,
          `${item.student_name} / ${item.class_name} / ${item.term_name}`,
        );
        cell(
          tr,
          `#${item.correction_request_id} ${item.request_type} (record ${item.related_record_id ?? "—"})`,
        );
        cell(tr, item.reason);
        cell(
          tr,
          `${item.subject_name ?? "Profile"}: ${item.current_value ?? "—"} → ${item.requested_value ?? "—"}`,
        );
        const td = cell(tr, "");
        if (item.status !== "PENDING") {
          td.textContent = [
            item.status,
            item.reviewed_at,
            item.reviewer_comment,
          ]
            .filter(Boolean)
            .join(" · ");
          continue;
        }
        if (item.request_type === "PROFILE") {
          const a = document.createElement("a");
          a.href = "manage/students?student=" + item.student_id;
          a.target = "_blank";
          a.rel = "noopener";
          a.textContent = "Verify and edit student before approval";
          td.append(a);
        }
        const comment = document.createElement("textarea");
        comment.maxLength = 1000;
        comment.setAttribute("aria-label", "Reviewer comment");
        td.append(comment);
        const buttons = [];
        for (const decision of ["APPROVE", "REJECT"]) {
          const b = document.createElement("button");
          b.type = "button";
          b.textContent = decision;
          buttons.push(b);
          td.append(b);
          b.onclick = async () => {
            if (!confirm(`${decision} request #${item.correction_request_id}?`))
              return;
            buttons.forEach((x) => (x.disabled = true));
            refresh.disabled = true;
            try {
              const result = await request({
                method: "POST",
                body: new URLSearchParams({
                  requestId: String(item.correction_request_id),
                  decision,
                  comment: comment.value,
                  csrfToken: document.getElementById("reviewCsrf").value,
                }),
              });
              await load();
              status.textContent = `Request ${result.status}. ${status.textContent}`;
            } catch (e) {
              status.textContent =
                "Review could not be confirmed. Refresh the queue before retrying.";
            } finally {
              refresh.disabled = false;
            }
          };
        }
      }
      filter();
      status.textContent = data.length
        ? `${data.length} request(s).`
        : "No requests.";
    } catch (e) {
      status.textContent = "Unable to load queue. Refresh or sign in again.";
    } finally {
      refresh.disabled = false;
    }
  }
  const pick = document.createElement("select");
  pick.setAttribute("aria-label", "Request status");
  for (const v of ["", "PENDING", "APPROVED", "REJECTED"])
    pick.add(new Option(v || "All statuses", v));
  refresh.after(pick);
  function filter() {
    for (const row of rows.rows)
      row.hidden = !!pick.value && row.dataset.status !== pick.value;
  }
  pick.onchange = filter;
  refresh.onclick = load;
  load();
});
