package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Student-submitted correction workflow. Review updates the related record atomically. */
public class CorrectionRequestDAO {
  public long submit(
      long studentUserId,
      long enrollmentId,
      String type,
      Long relatedRecordId,
      String requestedValue,
      String reason)
      throws SQLException {
    if (reason == null || reason.isBlank())
      throw new IllegalArgumentException("Correction reason is required.");
    type = type == null ? null : type.trim().toUpperCase(java.util.Locale.ROOT);
    requestedValue = requestedValue == null ? null : requestedValue.trim();
    if (!("ATTENDANCE".equals(type) || "MARKS".equals(type) || "PROFILE".equals(type)))
      throw new IllegalArgumentException("Unsupported correction request type.");
    if (("ATTENDANCE".equals(type) || "MARKS".equals(type)) && relatedRecordId == null)
      throw new IllegalArgumentException("A related attendance or mark record is required.");
    if (requestedValue == null || requestedValue.isBlank())
      throw new IllegalArgumentException("Requested correction value is required.");
    if ("ATTENDANCE".equals(type) && !validAttendance(requestedValue))
      throw new IllegalArgumentException("Requested attendance status is invalid.");
    if ("MARKS".equals(type)) {
      try {
        com.mca.dashboard.service.Validation.check("marks", requestedValue);
        if (new java.math.BigDecimal(requestedValue).signum() < 0)
          throw new IllegalArgumentException("Marks cannot be negative.");
      } catch (NumberFormatException ex) {
        throw new IllegalArgumentException("Requested marks value is invalid.");
      }
    }
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long studentId =
            scalar(c, "SELECT student_id FROM students WHERE user_id=?", studentUserId);
        try (PreparedStatement ps =
            c.prepareStatement(
                "SELECT 1 FROM enrollments WHERE enrollment_id=? AND student_id=? FOR UPDATE")) {
          ps.setLong(1, enrollmentId);
          ps.setLong(2, studentId);
          try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next())
              throw new SecurityException("Enrollment does not belong to this student.");
          }
        }
        if ("ATTENDANCE".equals(type)) {
          try (PreparedStatement ps =
              c.prepareStatement(
                  "SELECT 1 FROM attendance_records ar JOIN attendance_sessions ses ON"
                      + " ses.attendance_session_id=ar.attendance_session_id JOIN class_subjects cs"
                      + " ON cs.class_subject_id=ses.class_subject_id JOIN enrollments e ON"
                      + " e.enrollment_id=ar.enrollment_id AND e.class_id=cs.class_id AND"
                      + " e.academic_term_id=cs.academic_term_id WHERE ar.attendance_record_id=?"
                      + " AND ar.enrollment_id=?")) {
            ps.setLong(1, relatedRecordId);
            ps.setLong(2, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
              if (!rs.next())
                throw new IllegalArgumentException(
                    "Attendance record does not belong to this student's enrollment.");
            }
          }
        } else if ("MARKS".equals(type)) {
          try (PreparedStatement ps =
              c.prepareStatement(
                  "SELECT a.max_marks FROM assessment_marks am JOIN assessments a ON"
                      + " a.assessment_id=am.assessment_id JOIN class_subjects cs ON"
                      + " cs.class_subject_id=a.class_subject_id JOIN enrollments e ON"
                      + " e.enrollment_id=am.enrollment_id AND e.class_id=cs.class_id AND"
                      + " e.academic_term_id=cs.academic_term_id WHERE am.assessment_mark_id=? AND"
                      + " am.enrollment_id=? AND a.status='PUBLISHED'")) {
            ps.setLong(1, relatedRecordId);
            ps.setLong(2, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
              if (!rs.next())
                throw new IllegalArgumentException(
                    "Published mark record does not belong to this student's enrollment.");
              if (new java.math.BigDecimal(requestedValue).compareTo(rs.getBigDecimal(1)) > 0)
                throw new IllegalArgumentException(
                    "Requested marks cannot exceed the assessment maximum.");
            }
          }
        }
        if ("PROFILE".equals(type)) relatedRecordId = null;
        try (var check =
            c.prepareStatement(
                "SELECT 1 FROM correction_requests WHERE enrollment_id=? AND request_type=? AND"
                    + " related_record_id <=> ? AND status='PENDING' FOR UPDATE")) {
          check.setLong(1, enrollmentId);
          check.setString(2, type);
          check.setObject(3, relatedRecordId);
          try (var rs = check.executeQuery()) {
            if (rs.next()) throw new IllegalStateException("Pending request already exists.");
          }
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO"
                    + " correction_requests(enrollment_id,request_type,related_record_id,requested_value,reason)"
                    + " VALUES(?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
          ps.setLong(1, enrollmentId);
          ps.setString(2, type);
          if (relatedRecordId == null) ps.setNull(3, java.sql.Types.BIGINT);
          else ps.setLong(3, relatedRecordId);
          ps.setString(4, requestedValue);
          ps.setString(5, reason.trim());
          ps.executeUpdate();
          try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
              long id = rs.getLong(1);
              c.commit();
              return id;
            }
          }
        }
      } catch (SQLException | RuntimeException ex) {
        c.rollback();
        throw ex;
      }
    }
    throw new SQLException("Correction request ID was not generated.");
  }

  public void review(long reviewerUserId, long requestId, boolean approve, String comment)
      throws SQLException {
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        String type, value;
        long relatedId, enrollmentId;
        try (PreparedStatement ps =
            c.prepareStatement(
                "SELECT request_type,related_record_id,enrollment_id,requested_value FROM"
                    + " correction_requests WHERE correction_request_id=? AND status='PENDING' FOR"
                    + " UPDATE")) {
          ps.setLong(1, requestId);
          try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next())
              throw new IllegalStateException("Request is not pending or does not exist.");
            type = rs.getString(1);
            relatedId = rs.getLong(2);
            enrollmentId = rs.getLong(3);
            value = rs.getString(4);
          }
        }
        // Only an administrator or a teacher assigned to the student's class-term may review.
        String reviewerRole;
        try (PreparedStatement ps =
            c.prepareStatement(
                "SELECT role FROM users WHERE user_id=? AND account_status='ACTIVE'")) {
          ps.setLong(1, reviewerUserId);
          try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new SQLException("Reviewer account is inactive or missing.");
            reviewerRole = rs.getString(1);
          }
        }
        if ("TEACHER".equals(reviewerRole)) {
          if ("PROFILE".equals(type)) throw new SecurityException();
          long teacherId =
              scalar(c, "SELECT teacher_id FROM teachers WHERE user_id=?", reviewerUserId);
          String ownershipSql;
          if ("ATTENDANCE".equals(type))
            ownershipSql =
                "SELECT 1 FROM attendance_records ar JOIN attendance_sessions ses ON"
                    + " ses.attendance_session_id=ar.attendance_session_id JOIN teacher_assignments"
                    + " ta ON ta.class_subject_id=ses.class_subject_id WHERE"
                    + " ar.attendance_record_id=? AND ar.enrollment_id=? AND ta.teacher_id=? LIMIT"
                    + " 1";
          else if ("MARKS".equals(type))
            ownershipSql =
                "SELECT 1 FROM assessment_marks am JOIN assessments a ON"
                    + " a.assessment_id=am.assessment_id JOIN teacher_assignments ta ON"
                    + " ta.class_subject_id=a.class_subject_id WHERE am.assessment_mark_id=? AND"
                    + " am.enrollment_id=? AND ta.teacher_id=? LIMIT 1";
          else
            ownershipSql =
                "SELECT 1 FROM enrollments e JOIN class_subjects cs ON cs.class_id=e.class_id AND"
                    + " cs.academic_term_id=e.academic_term_id JOIN teacher_assignments ta ON"
                    + " ta.class_subject_id=cs.class_subject_id WHERE e.enrollment_id=? AND"
                    + " ta.teacher_id=? LIMIT 1";
          try (PreparedStatement ps = c.prepareStatement(ownershipSql)) {
            if ("PROFILE".equals(type)) {
              ps.setLong(1, enrollmentId);
              ps.setLong(2, teacherId);
            } else {
              ps.setLong(1, relatedId);
              ps.setLong(2, enrollmentId);
              ps.setLong(3, teacherId);
            }
            try (ResultSet rs = ps.executeQuery()) {
              if (!rs.next())
                throw new SecurityException(
                    "Teacher is not assigned to the subject associated with this correction"
                        + " request.");
            }
          }
        } else if (!"ADMIN".equals(reviewerRole)) {
          throw new SQLException(
              "Only teachers and administrators may review correction requests.");
        }
        // Lock and snapshot the actual value before applying the decision.
        String previous = null;
        if ("ATTENDANCE".equals(type) || "MARKS".equals(type)) {
          String lookup = "ATTENDANCE".equals(type)
              ? "SELECT attendance_status FROM attendance_records WHERE attendance_record_id=?"
              : "SELECT marks_obtained FROM assessment_marks WHERE assessment_mark_id=?";
          try (PreparedStatement ps = c.prepareStatement(lookup + " AND enrollment_id=? FOR UPDATE")) {
            ps.setLong(1, relatedId);
            ps.setLong(2, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
              if (rs.next()) previous = rs.getString(1);
            }
          }
        }
        if (approve) {
          if ("ATTENDANCE".equals(type)) {
            if (!validAttendance(value))
              throw new SQLException("Approved attendance value is invalid.");
            try (PreparedStatement ps =
                c.prepareStatement(
                    "UPDATE attendance_records SET attendance_status=? WHERE attendance_record_id=?"
                        + " AND enrollment_id=?")) {
              ps.setString(1, value);
              ps.setLong(2, relatedId);
              ps.setLong(3, enrollmentId);
              if (ps.executeUpdate() != 1)
                throw new SQLException("Attendance record was not found for this enrollment.");
            }
          } else if ("MARKS".equals(type)) {
            java.math.BigDecimal marks;
            try {
              marks = new java.math.BigDecimal(value);
            } catch (Exception ex) {
              throw new SQLException("Approved marks value is invalid.");
            }
            try (PreparedStatement ps =
                c.prepareStatement(
                    "UPDATE assessment_marks am JOIN assessments a ON"
                        + " a.assessment_id=am.assessment_id SET"
                        + " am.marks_obtained=?,am.updated_by=? WHERE am.assessment_mark_id=? AND"
                        + " am.enrollment_id=? AND a.status='PUBLISHED' AND ?<=a.max_marks")) {
              ps.setBigDecimal(1, marks);
              ps.setLong(2, reviewerUserId);
              ps.setLong(3, relatedId);
              ps.setLong(4, enrollmentId);
              ps.setBigDecimal(5, marks);
              if (marks.signum() < 0 || ps.executeUpdate() != 1)
                throw new SQLException("Mark correction violates record or maximum-mark rules.");
            }
          }
          // PROFILE requests are approved as an accepted request for manual profile review;
          // the profile itself is not changed by this workflow.
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "UPDATE correction_requests SET"
                    + " status=?,reviewed_by=?,reviewed_at=CURRENT_TIMESTAMP,reviewer_comment=?,previous_value=?"
                    + " WHERE correction_request_id=? AND status='PENDING'")) {
          ps.setString(1, approve ? "APPROVED" : "REJECTED");
          ps.setLong(2, reviewerUserId);
          ps.setString(3, comment);
          ps.setString(4, previous);
          ps.setLong(5, requestId);
          if (ps.executeUpdate() != 1)
            throw new SQLException("Request status could not be updated.");
        }
        c.commit();
      } catch (Exception e) {
        c.rollback();
        if (e instanceof SQLException sql) throw sql;
        if (e instanceof RuntimeException re) throw re;
        throw new SQLException(e);
      } finally {
        c.setAutoCommit(true);
      }
    }
  }

  public List<Map<String, Object>> listForStudent(long studentUserId) throws SQLException {
    String sql =
        "SELECT"
            + " cr.correction_request_id,cr.enrollment_id,cr.request_type,cr.related_record_id,cr.requested_value,cr.previous_value,cr.reason,cr.status,cr.submitted_at,cr.reviewed_at,cr.reviewer_comment"
            + " FROM correction_requests cr JOIN enrollments e ON e.enrollment_id=cr.enrollment_id"
            + " JOIN students st ON st.student_id=e.student_id WHERE st.user_id=? ORDER BY"
            + " cr.submitted_at DESC,cr.correction_request_id DESC";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, studentUserId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public List<Map<String, Object>> listPendingForReviewer(long reviewerUserId) throws SQLException {
    String role;
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "SELECT role FROM users WHERE user_id=? AND account_status='ACTIVE'")) {
      ps.setLong(1, reviewerUserId);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new SQLException("Reviewer account is inactive or missing.");
        role = rs.getString(1);
      }
    }
    String sql;
    String select =
        "SELECT DISTINCT"
            + " cr.correction_request_id,cr.enrollment_id,cr.request_type,cr.related_record_id,cr.requested_value,cr.previous_value,cr.reason,cr.status,cr.submitted_at,cr.reviewed_at,e.student_id,e.roll_number,u.full_name"
            + " student_name,c.class_name,t.term_name,sub.subject_code,sub.subject_name,CASE WHEN"
            + " cr.request_type='ATTENDANCE' THEN ar.attendance_status WHEN cr.request_type='MARKS'"
            + " THEN am.marks_obtained ELSE NULL END current_value,cr.reviewer_comment FROM"
            + " correction_requests cr JOIN enrollments e ON e.enrollment_id=cr.enrollment_id JOIN"
            + " students st ON st.student_id=e.student_id JOIN users u ON u.user_id=st.user_id JOIN"
            + " classes c ON c.class_id=e.class_id JOIN academic_terms t ON"
            + " t.academic_term_id=e.academic_term_id LEFT JOIN attendance_records ar ON"
            + " cr.request_type='ATTENDANCE' AND ar.attendance_record_id=cr.related_record_id AND"
            + " ar.enrollment_id=e.enrollment_id LEFT JOIN attendance_sessions ses ON"
            + " ses.attendance_session_id=ar.attendance_session_id LEFT JOIN assessment_marks am ON"
            + " cr.request_type='MARKS' AND am.assessment_mark_id=cr.related_record_id AND"
            + " am.enrollment_id=e.enrollment_id LEFT JOIN assessments a ON"
            + " a.assessment_id=am.assessment_id LEFT JOIN class_subjects cs ON"
            + " cs.class_subject_id=CASE WHEN cr.request_type='ATTENDANCE' THEN"
            + " ses.class_subject_id WHEN cr.request_type='MARKS' THEN a.class_subject_id ELSE NULL"
            + " END LEFT JOIN subjects sub ON sub.subject_id=cs.subject_id ";
    if ("ADMIN".equals(role)) {
      sql = select + "ORDER BY (cr.status='PENDING') DESC,cr.submitted_at DESC";
    } else if ("TEACHER".equals(role)) {
      sql =
          select
              + "JOIN teachers te ON te.user_id=? JOIN teacher_assignments ta ON"
              + " ta.teacher_id=te.teacher_id AND ta.class_subject_id=cs.class_subject_id ORDER BY"
              + " (cr.status='PENDING') DESC,cr.submitted_at DESC";
    } else {
      throw new SQLException("Only teachers and administrators may review correction requests.");
    }
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      if ("TEACHER".equals(role)) ps.setLong(1, reviewerUserId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  private List<Map<String, Object>> rows(ResultSet rs) throws SQLException {
    List<Map<String, Object>> result = new ArrayList<>();
    int count = rs.getMetaData().getColumnCount();
    while (rs.next()) {
      Map<String, Object> row = new LinkedHashMap<>();
      for (int i = 1; i <= count; i++) row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
      result.add(row);
    }
    return result;
  }

  private boolean validAttendance(String s) {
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
}
