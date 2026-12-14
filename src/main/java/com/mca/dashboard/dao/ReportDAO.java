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

/** Read-only reporting queries with ownership checks for student and teacher roles. */
public class ReportDAO {
  public Map<String, Object> studentAttendanceSummary(long studentUserId, long termId)
      throws SQLException {
    // Count every scheduled class-subject session in the student's class/term,
    // even if an attendance row is missing. Missing rows must not inflate the percentage.
    String sql =
        "SELECT s.student_id,COUNT(DISTINCT ses.attendance_session_id)"
            + " total_sessions,COUNT(DISTINCT CASE WHEN ar.attendance_status IN ('PRESENT','LATE')"
            + " THEN ses.attendance_session_id END) attended FROM students s JOIN enrollments e ON"
            + " e.student_id=s.student_id LEFT JOIN class_subjects cs ON cs.class_id=e.class_id AND"
            + " cs.academic_term_id=e.academic_term_id LEFT JOIN attendance_sessions ses ON"
            + " ses.class_subject_id=cs.class_subject_id AND ses.session_date BETWEEN (SELECT"
            + " start_date FROM academic_terms WHERE academic_term_id=?) AND (SELECT end_date FROM"
            + " academic_terms WHERE academic_term_id=?) LEFT JOIN attendance_records ar ON"
            + " ar.attendance_session_id=ses.attendance_session_id AND"
            + " ar.enrollment_id=e.enrollment_id WHERE s.user_id=? AND e.academic_term_id=? GROUP"
            + " BY s.student_id";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, termId);
      ps.setLong(2, termId);
      ps.setLong(3, studentUserId);
      ps.setLong(4, termId);
      try (ResultSet rs = ps.executeQuery()) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (!rs.next())
          throw new SecurityException("No enrollment found for this student and term.");
        long total = rs.getLong("total_sessions"), attended = rs.getLong("attended");
        out.put("totalSessions", total);
        out.put("attended", attended);
        out.put(
            "attendancePercent", total == 0 ? 0.0 : Math.round(attended * 10000.0 / total) / 100.0);
        return out;
      }
    }
  }

  public List<Map<String, Object>> studentMarks(long studentUserId, long termId)
      throws SQLException {
    String sql =
        "SELECT"
            + " sub.subject_code,sub.subject_name,a.assessment_name,a.assessment_type,a.assessment_date,a.max_marks,am.marks_obtained,am.assessment_mark_id,e.enrollment_id,am.remarks"
            + " FROM students s JOIN enrollments e ON e.student_id=s.student_id JOIN class_subjects"
            + " cs ON cs.class_id=e.class_id AND cs.academic_term_id=e.academic_term_id JOIN"
            + " subjects sub ON sub.subject_id=cs.subject_id JOIN assessments a ON"
            + " a.class_subject_id=cs.class_subject_id AND a.status='PUBLISHED' LEFT JOIN"
            + " assessment_marks am ON am.assessment_id=a.assessment_id AND"
            + " am.enrollment_id=e.enrollment_id WHERE s.user_id=? AND e.academic_term_id=? ORDER"
            + " BY sub.subject_code,a.assessment_date,a.assessment_name";
    List<Map<String, Object>> rows = new ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, studentUserId);
      ps.setLong(2, termId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          Map<String, Object> row = new LinkedHashMap<>();
          row.put("subjectCode", rs.getString(1));
          row.put("subjectName", rs.getString(2));
          row.put("assessment", rs.getString(3));
          row.put("type", rs.getString(4));
          row.put("date", rs.getDate(5));
          row.put("maxMarks", rs.getBigDecimal(6));
          row.put("marks", rs.getBigDecimal(7));
          row.put("assessment_mark_id", rs.getObject(8));
          row.put("enrollment_id", rs.getLong(9));
          row.put("remarks", rs.getString(10));
          rows.add(row);
        }
      }
    }
    return rows;
  }

  public List<Map<String, Object>> teacherGradebook(long teacherUserId, long assessmentId)
      throws SQLException {
    String sql =
        "SELECT e.enrollment_id,e.roll_number,u.full_name,am.marks_obtained,a.max_marks,am.remarks"
            + " FROM assessments a JOIN teacher_assignments ta ON"
            + " ta.class_subject_id=a.class_subject_id JOIN teachers t ON"
            + " t.teacher_id=ta.teacher_id JOIN class_subjects cs ON"
            + " cs.class_subject_id=a.class_subject_id JOIN enrollments e ON e.class_id=cs.class_id"
            + " AND e.academic_term_id=cs.academic_term_id AND e.status='ACTIVE' JOIN students s ON"
            + " s.student_id=e.student_id JOIN users u ON u.user_id=s.user_id LEFT JOIN"
            + " assessment_marks am ON am.assessment_id=a.assessment_id AND"
            + " am.enrollment_id=e.enrollment_id WHERE t.user_id=? AND a.assessment_id=? ORDER BY"
            + " e.roll_number";
    List<Map<String, Object>> rows = new ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, teacherUserId);
      ps.setLong(2, assessmentId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          Map<String, Object> row = new LinkedHashMap<>();
          row.put("enrollmentId", rs.getLong(1));
          row.put("rollNumber", rs.getString(2));
          row.put("studentName", rs.getString(3));
          row.put("marks", rs.getBigDecimal(4));
          row.put("maxMarks", rs.getBigDecimal(5));
          row.put("remarks", rs.getString(6));
          rows.add(row);
        }
      }
    }
    return rows;
  }
}
