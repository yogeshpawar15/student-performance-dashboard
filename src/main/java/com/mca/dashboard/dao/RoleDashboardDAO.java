package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Role-specific dashboard data. Values are calculated from live database records. */
public class RoleDashboardDAO {
  public Map<String, Object> getTeacherStats(long userId) throws SQLException {
    Map<String, Object> result = new LinkedHashMap<>();
    try (Connection c = DBConnection.getConnection()) {
      long teacherId = scalar(c, "SELECT teacher_id FROM teachers WHERE user_id=?", userId);
      result.put(
          "assignedSubjects",
          scalar(
              c,
              "SELECT COUNT(DISTINCT class_subject_id) FROM teacher_assignments WHERE teacher_id=?",
              teacherId));
      result.put(
          "assignedClasses",
          scalar(
              c,
              "SELECT COUNT(DISTINCT cs.class_id) FROM teacher_assignments ta JOIN class_subjects"
                  + " cs ON cs.class_subject_id=ta.class_subject_id WHERE ta.teacher_id=?",
              teacherId));
      result.put(
          "totalStudents",
          scalar(
              c,
              "SELECT COUNT(DISTINCT e.student_id) FROM teacher_assignments ta JOIN class_subjects"
                  + " cs ON cs.class_subject_id=ta.class_subject_id JOIN enrollments e ON"
                  + " e.class_id=cs.class_id AND e.academic_term_id=cs.academic_term_id AND"
                  + " e.status='ACTIVE' WHERE ta.teacher_id=?",
              teacherId));
      result.put(
          "sessions",
          scalar(
              c,
              "SELECT COUNT(*) FROM attendance_sessions s JOIN teacher_assignments t"
                  + " USING(class_subject_id) WHERE t.teacher_id=?",
              teacherId));
      result.put(
          "assessmentCount",
          scalar(
              c,
              "SELECT COUNT(*) FROM assessments a JOIN teacher_assignments t"
                  + " USING(class_subject_id) WHERE t.teacher_id=?",
              teacherId));
      result.put(
          "pendingCorrections",
          scalar(
              c,
              """
              SELECT COUNT(*) FROM correction_requests cr
              LEFT JOIN attendance_records ar ON cr.request_type='ATTENDANCE' AND ar.attendance_record_id=cr.related_record_id
              LEFT JOIN attendance_sessions ses ON ses.attendance_session_id=ar.attendance_session_id
              LEFT JOIN assessment_marks am ON cr.request_type='MARKS' AND am.assessment_mark_id=cr.related_record_id
              LEFT JOIN assessments a ON a.assessment_id=am.assessment_id
              JOIN teacher_assignments ta ON ta.class_subject_id=COALESCE(ses.class_subject_id,a.class_subject_id)
              WHERE ta.teacher_id=? AND cr.status='PENDING'
              """,
              teacherId));
    }
    return result;
  }

  public Map<String, Object> getStudentStats(long userId) throws SQLException {
    Map<String, Object> result = new LinkedHashMap<>();
    try (Connection c = DBConnection.getConnection()) {
      long studentId = scalar(c, "SELECT student_id FROM students WHERE user_id=?", userId);
      result.put(
          "activeEnrollments",
          scalar(
              c,
              "SELECT COUNT(*) FROM enrollments WHERE student_id=? AND status='ACTIVE'",
              studentId));
      result.put(
          "attendanceSessions",
          scalar(
              c,
              "SELECT COUNT(DISTINCT ses.attendance_session_id) FROM enrollments e JOIN"
                  + " class_subjects cs ON cs.class_id=e.class_id AND"
                  + " cs.academic_term_id=e.academic_term_id JOIN attendance_sessions ses ON"
                  + " ses.class_subject_id=cs.class_subject_id JOIN academic_terms term ON"
                  + " term.academic_term_id=e.academic_term_id AND ses.session_date BETWEEN"
                  + " term.start_date AND term.end_date WHERE e.student_id=?",
              studentId));
      result.put(
          "presentSessions",
          scalar(
              c,
              "SELECT COUNT(DISTINCT CASE WHEN ar.attendance_status IN ('PRESENT','LATE') THEN"
                  + " ses.attendance_session_id END) FROM enrollments e JOIN class_subjects cs ON"
                  + " cs.class_id=e.class_id AND cs.academic_term_id=e.academic_term_id JOIN"
                  + " attendance_sessions ses ON ses.class_subject_id=cs.class_subject_id JOIN"
                  + " academic_terms term ON term.academic_term_id=e.academic_term_id AND"
                  + " ses.session_date BETWEEN term.start_date AND term.end_date LEFT JOIN"
                  + " attendance_records ar ON ar.attendance_session_id=ses.attendance_session_id"
                  + " AND ar.enrollment_id=e.enrollment_id WHERE e.student_id=?",
              studentId));
      result.put(
          "publishedAssessments",
          scalar(
              c,
              "SELECT COUNT(*) FROM assessment_marks am JOIN enrollments e ON"
                  + " e.enrollment_id=am.enrollment_id JOIN assessments a ON"
                  + " a.assessment_id=am.assessment_id WHERE e.student_id=? AND"
                  + " a.status='PUBLISHED'",
              studentId));
      result.put(
          "pendingCorrectionRequests",
          scalar(
              c,
              "SELECT COUNT(DISTINCT cr.correction_request_id) FROM correction_requests cr JOIN"
                  + " enrollments e ON e.enrollment_id=cr.enrollment_id WHERE e.student_id=? AND"
                  + " cr.status='PENDING'",
              studentId));
    }
    return result;
  }

  private long scalar(Connection c, String sql, long id) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? rs.getLong(1) : 0L;
      }
    }
  }
}
