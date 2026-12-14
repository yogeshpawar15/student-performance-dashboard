package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/** Transactional attendance operations with teacher-assignment and enrollment checks. */
public class AttendanceDAO {
  public long createSession(
      long teacherUserId,
      long classSubjectId,
      Date date,
      int sessionNumber,
      String topic,
      Map<Long, String> attendance)
      throws SQLException {
    if (sessionNumber < 1 || sessionNumber > 12 || attendance == null || attendance.isEmpty())
      throw new IllegalArgumentException(
          "A valid session number and attendance list are required.");
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long teacherId =
            scalar(c, "SELECT teacher_id FROM teachers WHERE user_id=?", teacherUserId);
        requireExists(
            c,
            "SELECT 1 FROM teacher_assignments WHERE teacher_id=? AND class_subject_id=? FOR SHARE",
            teacherId,
            classSubjectId,
            "Teacher is not assigned to this class subject.");
        long classId =
            scalar(
                c, "SELECT class_id FROM class_subjects WHERE class_subject_id=?", classSubjectId);
        long termId =
            scalar(
                c,
                "SELECT academic_term_id FROM class_subjects WHERE class_subject_id=?",
                classSubjectId);
        try (var check =
            c.prepareStatement(
                "SELECT 1 FROM academic_terms WHERE academic_term_id=? AND ? BETWEEN start_date AND"
                    + " end_date FOR SHARE")) {
          check.setLong(1, termId);
          check.setDate(2, date);
          try (var rs = check.executeQuery()) {
            if (!rs.next()) throw new IllegalArgumentException("Date outside academic term.");
          }
        }
        try (var roster =
            c.prepareStatement(
                "SELECT enrollment_id FROM enrollments WHERE class_id=? AND academic_term_id=? AND"
                    + " status='ACTIVE' FOR SHARE")) {
          roster.setLong(1, classId);
          roster.setLong(2, termId);
          try (var students = roster.executeQuery()) {
            while (students.next())
              if (!attendance.containsKey(students.getLong(1)))
                throw new IllegalArgumentException("Mark every student on the active roster.");
          }
        }
        long sessionId;
        try (PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO"
                    + " attendance_sessions(class_subject_id,session_date,session_number,topic,recorded_by)"
                    + " VALUES(?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
          ps.setLong(1, classSubjectId);
          ps.setDate(2, date);
          ps.setInt(3, sessionNumber);
          ps.setString(4, topic);
          ps.setLong(5, teacherUserId);
          ps.executeUpdate();
          try (ResultSet keys = ps.getGeneratedKeys()) {
            if (!keys.next()) throw new SQLException("Attendance session ID was not generated.");
            sessionId = keys.getLong(1);
          }
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO"
                    + " attendance_records(attendance_session_id,enrollment_id,attendance_status)"
                    + " SELECT ?,e.enrollment_id,? FROM enrollments e WHERE e.enrollment_id=? AND"
                    + " e.class_id=? AND e.academic_term_id=? AND e.status='ACTIVE'")) {
          for (Map.Entry<Long, String> item : attendance.entrySet()) {
            if (!validStatus(item.getValue()))
              throw new IllegalArgumentException("Invalid attendance status: " + item.getValue());
            ps.setLong(1, sessionId);
            ps.setString(2, item.getValue());
            ps.setLong(3, item.getKey());
            ps.setLong(4, classId);
            ps.setLong(5, termId);
            if (ps.executeUpdate() != 1)
              throw new SecurityException(
                  "Enrollment " + item.getKey() + " does not belong to this class and term.");
          }
        }
        c.commit();
        return sessionId;
      } catch (Exception e) {
        c.rollback();
        if (e instanceof SQLException sql) throw sql;
        if (e instanceof RuntimeException runtime) throw runtime;
        throw new SQLException(e);
      } finally {
        c.setAutoCommit(true);
      }
    }
  }

  public java.util.List<java.util.Map<String, Object>> history(long userId, long classSubjectId)
      throws SQLException {
    String sql =
        "SELECT ses.session_date,ses.session_number,ses.topic,u.full_name"
            + " student_name,e.roll_number,ar.attendance_status,ar.remarks FROM attendance_sessions"
            + " ses JOIN attendance_records ar ON"
            + " ar.attendance_session_id=ses.attendance_session_id JOIN enrollments e ON"
            + " e.enrollment_id=ar.enrollment_id JOIN students st ON st.student_id=e.student_id"
            + " JOIN users u ON u.user_id=st.user_id WHERE ses.class_subject_id=? AND EXISTS"
            + " (SELECT 1 FROM teacher_assignments ta JOIN teachers te ON"
            + " te.teacher_id=ta.teacher_id WHERE ta.class_subject_id=ses.class_subject_id AND"
            + " te.user_id=?) ORDER BY ses.session_date DESC,ses.session_number,e.roll_number";
    var rows = new java.util.ArrayList<java.util.Map<String, Object>>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, classSubjectId);
      ps.setLong(2, userId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          var row = new java.util.LinkedHashMap<String, Object>();
          for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++)
            row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
          rows.add(row);
        }
      }
    }
    return rows;
  }

  private boolean validStatus(String s) {
    return "PRESENT".equals(s) || "ABSENT".equals(s) || "LATE".equals(s) || "EXCUSED".equals(s);
  }

  private long scalar(Connection c, String sql, long id) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new SQLException("Required record not found.");
        return rs.getLong(1);
      }
    }
  }

  private void requireExists(Connection c, String sql, long first, long second, String message)
      throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, first);
      ps.setLong(2, second);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new SecurityException(message);
      }
    }
  }
}
