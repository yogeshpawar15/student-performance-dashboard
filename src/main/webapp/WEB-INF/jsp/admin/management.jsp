<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>
<div class="main-content">
<header class="topbar"><button id="menuToggle" class="menu-toggle" type="button" aria-label="Toggle sidebar" aria-controls="sidebar" aria-expanded="false">Menu</button><h2>Academic Management</h2><div class="topbar-actions"><button id="themeToggle" type="button">Toggle Theme</button><form method="post" action="${pageContext.request.contextPath}/logout"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div></header>
<main class="content" id="management" data-resource="${requestScope.managementResource}" data-context="${pageContext.request.contextPath}">
<input type="hidden" id="managementCsrf" value="${sessionScope.csrfToken}">
<h1 id="managementTitle">Academic records</h1><p id="managementNote" class="form-note"></p>
<section class="dashboard-panel management-panel"><h2 id="formTitle">Add record</h2><form id="managementForm" method="post" hidden><div id="managementFields" class="management-grid"></div><button class="form-submit-btn" id="saveRecord" type="submit">Save</button> <button id="cancelEdit" type="button" hidden>Cancel edit</button></form><p id="managementStatus" role="status" aria-live="polite"></p><noscript>JavaScript is required to manage records.</noscript></section>
<section class="dashboard-panel management-panel"><h2>Existing records</h2><button id="reloadRecords" type="button">Refresh</button><p id="listStatus" role="status" aria-live="polite"></p><div class="timetable-wrapper"><table class="timetable-table"><thead id="recordHead"></thead><tbody id="recordBody"></tbody></table></div></section>
<script src="${pageContext.request.contextPath}/assets/js/admin-management.js" defer></script>
<%@ include file="../common/footer.jsp" %>
