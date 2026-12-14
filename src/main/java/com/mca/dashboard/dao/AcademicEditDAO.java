package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import com.mca.dashboard.util.PasswordUtil;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** Locks each source record before checking dependent records or changing state. */
public class AcademicEditDAO {
  private Object scalar(Connection c, String query, Object... args) throws SQLException {
    try (var ps = c.prepareStatement(query)) {
      for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
      try (var rs = ps.executeQuery()) {
        if (!rs.next()) throw new NoSuchElementException();
        return rs.getObject(1);
      }
    }
  }

  private void update(Connection c, String query, Object... args) throws SQLException {
    try (var ps = c.prepareStatement(query)) {
      for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
      if (ps.executeUpdate() != 1) throw new IllegalStateException();
    }
  }

  public void edit(String operation, long user, long id, Map<String, String> data)
      throws SQLException {
    try (var c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        switch (operation) {
          case "password" -> {
            String hash =
                (String)
                    scalar(c, "SELECT password_hash FROM users WHERE user_id=? FOR UPDATE", user);
            if (!PasswordUtil.verifyPassword(data.get("currentPassword"), hash))
              throw new SecurityException();
            update(
                c,
                "UPDATE users SET password_hash=? WHERE user_id=?",
                PasswordUtil.hashPassword(data.get("newPassword")),
                user);
          }
          case "account" -> {
            String state = data.get("accountStatus");
            if (!Set.of("ACTIVE", "INACTIVE").contains(state)) throw new IllegalArgumentException();
            update(
                c,
                "UPDATE users SET account_status=? WHERE user_id=? AND role IN"
                    + " ('STUDENT','TEACHER')",
                state,
                id);
          }
          case "enrollments" -> {
            if (!Set.of("ACTIVE", "COMPLETED", "CANCELLED").contains(data.get("status")))
              throw new IllegalArgumentException();
            update(
                c,
                "UPDATE enrollments SET roll_number=?,status=? WHERE enrollment_id=?",
                data.get("rollNumber"),
                data.get("status"),
                id);
          }
          case "class-subjects" -> {
            scalar(
                c,
                "SELECT class_subject_id FROM class_subjects WHERE class_subject_id=? FOR UPDATE",
                id);
            for (String table :
                List.of(
                    "teacher_assignments",
                    "attendance_sessions",
                    "assessments",
                    "timetable_entries")) {
              if (((Number)
                          scalar(
                              c, "SELECT COUNT(*) FROM " + table + " WHERE class_subject_id=?", id))
                      .longValue()
                  > 0) throw new IllegalStateException();
            }
            update(
                c,
                "UPDATE class_subjects SET class_id=?,subject_id=?,academic_term_id=? WHERE"
                    + " class_subject_id=?",
                data.get("classId"),
                data.get("subjectId"),
                data.get("academicTermId"),
                id);
          }
          case "teacher-assignments" -> {
            Object cs =
                scalar(
                    c,
                    "SELECT class_subject_id FROM teacher_assignments WHERE teacher_assignment_id=?"
                        + " FOR UPDATE",
                    id);
            scalar(
                c,
                "SELECT class_subject_id FROM class_subjects WHERE class_subject_id=? FOR UPDATE",
                cs);
            for (String table : List.of("attendance_sessions", "assessments", "timetable_entries"))
              if (((Number)
                          scalar(
                              c, "SELECT COUNT(*) FROM " + table + " WHERE class_subject_id=?", cs))
                      .longValue()
                  > 0) throw new IllegalStateException();
            update(
                c,
                "UPDATE teacher_assignments SET teacher_id=?,class_subject_id=? WHERE"
                    + " teacher_assignment_id=?",
                data.get("teacherId"),
                data.get("classSubjectId"),
                id);
          }
          case "attendance" -> {
            if (!Set.of("PRESENT", "ABSENT", "LATE", "EXCUSED")
                .contains(data.get("attendanceStatus"))) throw new IllegalArgumentException();
            update(
                c,
                "UPDATE attendance_records r JOIN attendance_sessions s"
                    + " USING(attendance_session_id) JOIN teacher_assignments ta ON"
                    + " ta.class_subject_id=s.class_subject_id JOIN teachers t USING(teacher_id)"
                    + " JOIN enrollments e ON e.enrollment_id=r.enrollment_id SET"
                    + " r.attendance_status=? WHERE r.attendance_record_id=? AND t.user_id=? AND"
                    + " e.status='ACTIVE'",
                data.get("attendanceStatus"),
                id,
                user);
          }
          case "assessments" -> {
            Object state =
                scalar(
                    c,
                    "SELECT a.status FROM assessments a JOIN teacher_assignments ta"
                        + " USING(class_subject_id) JOIN teachers t USING(teacher_id) WHERE"
                        + " a.assessment_id=? AND t.user_id=? AND a.created_by=? FOR UPDATE",
                    id,
                    user,
                    user);
            if (!"DRAFT".equals(state)) throw new IllegalStateException();
            if (((Number)
                        scalar(
                            c,
                            "SELECT COUNT(*) FROM assessments JOIN class_subjects"
                                + " USING(class_subject_id) JOIN academic_terms"
                                + " USING(academic_term_id) WHERE assessment_id=? AND ? BETWEEN"
                                + " start_date AND end_date",
                            id,
                            data.get("assessmentDate")))
                    .longValue()
                == 0) throw new IllegalArgumentException();
            BigDecimal maximum = new BigDecimal(data.get("maxMarks"));
            if (maximum.compareTo(
                    (BigDecimal)
                        scalar(
                            c,
                            "SELECT COALESCE(MAX(marks_obtained),0.00) FROM assessment_marks WHERE"
                                + " assessment_id=?",
                            id))
                < 0) throw new IllegalArgumentException();
            update(
                c,
                "UPDATE assessments SET"
                    + " assessment_name=?,assessment_type=?,assessment_date=?,max_marks=? WHERE"
                    + " assessment_id=?",
                data.get("name"),
                data.get("type"),
                data.get("assessmentDate"),
                maximum,
                id);
          }
          default -> throw new NoSuchElementException();
        }
        c.commit();
      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }
}
