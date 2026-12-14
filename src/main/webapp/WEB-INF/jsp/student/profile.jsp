<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>
<div class="main-content"><header class="topbar"><button id="menuToggle" class="menu-toggle" type="button">Menu</button><h2>My Profile</h2><div class="topbar-actions"><button id="themeToggle" type="button">Toggle Theme</button><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div></header>
<main class="content" id="profilePage" data-api="${pageContext.request.contextPath}/student/api/profile"><section class="dashboard-panel"><h1>Personal information</h1><p id="profileStatus" role="status">Loading profile...</p><dl id="profileDetails"></dl><a href="${pageContext.request.contextPath}/student/correction-requests">Request a correction</a></section>
<script defer src="${pageContext.request.contextPath}/assets/js/student-profile.js"></script>
<%@ include file="../common/footer.jsp" %>
