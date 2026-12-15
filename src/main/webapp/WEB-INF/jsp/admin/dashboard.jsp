<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
%>
<%
    String adminName = (String) session.getAttribute("fullName");
    String adminUsername = (String) session.getAttribute("username");

    if (adminName == null || adminName.trim().isEmpty()) {
        adminName = adminUsername != null ? adminUsername : "Admin";
    }
%>

<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>

<div class="main-content">
    <header class="topbar">
        <button class="menu-toggle"
                id="menuToggle"
                type="button"
                aria-label="Toggle sidebar"
                aria-controls="sidebar"
                aria-expanded="false">
            Menu
        </button>

        <h2>Admin Dashboard</h2>

        <div class="topbar-actions">
            <button id="themeToggle" type="button">Toggle Theme</button>

            <form action="${pageContext.request.contextPath}/logout" method="post">
                <input type="hidden"
                       name="csrfToken"
                       value="${sessionScope.csrfToken}" />
                <button type="submit">Logout</button>
            </form>
        </div>
    </header>

    <main class="content">
        <section class="dashboard-welcome campus-banner"><span class="campus-date"></span>
            <h1>Welcome, <%= escapeHtml(adminName) %>!</h1>
            <p>Manage your institution's academic activities from one place.</p>
        </section>

        <section aria-label="Dashboard statistics">
            <h2 class="section-heading">Dashboard Overview <small>${activeTerms} active terms · ${pending} pending corrections</small></h2>

            <div class="cards">
                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Total Students</h3>
                    </div>
                    <p class="stat-value"><%= request.getAttribute("totalStudents") != null ? request.getAttribute("totalStudents") : 0 %></p>
                    <div class="stat-description">${activeStudents} active</div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Total Teachers</h3>
                    </div>
                    <p class="stat-value"><%= request.getAttribute("totalTeachers") != null ? request.getAttribute("totalTeachers") : 0 %></p>
                    <div class="stat-description">${activeTeachers} active</div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Total Classes</h3>
                    </div>
                    <p class="stat-value"><%= request.getAttribute("totalClasses") != null ? request.getAttribute("totalClasses") : 0 %></p>
                    <div class="stat-description">Academic classes configured</div>
                </article>

                <article class="card stat-card">
                    <div class="stat-card-header">
                        <h3>Total Subjects</h3>
                    </div>
                    <p class="stat-value"><%= request.getAttribute("totalSubjects") != null ? request.getAttribute("totalSubjects") : 0 %></p>
                    <div class="stat-description">Subjects configured</div>
                </article>
            </div>
        </section>

        <section class="dashboard-section" aria-label="Academic overview">
            <h2 class="section-heading">Academic Overview</h2>

            <div class="dashboard-panels">
                <article class="dashboard-panel">
                    <h3>Attendance Overview</h3>
                    <p>All recorded sessions and attendance marks across terms.</p>
                    <dl class="attendance-summary">
                        <dt>Sessions</dt><dd>${attendanceOverview.sessions}</dd>
                        <dt>Present marks</dt><dd>${attendanceOverview.present}</dd>
                        <dt>Absent marks</dt><dd>${attendanceOverview.absent}</dd>
                        <dt>Late marks</dt><dd>${attendanceOverview.late}</dd>
                        <dt>Excused marks</dt><dd>${attendanceOverview.excused}</dd>
                    </dl>
                    <% java.util.Map<?,?> overview=(java.util.Map<?,?>)request.getAttribute("attendanceOverview");
                       if(overview==null)overview=java.util.Map.of("records",0L,"present",0L,"late",0L);
                       long records=((Number)overview.get("records")).longValue();
                       long eligible=records; %>
                    <p>Attendance rate: <strong><%= eligible==0 ? "N/A" : String.format(java.util.Locale.ROOT,"%.1f%%",100.0*((Long)overview.get("present")+(Long)overview.get("late"))/eligible) %></strong></p>
                    <% if (eligible > 0) { %>
                    <progress class="attendance-meter" aria-label="Attendance rate" max="100" value="<%= 100.0*((Long)overview.get("present")+(Long)overview.get("late"))/eligible %>"></progress>
                    <% } %>
                    <p>Present or late divided by all scheduled student sessions, including excused and missing entries.</p>
                    <% if(records==0){ %><div class="empty-state">No attendance records yet.</div><% } %>
                </article>

                <article class="dashboard-panel">
                    <h3>Recent Activities</h3>
                    <p>Latest recorded creation events (not a full audit history).</p>
                    <% java.util.List<?> activities=(java.util.List<?>)request.getAttribute("recentActivities");
                       if(activities==null||activities.isEmpty()){ %><div class="empty-state">No academic activities yet.</div><% } else { %>
                    <ul class="recent-activities"><% for(Object activity:activities){ %><li><%= escapeHtml(String.valueOf(activity)) %></li><% } %></ul>
                    <% } %>
                </article>
            </div>
        </section>

<script defer src="${pageContext.request.contextPath}/assets/js/overview.js"></script>
<%@ include file="../common/footer.jsp" %>
