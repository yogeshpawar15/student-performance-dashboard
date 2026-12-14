<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>
<div class="main-content">
<header class="topbar"><button class="menu-toggle" id="menuToggle" type="button" aria-controls="sidebar" aria-expanded="false">Menu</button><h2>Attendance Management</h2><div class="topbar-actions"><button id="themeToggle" type="button">Toggle Theme</button><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div></header>
<main class="content teacher-content" id="attendancePage" data-api="${pageContext.request.contextPath}/teacher/api/">
<h1>Student Roster &amp; Attendance</h1><p>Select an assigned class subject and mark each enrolled student.</p>
<section class="dashboard-panel management-panel">
<form id="attendanceForm"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
<div class="management-grid"><div><label for="classSubject">Class / Subject / Term *</label><select id="classSubject" name="classSubjectId" required><option value="">Loading assignments...</option></select></div><div><label for="attendanceDate">Date *</label><input type="date" id="attendanceDate" name="date" required></div><div><label for="sessionNumber">Session number *</label><input type="number" id="sessionNumber" name="sessionNumber" min="1" max="12" value="1" required></div><div><label for="topic">Topic</label><input id="topic" name="topic" maxlength="200"></div></div>
<h2>Active Student Roster</h2><p id="rosterStatus" role="status">Choose an assignment.</p><div style="overflow-x:auto"><table class="timetable-table"><thead><tr><th>Roll number</th><th>Student name</th><th>Attendance *</th></tr></thead><tbody id="rosterRows"></tbody></table></div>
<button type="submit" class="form-submit-btn" id="saveAttendance" disabled>Save Attendance</button><p id="attendanceStatus" role="status" aria-live="polite"></p></form></section>
<section class="dashboard-panel"><h2>Attendance history</h2><button type="button" id="loadHistory">Refresh history</button><p id="historyStatus" role="status"></p><div class="timetable-wrapper"><table class="timetable-table"><thead><tr><th>Date</th><th>Session</th><th>Student</th><th>Roll</th><th>Status</th><th>Topic</th></tr></thead><tbody id="historyRows"></tbody></table></div></section>
<script defer src="${pageContext.request.contextPath}/assets/js/teacher-attendance.js"></script>
<%@ include file="../common/footer.jsp" %>
