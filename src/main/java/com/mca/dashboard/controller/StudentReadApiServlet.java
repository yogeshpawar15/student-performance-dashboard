package com.mca.dashboard.controller;

import com.mca.dashboard.dao.AcademicReadDAO;
import com.mca.dashboard.dao.ReportDAO;
import com.mca.dashboard.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Student-owned read endpoints; IDs are resolved from the authenticated session. */
@WebServlet("/student/api/*")
public class StudentReadApiServlet extends HttpServlet {
  private final AcademicReadDAO readDao = new AcademicReadDAO();
  private final ReportDAO reports = new ReportDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    long userId = ((Number) req.getSession(false).getAttribute("userId")).longValue();
    String path = req.getPathInfo() == null ? "" : req.getPathInfo();
    try {
      Object data;
      String term = req.getParameter("termId");
      if ("/profile".equals(path)) {
        data = readDao.studentProfile(userId);
      } else if ("/terms".equals(path)) {
        data = readDao.studentTerms(userId);
      } else if ("/enrollments".equals(path)) {
        data = readDao.studentEnrollments(userId);
      } else if ("/timetable".equals(path)) {
        long termId = authorizedTerm(userId, term, res);
        if (termId < 0) return;
        data = readDao.studentTimetable(userId, termId);
      } else if ("/reports/attendance".equals(path)) {
        long termId = authorizedTerm(userId, term, res);
        if (termId < 0) return;
        data = reports.studentAttendanceSummary(userId, termId);
      } else if ("/reports/attendance/subjects".equals(path)) {
        long termId = authorizedTerm(userId, term, res);
        if (termId < 0) return;
        data = readDao.studentAttendanceBySubject(userId, termId);
      } else if ("/reports/attendance/history".equals(path)) {
        long termId = authorizedTerm(userId, term, res);
        if (termId < 0) return;
        data = readDao.studentAttendanceHistory(userId, termId);
      } else if ("/reports/marks".equals(path)) {
        long termId = authorizedTerm(userId, term, res);
        if (termId < 0) return;
        data = reports.studentMarks(userId, termId);
      } else {
        res.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown student read resource.");
        return;
      }
      res.setContentType("application/json;charset=UTF-8");
      res.setHeader("Cache-Control", "no-store");
      res.getWriter().write(JsonUtil.stringify(data));
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (Exception e) {
      throw new ServletException("Student data could not be loaded.", e);
    }
  }

  private long authorizedTerm(long userId, String raw, HttpServletResponse res) throws Exception {
    if (raw == null || raw.isBlank()) throw new IllegalArgumentException("termId is required.");
    long termId = Long.parseLong(raw);
    if (!readDao.hasStudentEnrollment(userId, termId)) {
      res.sendError(
          HttpServletResponse.SC_NOT_FOUND, "Academic term is not available for this student.");
      return -1;
    }
    return termId;
  }
}
