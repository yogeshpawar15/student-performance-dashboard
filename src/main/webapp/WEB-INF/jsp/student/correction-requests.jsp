
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%-- Page title: Correction Requests --%>
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>

<div class="main-content">

    <!-- Topbar -->
    <header class="topbar">
        <button
            class="menu-toggle"
            id="menuToggle"
            type="button"
            aria-label="Toggle sidebar"
            aria-controls="sidebar"
            aria-expanded="false">
            ☰
        </button>

        <h2>Correction Requests</h2>

        <div class="topbar-actions"><button id="themeToggle" type="button">
            Toggle Theme
        </button><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div>
    </header>

    <main class="content" id="studentCorrectionPage" data-api="${pageContext.request.contextPath}/student/api/correction-requests" data-base="${pageContext.request.contextPath}">

        <!-- Welcome Section -->
        <section class="dashboard-welcome">
            <h1>My Correction Requests</h1>
            <p>
                Report errors in attendance or marks
                and track your correction requests.
            </p>
        </section>

        <!-- New Request Form -->
        <section class="dashboard-section"
                 aria-labelledby="newRequestHeading">

            <h2 class="section-heading"
                id="newRequestHeading">
                New Correction Request
            </h2>

            <div class="dashboard-panel">

                <form id="correctionRequestForm" class="correction-form"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
<div class="form-group"><label for="enrollment">Enrollment</label><select id="enrollment" name="enrollmentId" required></select></div>
<div class="form-group"><label for="correctionType">Type</label><select id="correctionType" name="type" required><option value="PROFILE">Profile</option><option value="ATTENDANCE">Attendance</option><option value="MARKS">Marks</option></select></div>
<div class="form-group" id="recordGroup" hidden><label for="record">Record</label><select id="record" name="relatedRecordId"></select></div>
<div class="form-group"><label for="requestedValue">Requested value</label><input id="requestedValue" name="requestedValue" maxlength="500" required></div>
<div class="form-group"><label for="reason">Reason</label><textarea id="reason" name="reason" maxlength="1000" required></textarea></div>
<button class="form-submit-btn" type="submit" disabled>Submit request</button><p id="correctionFormMessage" role="status"></p></form></div></section>
<!-- Request History -->
        <section class="dashboard-section"
                 aria-labelledby="requestHistoryHeading">

            <h2 class="section-heading"
                id="requestHistoryHeading">
                Request History
            </h2>

            <div class="dashboard-panel">

                <div class="empty-state" id="correctionHistory" role="status">
                    <p>
                        No correction request history
                        is available yet.
                    </p>
                    <p>
                        Request history and approval status
                        will appear after backend integration.
                    </p>
                </div>

            </div>
        </section>
<script src="${pageContext.request.contextPath}/assets/js/request-display.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/correction-requests.js"></script>
<%@ include file="../common/footer.jsp" %>
