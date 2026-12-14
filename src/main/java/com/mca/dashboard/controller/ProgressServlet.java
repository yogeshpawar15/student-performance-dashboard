package com.mca.dashboard.controller;

import com.mca.dashboard.dao.ProgressDAO;
import com.mca.dashboard.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet({
  "/admin/progress",
  "/teacher/progress",
  "/student/progress",
  "/admin/api/progress",
  "/teacher/api/progress",
  "/student/api/progress",
  "/admin/settings",
  "/teacher/settings",
  "/student/settings"
})
public class ProgressServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse response)
      throws IOException, ServletException {
    if (!r.getServletPath().contains("/api/")) {
      r.getRequestDispatcher("/WEB-INF/jsp/common/progress.jsp").forward(r, response);
      return;
    }
    var session = r.getSession(false);
    try {
      var rows =
          new ProgressDAO()
              .rows(
                  (String) session.getAttribute("role"),
                  ((Number) session.getAttribute("userId")).longValue(),
                  "attendance".equals(r.getParameter("view")));
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write(JsonUtil.stringify(rows));
    } catch (java.sql.SQLException e) {
      throw new ServletException(e);
    }
  }
}
