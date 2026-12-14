package com.mca.dashboard.controller;

import com.mca.dashboard.dao.RoleDashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Role dashboards render JSP pages. Dashboard statistics are available through separate JSON API
 * endpoints.
 */
@WebServlet(
    urlPatterns = {
      "/teacher/dashboard",
      "/student/dashboard",
      "/teacher/api/dashboard",
      "/student/api/dashboard"
    })
public class RoleDashboardServlet extends HttpServlet {

  private final RoleDashboardDAO dao = new RoleDashboardDAO();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    HttpSession session = request.getSession(false);

    if (session == null) {
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
      return;
    }

    String role = (String) session.getAttribute("role");
    Object rawUserId = session.getAttribute("userId");

    if (!(rawUserId instanceof Number)) {
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
      return;
    }

    String path = request.getServletPath();

    boolean teacherPath = path.startsWith("/teacher/");
    boolean studentPath = path.startsWith("/student/");

    if (teacherPath && !"TEACHER".equals(role) || studentPath && !"STUDENT".equals(role)) {
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }

    long userId = ((Number) rawUserId).longValue();

    // Render the dashboard UI.
    if ("/teacher/dashboard".equals(path)) {
      try {
        dao.getTeacherStats(userId).forEach(request::setAttribute);
      } catch (SQLException ex) {
        throw new ServletException(ex);
      }
      request.getRequestDispatcher("/WEB-INF/jsp/teacher/dashboard.jsp").forward(request, response);
      return;
    }

    if ("/student/dashboard".equals(path)) {
      request.getRequestDispatcher("/WEB-INF/jsp/student/dashboard.jsp").forward(request, response);
      return;
    }

    // Return dashboard statistics as JSON.
    try {
      Map<String, Object> stats =
          "TEACHER".equals(role) ? dao.getTeacherStats(userId) : dao.getStudentStats(userId);

      response.setContentType("application/json;charset=UTF-8");
      response.setHeader("Cache-Control", "no-store");
      response.getWriter().write(toJson(stats));

    } catch (SQLException e) {
      throw new ServletException("Unable to load role dashboard data.", e);
    }
  }

  private String toJson(Map<String, Object> values) {
    StringBuilder json = new StringBuilder("{");
    boolean first = true;

    for (Map.Entry<String, Object> entry : values.entrySet()) {
      if (!first) {
        json.append(',');
      }

      first = false;
      json.append('"').append(entry.getKey()).append("\":").append(entry.getValue());
    }

    return json.append('}').toString();
  }
}
