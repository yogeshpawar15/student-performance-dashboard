<aside class="sidebar" id="sidebar" aria-label="Sidebar">
    <div class="sidebar-brand"><h2>SPD Portal</h2><p>Student Performance Dashboard</p></div>
    <nav aria-label="Main navigation">
        <span class="sidebar-section">NAVIGATION</span>
        <% String spdRole = String.valueOf(session.getAttribute("role")); %>
        <% if ("ADMIN".equals(spdRole)) { %>
        <a class="nav-item" href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
        <span class="nav-item" aria-disabled="true">Timetable management (pending)</span>
        <% } else if ("TEACHER".equals(spdRole)) { %>
        <a class="nav-item" href="${pageContext.request.contextPath}/teacher/dashboard">Dashboard</a>
        <span class="nav-item" aria-disabled="true">Timetable (pending)</span>
        <% } else if ("STUDENT".equals(spdRole)) { %>
        <a class="nav-item" href="${pageContext.request.contextPath}/student/dashboard">Dashboard</a>
        <span class="nav-item" aria-disabled="true">Timetable (pending)</span>
        <span class="nav-item" aria-disabled="true">Attendance (pending)</span>
        <span class="nav-item" aria-disabled="true">Reports (pending)</span>
        <span class="nav-item" aria-disabled="true">Correction Requests (pending)</span>
        <% } else { %>
        <span class="nav-item" aria-disabled="true">Navigation unavailable</span>
        <% } %>
    </nav>
</aside>
