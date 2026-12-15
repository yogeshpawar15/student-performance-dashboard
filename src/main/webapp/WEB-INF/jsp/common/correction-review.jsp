<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jsp" %>
<%@ include file="sidebar.jsp" %>
<div class="main-content"><header class="topbar"><button class="menu-toggle" id="menuToggle" type="button" aria-label="Toggle sidebar" aria-controls="sidebar" aria-expanded="false">☰</button><h2>Correction Review</h2><div class="topbar-actions"><button id="themeToggle" type="button">Toggle Theme</button><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div></header>
<main class="content" id="reviewPage" data-api="${pageContext.request.contextPath}<%= "ADMIN".equals(spdRole) ? "/admin/api/correction-review" : "/teacher/api/correction-review" %>">
<section class="dashboard-welcome"><h1>Correction Review</h1><p>Review pending requests and see past decisions.</p></section>
<section class="dashboard-panel"><input type="hidden" id="reviewCsrf" value="${sessionScope.csrfToken}"><button type="button" id="refreshReview">Refresh queue</button><p id="reviewStatus" role="status" aria-live="polite">Loading…</p><div class="timetable-wrapper"><table class="timetable-table"><thead><tr><th>Student / class</th><th>Request ID / type</th><th>Reason</th><th>Current or previous</th><th>Requested</th><th>Decision</th></tr></thead><tbody id="reviewRows"></tbody></table></div></section>
<script src="${pageContext.request.contextPath}/assets/js/request-display.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/correction-review.js"></script>
<%@ include file="footer.jsp" %>
