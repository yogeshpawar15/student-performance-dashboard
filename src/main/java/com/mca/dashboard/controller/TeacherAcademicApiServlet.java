package com.mca.dashboard.controller;

import com.mca.dashboard.dao.AcademicReadDAO;
import com.mca.dashboard.dao.AssessmentDAO;
import com.mca.dashboard.dao.AttendanceDAO;
import com.mca.dashboard.dao.ReportDAO;
import com.mca.dashboard.dao.TimetableDAO;
import com.mca.dashboard.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Teacher endpoints; DAOs enforce teacher-to-class-subject ownership. */
@WebServlet("/teacher/api/*")
public class TeacherAcademicApiServlet extends HttpServlet {
  private final AttendanceDAO attendance = new AttendanceDAO();
  private final AssessmentDAO assessments = new AssessmentDAO();
  private final TimetableDAO timetable = new TimetableDAO();
  private final AcademicReadDAO readDao = new AcademicReadDAO();
  private final ReportDAO reportDao = new ReportDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    String action = req.getPathInfo() == null ? "" : req.getPathInfo().replaceFirst("^/", "");
    long userId = ((Number) req.getSession(false).getAttribute("userId")).longValue();
    try {
      Object data;
      if ("classes".equals(action)) data = readDao.teacherClasses(userId);
      else if ("roster".equals(action)) {
        String classSubject = req.getParameter("classSubjectId");
        if (classSubject == null || classSubject.isBlank())
          throw new IllegalArgumentException("classSubjectId is required.");
        data = readDao.teacherRoster(userId, Long.parseLong(classSubject));
      } else if ("assessments".equals(action)) {
        String filter = req.getParameter("classSubjectId");
        Long classSubjectId = (filter == null || filter.isBlank()) ? null : Long.valueOf(filter);
        data = assessments.listAssessments(userId, classSubjectId);
      } else if ("timetable".equals(action)) {
        data = timetable.listForTeacher(userId);
      } else if ("attendance-history".equals(action)) {
        data = attendance.history(userId, num(req, "classSubjectId"));
      } else if ("gradebook".equals(action)) {
        String id = req.getParameter("assessmentId");
        if (id == null || id.isBlank())
          throw new IllegalArgumentException("assessmentId is required.");
        data = reportDao.teacherGradebook(userId, Long.parseLong(id));
      } else {
        res.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown teacher read resource.");
        return;
      }
      res.setContentType("application/json;charset=UTF-8");
      res.setHeader("Cache-Control", "no-store");
      res.getWriter().write(JsonUtil.stringify(data));
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (Exception e) {
      throw new ServletException("Teacher data could not be loaded.", e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    long userId = ((Number) req.getSession(false).getAttribute("userId")).longValue();
    String action = req.getPathInfo() == null ? "" : req.getPathInfo().replaceFirst("^/", "");
    try {
      long id =
          switch (action) {
            case "attendance-sessions" ->
                attendance.createSession(
                    userId,
                    num(req, "classSubjectId"),
                    Date.valueOf(java.time.LocalDate.parse(p(req, "date"))),
                    Integer.parseInt(p(req, "sessionNumber")),
                    opt(req, "topic"),
                    attendanceMap(req));
            case "assessments" ->
                assessments.createAssessment(
                    userId,
                    num(req, "classSubjectId"),
                    p(req, "name"),
                    p(req, "type"),
                    new BigDecimal(p(req, "maxMarks")),
                    Date.valueOf(java.time.LocalDate.parse(p(req, "assessmentDate"))));
            case "marks" -> {
              String markValue = opt(req, "marks");
              BigDecimal marks = markValue == null ? null : new BigDecimal(markValue);
              assessments.saveMark(
                  userId,
                  num(req, "assessmentId"),
                  num(req, "enrollmentId"),
                  marks,
                  opt(req, "remarks"));
              yield num(req, "assessmentId");
            }
            case "publish-assessment" -> {
              assessments.publish(userId, num(req, "assessmentId"));
              yield num(req, "assessmentId");
            }
            case "timetable" ->
                timetable.addEntry(
                    userId,
                    num(req, "teacherAssignmentId"),
                    p(req, "dayOfWeek").toUpperCase(Locale.ROOT),
                    time(req, "startTime"),
                    time(req, "endTime"),
                    opt(req, "room"),
                    Date.valueOf(java.time.LocalDate.parse(p(req, "effectiveFrom"))),
                    dateOpt(req, "effectiveTo"));
            default -> {
              res.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown teacher action.");
              yield -1;
            }
          };
      if (id < 0) return;
      res.setStatus(HttpServletResponse.SC_CREATED);
      res.setContentType("application/json;charset=UTF-8");
      res.getWriter().write("{\"id\":" + id + ",\"saved\":true}");
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (java.sql.SQLException e) {
      if (e.getErrorCode() == 1062) res.sendError(409, "Duplicate record.");
      else throw new ServletException("Teacher academic operation failed.", e);
    } catch (Exception e) {
      throw new ServletException("Teacher academic operation failed.", e);
    }
  }

  private Map<Long, String> attendanceMap(HttpServletRequest r) {
    Map<Long, String> map = new LinkedHashMap<>();
    String[] values = r.getParameterValues("attendance");
    if (values == null)
      throw new IllegalArgumentException(
          "At least one attendance entry is required (attendance=enrollmentId:STATUS).");
    for (String value : values) {
      String[] pair = value.split(":", 2);
      if (pair.length != 2)
        throw new IllegalArgumentException("Attendance entry must be enrollmentId:STATUS.");
      long id = Long.parseLong(pair[0]);
      if (map.put(id, pair[1].trim().toUpperCase()) != null)
        throw new IllegalArgumentException("Duplicate enrollment in attendance list.");
    }
    return map;
  }

  private String p(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    if (v == null || v.isBlank()) throw new IllegalArgumentException(n + " is required.");
    return v.trim();
  }

  private String opt(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    return v == null || v.isBlank() ? null : v.trim();
  }

  private long num(HttpServletRequest r, String n) {
    return Long.parseLong(p(r, n));
  }

  private Date dateOpt(HttpServletRequest r, String n) {
    String v = opt(r, n);
    return v == null ? null : Date.valueOf(java.time.LocalDate.parse(v));
  }

  private Time time(HttpServletRequest r, String n) {
    String value = p(r, n);
    if (value.matches("\\d{2}:\\d{2}")) value += ":00";
    try {
      return Time.valueOf(java.time.LocalTime.parse(value));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(n + " must use HH:mm or HH:mm:ss format.");
    }
  }
}
