package com.mca.dashboard.controller;

import com.mca.dashboard.dao.UserDAO;
import com.mca.dashboard.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

  private final UserDAO userDAO = new UserDAO();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String username = request.getParameter("username");
    String password = request.getParameter("password");
    String loginRole = request.getParameter("loginRole");
    if (!"STUDENT".equals(loginRole)
        && !"TEACHER".equals(loginRole)
        && !"ADMIN".equals(loginRole)) {
      request.setAttribute("error", "Select a valid account type.");
      request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
      return;
    }

    if (username == null || username.isBlank() || password == null || password.isBlank()) {

      request.setAttribute("error", "Username and password are required.");
      request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
      return;
    }

    try {
      User user = userDAO.login(username.trim(), password);

      if (user == null || !loginRole.equals(user.getRole())) {
        request.setAttribute("error", "Invalid credentials, account type or inactive account.");
        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
        return;
      }

      HttpSession session = request.getSession(false);
      if (session == null) {
        session = request.getSession(true);
      }

      request.changeSessionId();

      session = request.getSession(true);
      session.setAttribute("userId", user.getUserId());
      session.setAttribute("username", user.getUsername());
      session.setAttribute("fullName", user.getFullName());
      session.setAttribute("role", user.getRole());

      switch (user.getRole()) {
        case "ADMIN" -> response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        case "TEACHER" -> response.sendRedirect(request.getContextPath() + "/teacher/dashboard");
        case "STUDENT" -> response.sendRedirect(request.getContextPath() + "/student/dashboard");
        default -> {
          session.invalidate();
          response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
      }

    } catch (Exception e) {
      throw new ServletException("Login failed.", e);
    }
  }
}
