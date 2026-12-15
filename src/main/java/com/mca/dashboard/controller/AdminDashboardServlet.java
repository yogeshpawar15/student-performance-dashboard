package com.mca.dashboard.controller;

import com.mca.dashboard.dao.AdminDashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

  private AdminDashboardDAO dashboardDAO;

  @Override
  public void init() throws ServletException {
    dashboardDAO = new AdminDashboardDAO();
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    try {
      Map<String, Integer> statistics = dashboardDAO.getDashboardStatistics();
      statistics.forEach(request::setAttribute);

      request.setAttribute("totalStudents", statistics.get("totalStudents"));

      request.setAttribute("totalTeachers", statistics.get("totalTeachers"));

      request.setAttribute("totalClasses", statistics.get("totalClasses"));

      request.setAttribute("totalSubjects", statistics.get("totalSubjects"));

      request.setAttribute("attendanceOverview", dashboardDAO.getAttendanceOverview());
      int activityPage = 0;
      String page = request.getParameter("activities");
      if (page != null && page.matches("[1-9][0-9]{0,8}")) activityPage = Integer.parseInt(page);
      request.setAttribute("activityPage",activityPage);
      request.setAttribute("recentActivities",dashboardDAO.activities(activityPage));
      request.setAttribute("subjectMetrics",dashboardDAO.breakdown(false));
      request.setAttribute("classMetrics",dashboardDAO.breakdown(true));
      request.getRequestDispatcher("/WEB-INF/jsp/admin/dashboard.jsp").forward(request, response);

    } catch (SQLException e) {
      throw new ServletException("Unable to load admin dashboard statistics.", e);
    }
  }
}
