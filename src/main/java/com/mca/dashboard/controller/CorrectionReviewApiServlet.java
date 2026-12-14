package com.mca.dashboard.controller;

import com.mca.dashboard.dao.CorrectionRequestDAO;
import com.mca.dashboard.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/teacher/api/correction-review", "/admin/api/correction-review"})
public class CorrectionReviewApiServlet extends HttpServlet {
  private final CorrectionRequestDAO dao = new CorrectionRequestDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    long userId = ((Number) req.getSession(false).getAttribute("userId")).longValue();
    try {
      res.setContentType("application/json;charset=UTF-8");
      res.setHeader("Cache-Control", "no-store");
      res.getWriter().write(JsonUtil.stringify(dao.listPendingForReviewer(userId)));
    } catch (Exception e) {
      throw new ServletException("Correction requests could not be loaded.", e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    long userId = ((Number) req.getSession(false).getAttribute("userId")).longValue();
    try {
      long id = Long.parseLong(required(req, "requestId"));
      String decision = required(req, "decision").toUpperCase(java.util.Locale.ROOT);
      if (!"APPROVE".equals(decision) && !"REJECT".equals(decision))
        throw new IllegalArgumentException("Decision must be APPROVE or REJECT.");
      boolean approve = "APPROVE".equals(decision);
      dao.review(userId, id, approve, req.getParameter("comment"));
      res.setHeader("Cache-Control", "no-store");
      res.setContentType("application/json;charset=UTF-8");
      res.getWriter()
          .write("{\"id\":" + id + ",\"status\":\"" + (approve ? "APPROVED" : "REJECTED") + "\"}");
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (Exception e) {
      throw new ServletException("Correction request could not be reviewed.", e);
    }
  }

  private String required(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    if (v == null || v.isBlank()) throw new IllegalArgumentException(n + " is required.");
    return v.trim();
  }
}
