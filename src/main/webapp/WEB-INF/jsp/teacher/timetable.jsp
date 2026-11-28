<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>
<div class="main-content"><header class="topbar"><button class="menu-toggle" id="menuToggle" type="button" aria-label="Toggle sidebar" aria-controls="sidebar" aria-expanded="false">☰</button><h2>My Teaching Schedule</h2><button id="themeToggle" type="button">Toggle Theme</button></header><main class="content"><section class="dashboard-welcome"><h1>My Teaching Schedule</h1><p>Weekly academic schedule. Live records are awaiting backend integration.</p></section>
<section class="dashboard-section"><h2 class="section-heading">Weekly schedule</h2><div class="dashboard-panel"><div class="timetable-wrapper"><table class="timetable-table"><caption>My Teaching Schedule — weekly entries</caption><thead><tr><th scope="col">Day</th><th scope="col">Time</th><th scope="col">Class</th><th scope="col">Subject</th><th scope="col">Classroom</th></tr></thead><tbody><tr><td colspan="5" class="timetable-empty">Schedule data is not connected.</td></tr></tbody></table></div></div></section>
<%@ include file="../common/footer.jsp" %>
