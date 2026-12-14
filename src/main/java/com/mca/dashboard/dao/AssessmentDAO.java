package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Assessment creation and mark entry; all mark writes are checked against max marks. */
public class AssessmentDAO {
  public long createAssessment(
      long teacherUserId,
      long classSubjectId,
      String name,
      String type,
      BigDecimal maxMarks,
      java.sql.Date date)
      throws SQLException {
    if (!java.util.Set.of("INTERNAL", "ASSIGNMENT", "PRACTICAL", "MIDTERM", "FINAL", "OTHER")
        .contains(type)) throw new IllegalArgumentException("Invalid assessment type.");
    if (name == null || name.isBlank() || maxMarks == null || maxMarks.signum() <= 0)
      throw new IllegalArgumentException(
          "Assessment name and positive maximum marks are required.");
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long teacherId =
            scalar(c, "SELECT teacher_id FROM teachers WHERE user_id=?", teacherUserId);
        requireAssignment(c, teacherId, classSubjectId);
        try (var check =
            c.prepareStatement(
                "SELECT 1 FROM academic_terms JOIN class_subjects USING(academic_term_id) WHERE"
                    + " class_subject_id=? AND ? BETWEEN start_date AND end_date")) {
          check.setLong(1, classSubjectId);
          check.setDate(2, date);
          try (var rs = check.executeQuery()) {
            if (!rs.next()) throw new IllegalArgumentException("Date outside academic term.");
          }
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO"
                    + " assessments(class_subject_id,assessment_name,assessment_type,max_marks,assessment_date,created_by)"
                    + " VALUES(?,?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
          ps.setLong(1, classSubjectId);
          ps.setString(2, name.trim());
          ps.setString(3, type);
          ps.setBigDecimal(4, maxMarks);
          ps.setDate(5, date);
          ps.setLong(6, teacherUserId);
          ps.executeUpdate();
          try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
              long id = rs.getLong(1);
              c.commit();
              return id;
            }
          }
        }
      } catch (SQLException | RuntimeException failure) {
        c.rollback();
        throw failure;
      }
    }
    throw new SQLException("Assessment ID was not generated.");
  }

  public void saveMark(
      long teacherUserId, long assessmentId, long enrollmentId, BigDecimal marks, String remarks)
      throws SQLException {
    if (marks != null && marks.signum() < 0)
      throw new IllegalArgumentException("Marks cannot be negative.");

    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long teacherId =
            scalar(c, "SELECT teacher_id FROM teachers WHERE user_id=?", teacherUserId);

        long classSubjectId;
        BigDecimal maxMarks;

        try (PreparedStatement ps =
            c.prepareStatement(
                "SELECT class_subject_id, max_marks FROM assessments WHERE assessment_id=? AND"
                    + " status='DRAFT' FOR UPDATE")) {
          ps.setLong(1, assessmentId);
          try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next())
              throw new IllegalStateException("Assessment not found or already published.");
            classSubjectId = rs.getLong("class_subject_id");
            maxMarks = rs.getBigDecimal("max_marks");
          }
        }

        requireAssignment(c, teacherId, classSubjectId);

        try (PreparedStatement ps =
            c.prepareStatement(
                "SELECT 1 FROM class_subjects cs JOIN enrollments e ON e.class_id=cs.class_id AND"
                    + " e.academic_term_id=cs.academic_term_id WHERE cs.class_subject_id=? AND"
                    + " e.enrollment_id=? AND e.status='ACTIVE'")) {
          ps.setLong(1, classSubjectId);
          ps.setLong(2, enrollmentId);
          try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next())
              throw new SecurityException(
                  "Enrollment does not belong to this assessment's active class.");
          }
        }

        if (marks != null && marks.compareTo(maxMarks) > 0)
          throw new IllegalArgumentException(
              "Marks cannot exceed maximum marks (" + maxMarks + ").");

        try (PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO"
                    + " assessment_marks(assessment_id,enrollment_id,marks_obtained,remarks,updated_by)"
                    + " VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE"
                    + " marks_obtained=VALUES(marks_obtained),remarks=VALUES(remarks),updated_by=VALUES(updated_by)")) {
          ps.setLong(1, assessmentId);
          ps.setLong(2, enrollmentId);
          if (marks == null) ps.setNull(3, java.sql.Types.DECIMAL);
          else ps.setBigDecimal(3, marks);
          ps.setString(4, remarks);
          ps.setLong(5, teacherUserId);
          ps.executeUpdate();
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

  public void publish(long teacherUserId, long assessmentId) throws SQLException {
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long teacherId =
            scalar(c, "SELECT teacher_id FROM teachers WHERE user_id=?", teacherUserId);

        long classSubjectId;
        try (PreparedStatement ps =
            c.prepareStatement(
                "SELECT class_subject_id FROM assessments WHERE assessment_id=? AND status='DRAFT'"
                    + " FOR UPDATE")) {
          ps.setLong(1, assessmentId);
          try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next())
              throw new IllegalStateException("Assessment not found or already published.");
            classSubjectId = rs.getLong(1);
          }
        }

        requireAssignment(c, teacherId, classSubjectId);

        try (PreparedStatement ps =
            c.prepareStatement(
                "SELECT COUNT(*) FROM class_subjects cs JOIN enrollments e ON"
                    + " e.class_id=cs.class_id AND e.academic_term_id=cs.academic_term_id AND"
                    + " e.status='ACTIVE' LEFT JOIN assessment_marks am ON am.assessment_id=? AND"
                    + " am.enrollment_id=e.enrollment_id WHERE cs.class_subject_id=? AND"
                    + " (am.assessment_mark_id IS NULL OR am.marks_obtained IS NULL)")) {
          ps.setLong(1, assessmentId);
          ps.setLong(2, classSubjectId);
          try (ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getLong(1) > 0)
              throw new IllegalArgumentException(
                  "Enter marks for every active student before publishing.");
          }
        }

        try (PreparedStatement ps =
            c.prepareStatement(
                "UPDATE assessments SET status='PUBLISHED' WHERE assessment_id=? AND"
                    + " status='DRAFT'")) {
          ps.setLong(1, assessmentId);
          if (ps.executeUpdate() != 1) throw new SQLException("Assessment could not be published.");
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

  public List<Map<String, Object>> listAssessments(long teacherUserId, Long classSubjectId)
      throws SQLException {
    String sql =
        "SELECT a.assessment_id, a.class_subject_id, a.assessment_name, a.assessment_type,"
            + " a.max_marks, a.assessment_date, a.status FROM assessments a JOIN"
            + " teacher_assignments ta ON ta.class_subject_id = a.class_subject_id JOIN teachers t"
            + " ON t.teacher_id = ta.teacher_id WHERE t.user_id = ? AND (? IS NULL OR"
            + " a.class_subject_id = ?) ORDER BY a.assessment_date DESC, a.assessment_id DESC";
    List<Map<String, Object>> results = new ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, teacherUserId);
      if (classSubjectId == null) {
        ps.setNull(2, java.sql.Types.BIGINT);
        ps.setNull(3, java.sql.Types.BIGINT);
      } else {
        ps.setLong(2, classSubjectId);
        ps.setLong(3, classSubjectId);
      }
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          Map<String, Object> row = new LinkedHashMap<>();
          row.put("assessmentId", rs.getLong("assessment_id"));
          row.put("classSubjectId", rs.getLong("class_subject_id"));
          row.put("assessmentName", rs.getString("assessment_name"));
          row.put("assessmentType", rs.getString("assessment_type"));
          row.put("maxMarks", rs.getBigDecimal("max_marks"));
          row.put("assessmentDate", rs.getDate("assessment_date"));
          row.put("status", rs.getString("status"));
          results.add(row);
        }
      }
    }
    return results;
  }

  private void requireAssignment(Connection c, long teacherId, long classSubjectId)
      throws SQLException {
    try (PreparedStatement ps =
        c.prepareStatement(
            "SELECT 1 FROM teacher_assignments WHERE teacher_id=? AND class_subject_id=? FOR"
                + " SHARE")) {
      ps.setLong(1, teacherId);
      ps.setLong(2, classSubjectId);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next())
          throw new SecurityException("Teacher is not assigned to this class subject.");
      }
    }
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
