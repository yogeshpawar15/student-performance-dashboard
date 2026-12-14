package com.mca.dashboard.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

@WebServlet("/admin/manage/*")
public class AdminManagementServlet extends HttpServlet {
  private static final Set<String> RESOURCES =
      Set.of(
          "students",
          "teachers",
          "classes",
          "subjects",
          "terms",
          "enrollments",
          "class-subjects",
          "teacher-assignments",
          "timetable");

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException, ServletException {
    String path = req.getPathInfo();
    String key = path == null ? "" : path.substring(1);
    if (!RESOURCES.contains(key)) {
      res.sendError(404);
      return;
    }
    res.setHeader("Cache-Control", "no-store");
    req.setAttribute("managementResource", key);
    req.getRequestDispatcher("/WEB-INF/jsp/admin/management.jsp").forward(req, res);
  }
}
