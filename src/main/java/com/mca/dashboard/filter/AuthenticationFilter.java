package com.mca.dashboard.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/admin/*", "/teacher/*", "/student/*"})
public class AuthenticationFilter implements Filter {

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    HttpSession session = httpRequest.getSession(false);

    if (session == null || session.getAttribute("userId") == null) {
      if (httpRequest.getServletPath().contains("/api")
          || httpRequest.getServletPath().contains("/update")) {
        httpResponse.sendError(401);
        return;
      }
      httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
      return;
    }

    String role = (String) session.getAttribute("role");
    String path = httpRequest.getServletPath();

    boolean authorized =
        (path.startsWith("/admin/") && "ADMIN".equals(role))
            || (path.startsWith("/teacher/") && "TEACHER".equals(role))
            || (path.startsWith("/student/") && "STUDENT".equals(role));

    if (!authorized) {
      httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }

    try (var c = com.mca.dashboard.util.DBConnection.getConnection();
        var ps =
            c.prepareStatement(
                "SELECT 1 FROM users WHERE user_id=? AND role=? AND account_status='ACTIVE'")) {
      ps.setObject(1, session.getAttribute("userId"));
      ps.setString(2, role);
      try (var rs = ps.executeQuery()) {
        if (!rs.next()) {
          session.invalidate();
          httpResponse.sendError(403);
          return;
        }
      }
    } catch (java.sql.SQLException ex) {
      httpResponse.sendError(503);
      return;
    }
    chain.doFilter(request, response);
  }
}
