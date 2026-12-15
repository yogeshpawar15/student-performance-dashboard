package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboardDAO {

  public Map<String, Integer> getDashboardStatistics() throws SQLException {

    Map<String, Integer> statistics = new HashMap<>();

    statistics.put("totalStudents", countRecords("students"));
    statistics.put("totalTeachers", countRecords("teachers"));
    statistics.put("totalClasses", countRecords("classes"));
    statistics.put("totalSubjects", countRecords("subjects"));

    try (var c = DBConnection.getConnection();
        var ps =
            c.prepareStatement(
                """
                SELECT (SELECT COUNT(*) FROM users WHERE role='STUDENT' AND account_status='ACTIVE'),
                       (SELECT COUNT(*) FROM users WHERE role='TEACHER' AND account_status='ACTIVE'),
                       (SELECT COUNT(*) FROM academic_terms WHERE status='ACTIVE'),
                       (SELECT COUNT(*) FROM correction_requests WHERE status='PENDING')
                """);
        var rs = ps.executeQuery()) {
      if (rs.next()) {
        statistics.put("activeStudents", rs.getInt(1));
        statistics.put("activeTeachers", rs.getInt(2));
        statistics.put("activeTerms", rs.getInt(3));
        statistics.put("pending", rs.getInt(4));
      }
    }
    return statistics;
  }

  public Map<String, Long> getAttendanceOverview() throws SQLException {
    Map<String, Long> result = new HashMap<>();
    String sql =
        "SELECT (SELECT COUNT(*) FROM attendance_sessions) AS sessions, COUNT(*) AS records,"
            + " COUNT(CASE WHEN attendance_status='PRESENT' THEN 1 END) AS present, COUNT(CASE WHEN"
            + " attendance_status='ABSENT' THEN 1 END) AS absent, COUNT(CASE WHEN"
            + " attendance_status='LATE' THEN 1 END) AS late, COUNT(CASE WHEN"
            + " attendance_status='EXCUSED' THEN 1 END) AS excused FROM enrollments e JOIN"
            + " class_subjects cs ON cs.class_id=e.class_id AND"
            + " cs.academic_term_id=e.academic_term_id JOIN academic_terms term ON"
            + " term.academic_term_id=e.academic_term_id JOIN attendance_sessions ses ON"
            + " ses.class_subject_id=cs.class_subject_id AND ses.session_date BETWEEN"
            + " term.start_date AND term.end_date LEFT JOIN attendance_records ar ON"
            + " ar.attendance_session_id=ses.attendance_session_id AND"
            + " ar.enrollment_id=e.enrollment_id";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      if (rs.next())
        for (String key :
            new String[] {"sessions", "records", "present", "absent", "late", "excused"})
          result.put(key, rs.getLong(key));
    }
    return result;
  }

  public record Activity(String category, String title, String detail, String date) {}
  public record Metric(String label, double percent, long entries) {}

  public java.util.List<Metric> breakdown(boolean attendance) throws SQLException {
    String sql = attendance ? """
        SELECT c.class_name, 100*AVG(IF(ar.attendance_status IN ('PRESENT','LATE'),1,0)), COUNT(*)
        FROM enrollments e JOIN classes c USING(class_id)
        JOIN academic_terms t USING(academic_term_id)
        JOIN class_subjects cs ON cs.class_id=e.class_id AND cs.academic_term_id=e.academic_term_id
        JOIN attendance_sessions ses ON ses.class_subject_id=cs.class_subject_id
          AND ses.session_date BETWEEN t.start_date AND t.end_date
        LEFT JOIN attendance_records ar ON ar.attendance_session_id=ses.attendance_session_id
          AND ar.enrollment_id=e.enrollment_id
        GROUP BY c.class_id,c.class_name ORDER BY c.class_name
        """ : """
        SELECT s.subject_name, AVG(100*m.marks_obtained/a.max_marks), COUNT(*)
        FROM assessment_marks m JOIN assessments a USING(assessment_id)
        JOIN class_subjects cs USING(class_subject_id) JOIN subjects s USING(subject_id)
        JOIN enrollments e ON e.enrollment_id=m.enrollment_id AND e.class_id=cs.class_id
          AND e.academic_term_id=cs.academic_term_id
        WHERE a.status='PUBLISHED' AND m.marks_obtained IS NOT NULL AND a.max_marks>0
        GROUP BY s.subject_id,s.subject_name ORDER BY 2 DESC,s.subject_name
        """;
    var result = new java.util.ArrayList<Metric>();
    try (var c = DBConnection.getConnection(); var ps = c.prepareStatement(sql);
        var rs = ps.executeQuery()) {
      while (rs.next()) result.add(new Metric(rs.getString(1),rs.getDouble(2),rs.getLong(3)));
    }
    return result;
  }

  // Activity dates come from the underlying records. Resolve display names at read time.
  public java.util.List<Activity> activities(int page) throws SQLException {
    String sql = """
        WITH courses AS (
          SELECT cs.class_subject_id, CONCAT(s.subject_name,' · ',c.class_name) course
          FROM class_subjects cs JOIN subjects s USING(subject_id) JOIN classes c USING(class_id)
        ), learners AS (
          SELECT e.enrollment_id, CONCAT(u.full_name,' · ',c.class_name) learner
          FROM enrollments e JOIN students s USING(student_id) JOIN users u USING(user_id)
          JOIN classes c ON c.class_id=e.class_id
        ), events AS (
          SELECT 'people' category,'Student added' title,u.full_name detail,s.created_at stamp,s.student_id ref
            FROM students s JOIN users u USING(user_id)
          UNION ALL SELECT 'people','Teacher added',u.full_name,t.created_at,t.teacher_id
            FROM teachers t JOIN users u USING(user_id)
          UNION ALL SELECT 'book','Class created',class_name,created_at,class_id FROM classes
          UNION ALL SELECT 'book','Subject created',subject_name,created_at,subject_id FROM subjects
          UNION ALL SELECT 'calendar','Academic term created',term_name,created_at,academic_term_id FROM academic_terms
          UNION ALL SELECT 'people','Student enrolled',learner,e.created_at,e.enrollment_id
            FROM enrollments e JOIN learners USING(enrollment_id)
          UNION ALL SELECT 'book','Subject linked to class',course,cs.created_at,cs.class_subject_id
            FROM class_subjects cs JOIN courses USING(class_subject_id)
          UNION ALL SELECT 'people','Teacher assigned',CONCAT(u.full_name,' · ',course),a.assigned_at,a.teacher_assignment_id
            FROM teacher_assignments a JOIN courses USING(class_subject_id)
            JOIN teachers t USING(teacher_id) JOIN users u USING(user_id)
          UNION ALL SELECT 'calendar','Attendance session created',course,a.created_at,a.attendance_session_id
            FROM attendance_sessions a JOIN courses USING(class_subject_id)
          UNION ALL SELECT 'book','Assessment created',CONCAT(a.assessment_name,' · ',course),a.created_at,a.assessment_id
            FROM assessments a JOIN courses USING(class_subject_id)
          UNION ALL SELECT 'calendar','Timetable entry created',course,t.created_at,t.timetable_entry_id
            FROM timetable_entries t JOIN courses USING(class_subject_id)
          UNION ALL SELECT 'request',CONCAT(UPPER(LEFT(r.request_type,1)),LOWER(SUBSTRING(r.request_type,2)),' correction requested'),
            learner,r.submitted_at,r.correction_request_id FROM correction_requests r JOIN learners USING(enrollment_id)
          UNION ALL SELECT IF(r.status='APPROVED','approved','rejected'),
            CONCAT(UPPER(LEFT(r.request_type,1)),LOWER(SUBSTRING(r.request_type,2)),' correction ',LOWER(r.status)),
            learner,r.reviewed_at,r.correction_request_id FROM correction_requests r JOIN learners USING(enrollment_id)
            WHERE r.status IN ('APPROVED','REJECTED')
        )
        SELECT category,title,detail,stamp FROM events WHERE stamp IS NOT NULL
        ORDER BY stamp DESC,title,ref DESC LIMIT ? OFFSET ?
        """;
    var result = new java.util.ArrayList<Activity>();
    var format = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a",java.util.Locale.ENGLISH);
    try (var c = DBConnection.getConnection(); var ps = c.prepareStatement(sql)) {
      ps.setInt(1,page==0 ? 6 : 21);
      ps.setLong(2,Math.max(0L,page-1L)*20);
      try (var rs = ps.executeQuery()) {
        while (rs.next()) result.add(new Activity(rs.getString(1),rs.getString(2),rs.getString(3),
            rs.getObject(4,java.time.LocalDateTime.class).format(format)));
      }
    }
    return result;
  }

  private int countRecords(String tableName) throws SQLException {

    String sql = "SELECT COUNT(*) FROM " + tableName;

    try (Connection connection = DBConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultSet = statement.executeQuery()) {

      if (resultSet.next()) {
        return resultSet.getInt(1);
      }
    }

    return 0;
  }
}
