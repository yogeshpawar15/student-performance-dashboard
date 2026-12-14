package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.sql.*;
import java.util.*;

public class ProgressDAO {
  public List<Map<String, Object>> rows(String role, long uid, boolean attendance)
      throws SQLException {
    String sql =
        """
        SELECT e.enrollment_id, u.full_name student, e.roll_number, c.class_name, sub.subject_name,
               term.term_name, term.academic_year,
        """
            + (attendance
                ? """
                       ar.attendance_record_id, ses.session_date event_date, ses.session_number, COALESCE(ar.attendance_status,'MISSING') attendance
                """
                : """
                       a.assessment_id,a.assessment_date event_date,a.assessment_name assessment,am.marks_obtained marks,
                       a.max_marks,ROUND(100*am.marks_obtained/a.max_marks,2) percentage,am.remarks
                """)
            + """
            FROM enrollments e JOIN students s ON s.student_id=e.student_id JOIN users u ON u.user_id=s.user_id
            JOIN classes c ON c.class_id=e.class_id JOIN academic_terms term ON term.academic_term_id=e.academic_term_id
            JOIN class_subjects cs ON cs.class_id=e.class_id AND cs.academic_term_id=e.academic_term_id
            JOIN subjects sub ON sub.subject_id=cs.subject_id
            """
            + (attendance
                ? """
                JOIN attendance_sessions ses ON ses.class_subject_id=cs.class_subject_id AND ses.session_date BETWEEN term.start_date AND term.end_date
                LEFT JOIN attendance_records ar ON ar.attendance_session_id=ses.attendance_session_id AND ar.enrollment_id=e.enrollment_id
                """
                : """
                JOIN assessments a ON a.class_subject_id=cs.class_subject_id AND a.status='PUBLISHED'
                LEFT JOIN assessment_marks am ON am.assessment_id=a.assessment_id AND am.enrollment_id=e.enrollment_id
                """)
            + switch (role) {
              case "ADMIN" -> " WHERE ? > 0";
              case "TEACHER" ->
                  " WHERE EXISTS(SELECT 1 FROM teacher_assignments ta JOIN teachers t"
                      + " USING(teacher_id) WHERE ta.class_subject_id=cs.class_subject_id AND"
                      + " t.user_id=?)";
              case "STUDENT" -> " WHERE s.user_id=?";
              default -> throw new SecurityException();
            }
            + " ORDER BY event_date,e.enrollment_id";
    List<Map<String, Object>> rows = new ArrayList<>();
    try (var c = DBConnection.getConnection();
        var ps = c.prepareStatement(sql)) {
      ps.setLong(1, uid);
      try (var rs = ps.executeQuery()) {
        var md = rs.getMetaData();
        while (rs.next()) {
          Map<String, Object> row = new LinkedHashMap<>();
          for (int i = 1; i <= md.getColumnCount(); i++)
            row.put(md.getColumnLabel(i), rs.getObject(i));
          rows.add(row);
        }
      }
    }
    return rows;
  }
}
