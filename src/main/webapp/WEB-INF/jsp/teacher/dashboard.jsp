<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>
<div class="main-content">
<header class="topbar">
<button class="menu-toggle" id="menuToggle" type="button" aria-label="Toggle sidebar" aria-controls="sidebar" aria-expanded="false">Menu</button>
<h2>Teacher Dashboard</h2>
<div class="topbar-actions"><button id="themeToggle" type="button">Toggle Theme</button><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div>
</header>
<main class="content teacher-content">
<% String teacherName = String.valueOf(session.getAttribute("fullName")); %>
<input type="hidden" id="teacherName" value="<%= teacherName.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;") %>">
<section class="dashboard-welcome campus-banner"><span class="campus-date"></span><h1>Welcome, <span id="teacherDisplayName">Teacher</span>!</h1><p>Manage your assigned classes and academic activities.</p></section>
<section aria-label="Teaching statistics"><h2 class="section-heading">Teaching Overview <small>${sessions} attendance sessions · ${assessmentCount} assessments</small></h2><div class="cards">
<article class="card stat-card"><h3>Assigned Classes</h3><p class="stat-value">${requestScope.assignedClasses}</p><p class="stat-description">Distinct assigned classes</p></article>
<article class="card stat-card"><h3>Assigned Class Subjects</h3><p class="stat-value">${requestScope.assignedSubjects}</p><p class="stat-description">Assigned class-subject combinations</p></article>
<article class="card stat-card"><h3>Total Students</h3><p class="stat-value">${requestScope.totalStudents}</p><p class="stat-description">Distinct active enrolled students</p></article>
<article class="card stat-card"><h3>Pending Corrections</h3><p class="stat-value">${requestScope.pendingCorrections}</p><p class="stat-description">Pending requests in assigned classes</p></article>
</div></section>
<section class="dashboard-section" aria-labelledby="activities-heading">
  <h2 class="section-heading" id="activities-heading">Teaching Activities</h2>
  <nav class="teaching-actions" aria-label="Teaching activities">
    <a class="teaching-action" href="${pageContext.request.contextPath}/teacher/attendance">
      <span class="activity-symbol"><svg aria-hidden="true" viewBox="0 0 24 24"><path d="M9 5H6a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-3 M9 3h6v4H9z M8 14l3 3 5-6"/></svg></span>
      <strong>Mark attendance</strong>
      <span>Open the class roster</span>
      <svg class="activity-arrow" aria-hidden="true" viewBox="0 0 24 24"><path d="M4 12h16m-6-6 6 6-6 6"/></svg>
    </a>
    <a class="teaching-action" href="${pageContext.request.contextPath}/teacher/assessments">
      <span class="activity-symbol"><svg aria-hidden="true" viewBox="0 0 24 24"><path d="M13 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-8 M10 12l9-9 3 3-9 9-4 1z M7 8h3"/></svg></span>
      <strong>Assessments</strong>
      <span>Create and edit drafts</span>
      <svg class="activity-arrow" aria-hidden="true" viewBox="0 0 24 24"><path d="M4 12h16m-6-6 6 6-6 6"/></svg>
    </a>
    <a class="teaching-action" href="${pageContext.request.contextPath}/teacher/marks">
      <span class="activity-symbol"><svg aria-hidden="true" viewBox="0 0 24 24"><path d="M12 6C9 4 6 4 2 5v15c4-1 7-1 10 1 3-2 6-2 10-1V5c-4-1-7-1-10 1v15 M5 9h4 M5 13h4 M15 11l1.5 1.5L19 9"/></svg></span>
      <strong>Gradebook</strong>
      <span>Enter and publish marks</span>
      <svg class="activity-arrow" aria-hidden="true" viewBox="0 0 24 24"><path d="M4 12h16m-6-6 6 6-6 6"/></svg>
    </a>
    <a class="teaching-action" href="${pageContext.request.contextPath}/teacher/timetable">
      <span class="activity-symbol"><svg aria-hidden="true" viewBox="0 0 24 24"><path d="M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z M7 3v4 M17 3v4 M3 10h18 M7 14h2 M12 14h2 M7 17h2"/></svg></span>
      <strong>Timetable</strong>
      <span>View and edit lectures</span>
      <svg class="activity-arrow" aria-hidden="true" viewBox="0 0 24 24"><path d="M4 12h16m-6-6 6 6-6 6"/></svg>
    </a>
  </nav>
</section>
<section class="dashboard-section" id="assigned-classes">
  <h2 class="section-heading">Assigned Classes</h2>
  <article class="dashboard-panel management-panel" id="teacherClasses" data-url="${pageContext.request.contextPath}/teacher/api/classes">
    <div class="class-tools">
      <p id="teacherClassesStatus" role="status" aria-live="polite">Loading assigned classes…</p>
      <input type="search" id="classSearch" placeholder="Search classes, subjects or terms" aria-label="Search classes, subjects or terms">
      <button type="button" id="teacherClassesRefresh">Refresh</button>
    </div>
    <div class="class-table"><table class="timetable-table">
      <thead><tr><th>Class</th><th>Class code</th><th>Subject</th><th>Subject code</th><th>Term</th></tr></thead>
      <tbody id="teacherClassesRows"></tbody>
    </table></div>
  </article>
</section>
<script defer src="${pageContext.request.contextPath}/assets/js/teacher-dashboard.js"></script>
<script defer src="${pageContext.request.contextPath}/assets/js/overview.js"></script>
<%@ include file="../common/footer.jsp" %>
