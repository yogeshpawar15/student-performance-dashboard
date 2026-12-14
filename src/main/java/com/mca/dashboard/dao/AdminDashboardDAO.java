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

  public java.util.List<String> getRecentActivities() throws SQLException {
    // Creation events only; this is not a complete audit log.
    String sql =
        "SELECT event_name, event_time FROM (SELECT 'Student created' AS event_name, created_at AS"
            + " event_time FROM students UNION ALL SELECT 'Teacher created', created_at FROM"
            + " teachers UNION ALL SELECT 'Class created', created_at FROM classes UNION ALL SELECT"
            + " 'Subject created', created_at FROM subjects UNION ALL SELECT 'Academic term"
            + " created', created_at FROM academic_terms UNION ALL SELECT 'Student enrolled',"
            + " created_at FROM enrollments UNION ALL SELECT 'Class subject mapped', created_at"
            + " FROM class_subjects UNION ALL SELECT 'Teacher assigned', assigned_at FROM"
            + " teacher_assignments UNION ALL SELECT 'Attendance session created', created_at FROM"
            + " attendance_sessions UNION ALL SELECT 'Assessment created', created_at FROM"
            + " assessments UNION ALL SELECT 'Timetable entry created', created_at FROM"
            + " timetable_entries UNION ALL SELECT 'Correction request submitted', submitted_at"
            + " FROM correction_requests) events WHERE event_time IS NOT NULL ORDER BY event_time"
            + " DESC, event_name LIMIT 8";
    java.util.List<String> result = new java.util.ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) result.add(rs.getString(1) + " — " + rs.getString(2));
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
