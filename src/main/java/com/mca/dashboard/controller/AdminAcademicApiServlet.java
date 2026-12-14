package com.mca.dashboard.controller;

import com.mca.dashboard.dao.AcademicReadDAO;
import com.mca.dashboard.dao.AdminAcademicDAO;
import com.mca.dashboard.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;

/** Admin-only POST API for creating accounts and academic master records. */
@WebServlet("/admin/api/*")
public class AdminAcademicApiServlet extends HttpServlet {
  private final AdminAcademicDAO dao = new AdminAcademicDAO();
  private final AcademicReadDAO readDao = new AcademicReadDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    String key = req.getPathInfo() == null ? "" : req.getPathInfo().replaceFirst("^/", "");
    try {
      res.setContentType("application/json;charset=UTF-8");
      res.setHeader("Cache-Control", "no-store");
      res.getWriter().write(JsonUtil.stringify(readDao.adminList(key)));
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
    } catch (Exception e) {
      throw new ServletException("Admin list could not be loaded.", e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    String action = req.getPathInfo() == null ? "" : req.getPathInfo().replaceFirst("^/", "");
    try {
      long id =
          switch (action) {
            case "timetable" ->
                new com.mca.dashboard.dao.TimetableDAO()
                    .addAdminEntry(
                        number(req, "teacherAssignmentId"),
                        p(req, "dayOfWeek").toUpperCase(java.util.Locale.ROOT),
                        java.sql.Time.valueOf(java.time.LocalTime.parse(p(req, "startTime"))),
                        java.sql.Time.valueOf(java.time.LocalTime.parse(p(req, "endTime"))),
                        optional(req, "room"),
                        date(req, "effectiveFrom"),
                        dateOptional(req, "effectiveTo"));
            case "students" ->
                dao.createStudent(
                    p(req, "username"),
                    p(req, "password"),
                    p(req, "fullName"),
                    optional(req, "email"),
                    p(req, "admissionNumber"),
                    dateOptional(req, "dateOfBirth"),
                    optional(req, "phone"));
            case "teachers" ->
                dao.createTeacher(
                    p(req, "username"),
                    p(req, "password"),
                    p(req, "fullName"),
                    optional(req, "email"),
                    p(req, "employeeNumber"),
                    optional(req, "phone"),
                    optional(req, "designation"));
            case "classes" ->
                dao.createClass(
                    p(req, "classCode"),
                    p(req, "className"),
                    p(req, "programName"),
                    Integer.parseInt(p(req, "yearLevel")),
                    optional(req, "section"));
            case "subjects" ->
                dao.createSubject(
                    p(req, "subjectCode"),
                    p(req, "subjectName"),
                    new BigDecimal(p(req, "credits")));
            case "terms" ->
                dao.createTerm(
                    p(req, "termName"),
                    p(req, "academicYear"),
                    date(req, "startDate"),
                    date(req, "endDate"),
                    p(req, "status"));
            case "enrollments" ->
                dao.enrollStudent(
                    number(req, "studentId"),
                    number(req, "classId"),
                    number(req, "academicTermId"),
                    optional(req, "rollNumber"),
                    date(req, "enrollmentDate"));
            case "class-subjects" ->
                dao.offerSubject(
                    number(req, "classId"),
                    number(req, "subjectId"),
                    number(req, "academicTermId"));
            case "teacher-assignments" ->
                dao.assignTeacher(number(req, "teacherId"), number(req, "classSubjectId"));
            default -> {
              res.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown admin action.");
              yield -1;
            }
          };
      if (id < 0) return;
      res.setStatus(HttpServletResponse.SC_CREATED);
      res.setContentType("application/json;charset=UTF-8");
      res.getWriter().write("{\"id\":" + id + ",\"created\":true}");
    } catch (IllegalArgumentException | java.time.DateTimeException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (SQLException e) {
      if (e.getErrorCode() == 1062) {
        res.sendError(
            HttpServletResponse.SC_CONFLICT,
            "A record with one or more of these unique values already exists.");
      } else {
        throw new ServletException("Admin academic operation failed.", e);
      }
    } catch (Exception e) {
      throw new ServletException("Admin academic operation failed.", e);
    }
  }

  private String p(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    if (v == null || v.isBlank()) throw new IllegalArgumentException(n + " is required.");
    return "password".equals(n) ? v : v.trim();
  }

  private String optional(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    return v == null || v.isBlank() ? null : v.trim();
  }

  private long number(HttpServletRequest r, String n) {
    return Long.parseLong(p(r, n));
  }

  private Date date(HttpServletRequest r, String n) {
    return Date.valueOf(java.time.LocalDate.parse(p(r, n)));
  }

  private Date dateOptional(HttpServletRequest r, String n) {
    String v = optional(r, n);
    return v == null ? null : Date.valueOf(java.time.LocalDate.parse(v));
  }
}
