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
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter(urlPatterns = "/*")
public class CSRFFilter implements Filter {

  private static final String TOKEN_ATTRIBUTE = "csrfToken";
  private static final SecureRandom RANDOM = new SecureRandom();

  private String generateToken() {
    byte[] bytes = new byte[32];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;

    req.setCharacterEncoding("UTF-8");
    res.setHeader("Cache-Control", "no-store");
    res.setHeader("X-Content-Type-Options", "nosniff");
    res.setHeader("X-Frame-Options", "DENY");
    String path = req.getServletPath();
    boolean api = path.contains("/api") || path.contains("/update");
    if (api) {
      res =
          new jakarta.servlet.http.HttpServletResponseWrapper(res) {
            public void sendError(int code) throws IOException {
              sendError(code, "Operation failed.");
            }

            public void sendError(int code, String message) throws IOException {
              resetBuffer();
              setStatus(code);
              setContentType("application/json;charset=UTF-8");
              getWriter()
                  .write(
                      com.mca.dashboard.util.JsonUtil.stringify(
                          java.util.Map.of("error", message)));
            }
          };
    }
    // Create a session and CSRF token for the login page
    HttpSession session = req.getSession(true);

    if (session.getAttribute(TOKEN_ATTRIBUTE) == null) {
      session.setAttribute(TOKEN_ATTRIBUTE, generateToken());
    }

    // Validate POST requests
    if ("POST".equalsIgnoreCase(req.getMethod())) {

      String expected = (String) session.getAttribute(TOKEN_ATTRIBUTE);

      String actual = req.getParameter(TOKEN_ATTRIBUTE);

      if (expected == null
          || actual == null
          || !MessageDigest.isEqual(
              expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
              actual.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {

        res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
        return;
      }
    }

    try {
      if (api && "POST".equals(req.getMethod())) {
        for (var e : req.getParameterMap().entrySet()) {
          if (e.getValue().length != 1 && !"attendance".equals(e.getKey()))
            throw new IllegalArgumentException("Duplicate field.");
          for (String v : e.getValue()) com.mca.dashboard.service.Validation.check(e.getKey(), v);
        }
      }
      chain.doFilter(request, res);
    } catch (Exception failure) {
      Throwable cause = failure;
      while (cause.getCause() != null && cause.getCause() != cause) cause = cause.getCause();
      int code = 500;
      if (cause instanceof SecurityException) code = 403;
      if (cause instanceof java.util.NoSuchElementException) code = 404;
      if (cause instanceof IllegalStateException) code = 409;
      if (cause instanceof IllegalArgumentException || cause instanceof java.time.DateTimeException)
        code = 400;
      if (cause instanceof java.sql.SQLException sql) {
        if (sql.getErrorCode() == 1062 || sql.getErrorCode() == 1451) code = 409;
        if (java.util.Set.of(1452, 3819, 1265, 1406, 1264, 1292).contains(sql.getErrorCode()))
          code = 400;
      }
      if (!res.isCommitted())
        res.sendError(
            code,
            switch (code) {
              case 403 -> "Access denied.";
              case 404 -> "Record not found.";
              case 409 -> "Conflict. Check schedule, duplicate values or record status.";
              case 400 -> "Check field values, dates and linked records.";
              default -> "Unable to complete the operation.";
            });
    }
  }
}
