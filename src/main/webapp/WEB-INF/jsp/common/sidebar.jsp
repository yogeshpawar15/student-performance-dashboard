<aside class="sidebar" id="sidebar" aria-label="Sidebar">
    <div class="sidebar-brand"><img src="${pageContext.request.contextPath}/assets/images/mark.svg" alt="" width="39" height="39"><div><h2>SPD Portal</h2><p>Academic workspace</p></div></div>
    <nav aria-label="Main navigation">
        <span class="sidebar-section">NAVIGATION</span>
        <% String spdRole = String.valueOf(session.getAttribute("role")); %>
        <% if ("ADMIN".equals(spdRole)) { %>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/students">Students</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/teachers">Teachers</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/classes">Classes</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/subjects">Subjects</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/terms">Academic Terms</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/enrollments">Enrollments</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/class-subjects">Class-Subject Mapping</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/teacher-assignments">Teacher Assignments</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/manage/timetable">Timetable Management</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/correction-review">Correction Review</a>
        <% } else if ("TEACHER".equals(spdRole)) { %>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/dashboard">Dashboard</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/dashboard#assigned-classes">Assigned Classes</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/attendance">Attendance &amp; Roster</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/assessments">Assessments</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/marks">Marks Entry</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/timetable">Timetable</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/correction-review">Correction Review</a>
        <% } else if ("STUDENT".equals(spdRole)) { %>
        <a class="nav-item" href="${pageContext.request.contextPath}/student/dashboard">Dashboard</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/student/profile">Profile</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/student/timetable">Timetable</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/student/attendance">Attendance</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/student/reports">Reports</a>
        <a class="nav-item" href="${pageContext.request.contextPath}/student/correction-requests">Correction Requests</a>
        <% } else { %>
        <span class="nav-item" aria-disabled="true">Navigation unavailable</span>
        <% } %>
    </nav>
    <% if ("ADMIN".equals(spdRole) || "TEACHER".equals(spdRole) || "STUDENT".equals(spdRole)) { %>
    <a class="nav-item" href="${pageContext.request.contextPath}/<%= spdRole.toLowerCase(java.util.Locale.ROOT) %>/progress?view=attendance">Attendance history</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/<%= spdRole.toLowerCase(java.util.Locale.ROOT) %>/progress">Results &amp; performance</a>
    <a class="nav-item" href="${pageContext.request.contextPath}/<%= spdRole.toLowerCase(java.util.Locale.ROOT) %>/settings">Account settings</a>
    <div class="sidebar-account">
        <span class="sidebar-section"><%= spdRole %> ACCOUNT</span>
        <form action="${pageContext.request.contextPath}/logout" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <button class="sidebar-logout" type="submit">Sign out</button>
        </form>
    </div>
    <% } %>
</aside>
