<%@ page import="com.mca.dashboard.dao.AdminDashboardDAO.*,java.util.List,java.util.Map,java.util.Locale" %>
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
          <%
            Map<String,Long> stats=(Map<String,Long>)request.getAttribute("attendanceOverview");
            long total=stats.get("records"), attended=stats.get("present")+stats.get("late");
            String[] labels={"Present","Late","Absent","Excused","Unmarked"};
            long[] counts={stats.get("present"),stats.get("late"),stats.get("absent"),stats.get("excused"),
                total-attended-stats.get("absent")-stats.get("excused")};
            List<Metric> grades=(List<Metric>)request.getAttribute("subjectMetrics");
            List<Metric> classes=(List<Metric>)request.getAttribute("classMetrics");
            long n=0; double sum=0;
            for(Metric m:grades){ n+=m.entries(); sum+=m.percent()*m.entries(); }
          %>
          <div class="insight-grid">
            <article class="dashboard-panel">
              <h3>Attendance Overview</h3>
              <p>Total attendance sessions · <strong>${attendanceOverview.sessions}</strong></p>
              <div class="roll-summary">
                <div class="roll-ring">
                  <svg viewBox="0 0 120 120" aria-hidden="true">
                    <circle cx="60" cy="60" r="51" stroke="var(--border)"/>
                    <% double start=0;
                       for(int i=0;i<counts.length;i++) if(counts[i]>0){
                         double part=100.0*counts[i]/total; %>
                      <circle cx="60" cy="60" r="51" pathLength="100" class="tone-<%=i%>"
                        stroke-dasharray="<%=part%> 100" stroke-dashoffset="<%=-start%>"/>
                    <% start+=part; } %>
                  </svg>
                  <div><strong><%=total==0?"—":String.format(Locale.ROOT,"%.1f%%",100.0*attended/total)%></strong>Attendance</div>
                </div>
                <dl class="roll-list">
                  <% for(int i=0;i<counts.length;i++){ %>
                  <dt><i class="tone-<%=i%>"></i><%=labels[i]%></dt><dd><%=counts[i]%></dd>
                  <% } %>
                </dl>
              </div>
              <% if(total==0){ %><p>No attendance records yet.</p><% } %>
              <details class="insight-more"><summary>How is attendance calculated?</summary>
                <p>Each student counts once per scheduled session across all terms. Present and late count toward attendance. Absent, excused and unmarked entries stay in the total.</p>
              </details>
              <% if(!classes.isEmpty()){ %>
              <details class="insight-more"><summary>Attendance by class</summary>
                <% for(Metric m:classes){ %><p><%=escapeHtml(m.label())%> · <%=String.format(Locale.ROOT,"%.1f%%",m.percent())%></p><% } %>
              </details><% } %>
            </article>
            <article class="dashboard-panel">
              <h3>Academic Performance</h3>
              <p>Average score by subject across all terms</p>
              <% if(n==0){ %><div class="grade-empty"><strong>No results published yet.</strong>
                 <p>Subject averages appear when published assessments have marks.</p></div>
              <% }else{ %>
                <div class="grade-average"><strong><%=String.format(Locale.ROOT,"%.1f%%",sum/n)%></strong>
                  Overall average · <%=n%> published <%=n==1?"score":"scores"%></div>
                <div class="grade-bars" tabindex="0" role="group" aria-label="Published subject scores">
                  <% for(Metric m:grades){ %>
                    <div class="grade-row"><span><%=escapeHtml(m.label())%></span>
                      <strong><%=String.format(Locale.ROOT,"%.1f%%",m.percent())%></strong>
                      <progress max="100" value="<%=m.percent()%>" aria-label="<%=escapeHtml(m.label())%>"></progress>
                    </div>
                  <% } %>
                </div>
              <% } %>
            </article>
          </div>
          <%
            List<Activity> feed=(List<Activity>)request.getAttribute("recentActivities");
            int pg=(Integer)request.getAttribute("activityPage");
            String home=request.getContextPath()+"/admin/dashboard";
          %>
          <article class="dashboard-panel event-panel" id="activities">
            <div class="event-head">
              <h3><%=pg==0?"Recent Activities":"All Activities"%></h3>
              <a href="<%=home%><%=pg==0?"?activities=1":""%>#activities"><%=pg==0?"View all activities":"Show recent activities"%></a>
            </div>
            <% if(feed.isEmpty()){ %><p>No activities to show.</p><% } %>
            <ul class="academic-events">
              <% for(Activity ev:feed.subList(0,Math.min(20,feed.size()))){
                 String path; switch(ev.category()){
                   case "people": path="M4 20v-2a6 5 0 0 1 12 0v2 M10 4a4 4 0 1 0 .01 0 M18 6v6m-3-3h6"; break;
                   case "calendar": path="M4 5h16v15H4z M4 10h16 M8 3v4 M16 3v4"; break;
                   case "approved": path="M4 12l5 5L20 6"; break;
                   case "rejected": path="M6 6l12 12M6 18L18 6"; break;
                   case "request": path="M3 4h18v13H9l-6 4z M7 9h10M7 13h6"; break;
                   default: path="M12 6Q7 3 3 5v14q5-2 9 1 4-3 9-1V5q-4-2-9 1v14"; break;
                 }; %>
                <li><svg class="event-<%=ev.category()%>" viewBox="0 0 24 24" aria-hidden="true"><path d="<%=path%>"/></svg>
                  <div><strong><%=escapeHtml(ev.title())%></strong><span><%=escapeHtml(ev.detail())%></span></div>
                  <span><%=escapeHtml(ev.date())%></span></li>
              <% } %>
            </ul>
            <% if(pg>0){ %><nav class="event-pages" aria-label="Activity pages">
              <% if(pg>1){ %><a href="<%=home%>?activities=<%=pg-1%>#activities">Newer</a><% } %>
              <span>Page <%=pg%></span>
              <% if(feed.size()>20){ %><a href="<%=home%>?activities=<%=pg+1%>#activities">Older</a><% } %>
            </nav><% } %>
          </article>
        </section>
<%@ include file="../common/footer.jsp" %>
