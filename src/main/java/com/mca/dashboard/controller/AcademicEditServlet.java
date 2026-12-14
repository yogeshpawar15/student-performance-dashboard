package com.mca.dashboard.controller;

import com.mca.dashboard.dao.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet({
  "/admin/update/timetable",
  "/teacher/update/timetable",
  "/teacher/update/attendance",
  "/teacher/update/assessments",
  "/admin/update/enrollments",
  "/admin/update/class-subjects",
  "/admin/update/teacher-assignments",
  "/admin/update/account",
  "/admin/update/password",
  "/teacher/update/password",
  "/student/update/password"
})
public class AcademicEditServlet extends HttpServlet {
  @Override
  protected void doPost(HttpServletRequest r, HttpServletResponse response)
      throws IOException, jakarta.servlet.ServletException {
    String path = r.getServletPath(), op = path.substring(path.lastIndexOf('/') + 1);
    long user = ((Number) r.getSession(false).getAttribute("userId")).longValue();
    Map<String, String> data = new HashMap<>();
    r.getParameterMap()
        .forEach(
            (k, v) -> {
              if (!v[0].isBlank()) data.put(k, k.endsWith("Password") ? v[0] : v[0].trim());
            });
    String fields =
        switch (op) {
          case "password" -> "currentPassword newPassword";
          case "timetable" -> "id teacherAssignmentId dayOfWeek startTime endTime effectiveFrom";
          case "account" -> "id accountStatus";
          case "enrollments" -> "id status";
          case "class-subjects" -> "id classId subjectId academicTermId";
          case "teacher-assignments" -> "id teacherId classSubjectId";
          case "attendance" -> "id attendanceStatus";
          case "assessments" -> "id name type maxMarks assessmentDate";
          default -> throw new NoSuchElementException();
        };
    for (String key : fields.split(" "))
      if (!data.containsKey(key)) throw new IllegalArgumentException();
    if (op.equals("assessments")
        && !Set.of("INTERNAL", "ASSIGNMENT", "PRACTICAL", "MIDTERM", "FINAL", "OTHER")
            .contains(data.get("type"))) throw new IllegalArgumentException();
    long id = Long.parseLong(data.getOrDefault("id", "1"));
    if (id <= 0) throw new IllegalArgumentException();
    try {
      if (op.equals("timetable")) {
        new TimetableDAO()
            .save(
                id,
                path.startsWith("/teacher/") ? Long.valueOf(user) : null,
                Long.parseLong(data.get("teacherAssignmentId")),
                data.get("dayOfWeek").toUpperCase(Locale.ROOT),
                Time.valueOf(java.time.LocalTime.parse(data.get("startTime"))),
                Time.valueOf(java.time.LocalTime.parse(data.get("endTime"))),
                data.get("room"),
                java.sql.Date.valueOf(data.get("effectiveFrom")),
                data.containsKey("effectiveTo")
                    ? java.sql.Date.valueOf(data.get("effectiveTo"))
                    : null);
      } else new AcademicEditDAO().edit(op, user, id, data);
      if (op.equals("password")) r.getSession().invalidate();
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write("{\"updated\":true}");
    } catch (SQLException e) {
      throw new jakarta.servlet.ServletException(e);
    }
  }
}
