<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jsp" %>
<%@ include file="sidebar.jsp" %>
<div class="main-content">
<header class="topbar"><button id="menuToggle" class="menu-toggle" aria-label="Menu">☰</button><h2 id="viewTitle">Academic records</h2><button id="themeToggle">Toggle theme</button></header>
<main class="content" id="progress" data-role="<%= spdRole %>">
<p role="status" id="notice">Loading…</p>
<section class="dashboard-panel" id="tools"></section>
<section class="dashboard-section" id="overview"></section>
<div class="timetable-wrapper" id="details"></div>
<script src="${pageContext.request.contextPath}/assets/js/progress.js" defer></script>
<%@ include file="footer.jsp" %>
