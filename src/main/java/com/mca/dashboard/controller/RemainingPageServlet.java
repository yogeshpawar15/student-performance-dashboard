package com.mca.dashboard.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(
    urlPatterns = {
      "/student/profile",
      "/student/correction-requests",
      "/student/timetable",
      "/student/attendance",
      "/student/reports",
      "/teacher/timetable",
      "/teacher/correction-review",
      "/admin/correction-review"
    })
public class RemainingPageServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    String path = req.getServletPath();
    String jsp =
        switch (path) {
          case "/student/profile" -> "/WEB-INF/jsp/student/profile.jsp";
          case "/student/correction-requests" -> "/WEB-INF/jsp/student/correction-requests.jsp";
          case "/teacher/correction-review", "/admin/correction-review" ->
              "/WEB-INF/jsp/common/correction-review.jsp";
          case "/student/timetable" -> "/WEB-INF/jsp/student/timetable.jsp";
          case "/student/attendance" -> "/WEB-INF/jsp/student/attendance.jsp";
          case "/student/reports" -> "/WEB-INF/jsp/student/reports.jsp";
          case "/teacher/timetable" -> "/WEB-INF/jsp/teacher/timetable.jsp";
          default -> null;
        };
    if (jsp == null) {
      res.sendError(404);
      return;
    }
    res.setHeader("Cache-Control", "no-store");
    req.getRequestDispatcher(jsp).forward(req, res);
  }
}
