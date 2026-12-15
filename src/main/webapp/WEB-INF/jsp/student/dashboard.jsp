
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%-- Page title: Student Dashboard --%>
<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>

<div class="main-content">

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

        <h2>Student Dashboard</h2>

        <div class="topbar-actions"><button id="themeToggle" type="button">
            Toggle Theme
        </button><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div>
    </header>

    <main class="content" id="studentDashboard" data-api="${pageContext.request.contextPath}/student/api/dashboard">

        <!-- Welcome Section -->
        <section class="dashboard-welcome campus-banner"><span class="campus-date"></span>
            <h1>Welcome, Student</h1>
            <p>
                Track your attendance, examinations,
                academic progress and class schedule.
            </p>
        </section>

        <!-- Student Statistics -->
        <section aria-label="Student dashboard statistics">

            <h2 class="section-heading">
                My Academic Overview
            </h2>

            <div class="cards">

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>My Attendance</h3>
                        <span class="stat-icon" aria-hidden="true">📅</span>
                    </div>
                    <div class="stat-value">—</div>
                    <div class="stat-description">
                        Loading data...
                    </div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Active Enrollments</h3>
                        <span class="stat-icon" aria-hidden="true">📝</span>
                    </div>
                    <div class="stat-value">—</div>
                    <div class="stat-description">
                        Loading enrollments
                    </div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>My Results</h3>
                        <span class="stat-icon" aria-hidden="true">🏆</span>
                    </div>
                    <div class="stat-value">—</div>
                    <div class="stat-description">
                        Loading data...
                    </div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Pending Corrections</h3>
                        <span class="stat-icon" aria-hidden="true">📊</span>
                    </div>
                    <div class="stat-value">—</div>
                    <div class="stat-description">
                        Loading requests
                    </div>
                </article>

            </div>
        </section>

        <!-- Student Academic Panels -->
        <section class="dashboard-section"
                 aria-label="Student academic activities">

            <h2 class="section-heading">
                My Academic Activities
            </h2>

            <div class="dashboard-panels">

                <article class="dashboard-panel">
                    <h3>Class Timetable</h3>
                    <p>
                        View your scheduled lectures
                        and academic sessions.
                    </p>
                    <a class="academic-link" href="${pageContext.request.contextPath}/student/timetable">View timetable <span aria-hidden="true">→</span></a>
                </article>

                <article class="dashboard-panel">
                    <h3>Attendance Overview</h3>
                    <p>
                        Review your attendance
                        and participation records.
                    </p>
                    <a class="academic-link" href="${pageContext.request.contextPath}/student/attendance">View attendance <span aria-hidden="true">→</span></a>
                </article>

                <article class="dashboard-panel">
                    <h3>Exam Results</h3>
                    <p>
                        View your assessment scores
                        and examination results.
                    </p>
                    <a class="academic-link" href="${pageContext.request.contextPath}/student/reports">View results <span aria-hidden="true">→</span></a>
                </article>

                <article class="dashboard-panel">
                    <h3>Correction Requests</h3>
                    <p>
                        Submit and track requests to correct academic records.
                    </p>
                    <a class="academic-link" href="${pageContext.request.contextPath}/student/correction-requests">View correction requests <span aria-hidden="true">→</span></a>
                </article>

            </div>
        </section>

<p id="studentDashboardStatus" role="status" aria-live="polite">Loading academic overview…</p>
<script src="${pageContext.request.contextPath}/assets/js/student-dashboard.js"></script>
<script defer src="${pageContext.request.contextPath}/assets/js/overview.js"></script>
<%@ include file="../common/footer.jsp" %>
