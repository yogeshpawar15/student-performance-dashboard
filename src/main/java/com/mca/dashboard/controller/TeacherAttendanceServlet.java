package com.mca.dashboard.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/teacher/attendance")
public class TeacherAttendanceServlet extends HttpServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    res.setHeader("Cache-Control", "no-store");
    req.getRequestDispatcher("/WEB-INF/jsp/teacher/attendance.jsp").forward(req, res);
  }
}
