
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%-- Page title: Student Attendance --%>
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

        <h2>Student Attendance</h2>

        <div class="topbar-actions"><button id="themeToggle" type="button">
            Toggle Theme
        </button><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"><button type="submit">Logout</button></form></div>
    </header>

    <main class="content" id="academicPage" data-kind="student-attendance" data-base="${pageContext.request.contextPath}">

        <!-- Welcome Section -->
        <section class="dashboard-welcome">
            <h1>My Attendance</h1>
            <p>
                View your attendance summary,
                subject-wise records and attendance history.
            </p>
        </section>
<section class="dashboard-panel"><label for="academicTerm">Academic term</label><select id="academicTerm"></select><p id="academicStatus" role="status"></p></section>


        <!-- Attendance Summary -->
        <section aria-labelledby="attendanceSummaryHeading">

            <h2 class="section-heading"
                id="attendanceSummaryHeading">
                Attendance Summary
            </h2>

            <div class="cards">

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Overall Attendance</h3>
                        <span class="stat-icon"
                              aria-hidden="true">📅</span>
                    </div>
                    <div class="stat-value">Not Available</div>
                    <div class="stat-description">
                        Loading data...
                    </div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Classes Attended</h3>
                        <span class="stat-icon"
                              aria-hidden="true">✅</span>
                    </div>
                    <div class="stat-value">Not Available</div>
                    <div class="stat-description">
                        Loading data...
                    </div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Total Classes</h3>
                        <span class="stat-icon"
                              aria-hidden="true">📚</span>
                    </div>
                    <div class="stat-value">Not Available</div>
                    <div class="stat-description">
                        Loading data...
                    </div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Classes Missed</h3>
                        <span class="stat-icon"
                              aria-hidden="true">📋</span>
                    </div>
                    <div class="stat-value">Not Available</div>
                    <div class="stat-description">
                        Loading data...
                    </div>
                </article>

            </div>
        </section>

        <!-- Attendance Details -->
        <section class="dashboard-section"
                 aria-labelledby="attendanceDetailsHeading">

            <h2 class="section-heading"
                id="attendanceDetailsHeading">
                Attendance Details
            </h2>

            <div class="dashboard-panels">

                <article class="dashboard-panel">
                    <h3>Subject-wise Attendance</h3>
                    <p>
                        Review attendance records
                        for individual subjects.
                    </p>
                    <div class="empty-state">
                        <p>
                            Subject-wise attendance
                            is not available yet.
                        </p>
                    </div>
                </article>

                <article class="dashboard-panel">
                    <h3>Attendance History</h3>
                    <p>
                        View your previous attendance
                        and absence records.
                    </p>
                    <div class="empty-state">
                        <p>
                            Attendance history
                            when records are available.
                        </p>
                    </div>
                </article>

            </div>
        </section>

<script src="${pageContext.request.contextPath}/assets/js/final-academic.js"></script>
<%@ include file="../common/footer.jsp" %>
