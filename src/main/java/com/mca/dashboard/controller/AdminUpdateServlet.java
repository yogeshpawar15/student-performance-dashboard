package com.mca.dashboard.controller;

import com.mca.dashboard.dao.AdminUpdateDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.Set;

/** Admin-only updates for students, teachers, classes, subjects and terms. */
@WebServlet("/admin/update/*")
public class AdminUpdateServlet extends HttpServlet {
  private static final Set<String> RESOURCES =
      Set.of("students", "teachers", "classes", "subjects", "terms");
  private final AdminUpdateDAO dao = new AdminUpdateDAO();

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws ServletException, IOException {
    String resource = req.getPathInfo() == null ? "" : req.getPathInfo().replaceFirst("^/", "");
    if (!RESOURCES.contains(resource)) {
      res.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown update resource.");
      return;
    }
    try {
      long id = number(req, "id");
      boolean updated =
          switch (resource) {
            case "students" ->
                dao.updateStudent(
                    id,
                    required(req, "fullName"),
                    optional(req, "email"),
                    required(req, "admissionNumber"),
                    dateOptional(req, "dateOfBirth"),
                    optional(req, "phone"));
            case "teachers" ->
                dao.updateTeacher(
                    id,
                    required(req, "fullName"),
                    optional(req, "email"),
                    required(req, "employeeNumber"),
                    optional(req, "phone"),
                    optional(req, "designation"));
            case "classes" ->
                dao.updateClass(
                    id,
                    required(req, "classCode"),
                    required(req, "className"),
                    required(req, "programName"),
                    Integer.parseInt(required(req, "yearLevel")),
                    optional(req, "section"));
            case "subjects" ->
                dao.updateSubject(
                    id,
                    required(req, "subjectCode"),
                    required(req, "subjectName"),
                    new BigDecimal(required(req, "credits")));
            case "terms" ->
                dao.updateTerm(
                    id,
                    required(req, "termName"),
                    required(req, "academicYear"),
                    Date.valueOf(java.time.LocalDate.parse(required(req, "startDate"))),
                    Date.valueOf(java.time.LocalDate.parse(required(req, "endDate"))),
                    required(req, "status").toUpperCase(java.util.Locale.ROOT));
            default -> false;
          };
      if (!updated) {
        res.sendError(HttpServletResponse.SC_NOT_FOUND, "Record was not found.");
        return;
      }
      res.setHeader("Cache-Control", "no-store");
      res.setContentType("application/json;charset=UTF-8");
      res.getWriter().write("{\"id\":" + id + ",\"updated\":true}");
    } catch (IllegalArgumentException e) {
      res.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    } catch (SQLException e) {
      if (e.getErrorCode() == 1062)
        res.sendError(
            HttpServletResponse.SC_CONFLICT,
            "A record with one or more of these unique values already exists.");
      else throw new ServletException("Admin update operation failed.");
    } catch (Exception e) {
      throw new ServletException("Admin update operation failed.", e);
    }
  }

  private String required(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    if (v == null || v.isBlank()) throw new IllegalArgumentException(n + " is required.");
    return v.trim();
  }

  private String optional(HttpServletRequest r, String n) {
    String v = r.getParameter(n);
    return v == null || v.isBlank() ? null : v.trim();
  }

  private long number(HttpServletRequest r, String n) {
    return Long.parseLong(required(r, n));
  }

  private Date dateOptional(HttpServletRequest r, String n) {
    String v = optional(r, n);
    return v == null ? null : Date.valueOf(java.time.LocalDate.parse(v));
  }
}
