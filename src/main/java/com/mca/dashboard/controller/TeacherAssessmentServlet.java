package com.mca.dashboard.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/teacher/assessments")
public class TeacherAssessmentServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {

    res.setHeader("Cache-Control", "no-store");

    req.getRequestDispatcher("/WEB-INF/jsp/teacher/assessments.jsp").forward(req, res);
  }
}
