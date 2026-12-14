package com.mca.dashboard.controller;

import com.mca.dashboard.dao.CorrectionRequestDAO;
import com.mca.dashboard.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/student/api/correction-requests")
public class StudentCorrectionApiServlet extends HttpServlet {
  private final CorrectionRequestDAO dao = new CorrectionRequestDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    long userId = ((Number) req.getSession(false).getAttribute("userId")).longValue();
    try {
      res.setContentType("application/json;charset=UTF-8");
      res.setHeader("Cache-Control", "no-store");
      res.getWriter().write(JsonUtil.stringify(dao.listForStudent(userId)));
    } catch (Exception e) {
      throw new ServletException("Correction request history could not be loaded.", e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    long userId = ((Number) req.getSession(false).getAttribute("userId")).longValue();
    try {
      String raw = req.getParameter("relatedRecordId");
      Long related = raw == null || raw.isBlank() ? null : Long.valueOf(raw);
      long id =
          dao.submit(
              userId,
              Long.parseLong(required(req, "enrollmentId")),
              required(req, "type").toUpperCase(java.util.Locale.ROOT),
              related,
              req.getParameter("requestedValue"),
              required(req, "reason"));
      res.setStatus(HttpServletResponse.SC_CREATED);
      res.setContentType("application/json;charset=UTF-8");
      res.getWriter().write("{\"id\":" + id + ",\"status\":\"PENDING\"}");
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (Exception e) {
      throw new ServletException("Correction request could not be submitted.", e);
    }
  }

  private String required(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    if (v == null || v.isBlank()) throw new IllegalArgumentException(n + " is required.");
    return v.trim();
  }
}
