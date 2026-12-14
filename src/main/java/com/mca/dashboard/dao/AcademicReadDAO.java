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

/** Read endpoints' data access. Admin table selection is restricted to a fixed allow-list. */
public class AcademicReadDAO {
  private static final Map<String, String> ADMIN_LISTS =
      Map.of(
          "students",
              "SELECT"
                  + " s.student_id,s.date_of_birth,u.user_id,u.username,u.full_name,u.email,u.account_status,s.admission_number,s.phone"
                  + " FROM students s JOIN users u ON u.user_id=s.user_id ORDER BY s.student_id"
                  + " DESC",
          "teachers",
              "SELECT"
                  + " t.teacher_id,u.user_id,u.username,u.full_name,u.email,u.account_status,t.employee_number,t.phone,t.designation"
                  + " FROM teachers t JOIN users u ON u.user_id=t.user_id ORDER BY t.teacher_id"
                  + " DESC",
          "classes",
              "SELECT class_id,class_code,class_name,program_name,year_level,section FROM classes"
                  + " ORDER BY class_id DESC",
          "subjects",
              "SELECT subject_id,subject_code,subject_name,credits FROM subjects ORDER BY"
                  + " subject_id DESC",
          "terms",
              "SELECT academic_term_id,term_name,academic_year,start_date,end_date,status FROM"
                  + " academic_terms ORDER BY start_date DESC",
          "enrollments",
              "SELECT e.enrollment_id,e.student_id,u.full_name"
                  + " student_name,e.class_id,c.class_name,e.academic_term_id,t.term_name,e.roll_number,e.enrollment_date,e.status"
                  + " FROM enrollments e JOIN students s ON s.student_id=e.student_id JOIN users u"
                  + " ON u.user_id=s.user_id JOIN classes c ON c.class_id=e.class_id JOIN"
                  + " academic_terms t ON t.academic_term_id=e.academic_term_id ORDER BY"
                  + " e.enrollment_id DESC",
          "class-subjects",
              "SELECT"
                  + " cs.class_subject_id,cs.class_id,c.class_name,cs.subject_id,s.subject_code,s.subject_name,cs.academic_term_id,t.term_name"
                  + " FROM class_subjects cs JOIN classes c ON c.class_id=cs.class_id JOIN subjects"
                  + " s ON s.subject_id=cs.subject_id JOIN academic_terms t ON"
                  + " t.academic_term_id=cs.academic_term_id ORDER BY cs.class_subject_id DESC",
          "timetable",
              "SELECT tt.*,c.class_name,s.subject_name,u.full_name teacher_name FROM"
                  + " timetable_entries tt JOIN class_subjects cs ON"
                  + " cs.class_subject_id=tt.class_subject_id JOIN classes c ON"
                  + " c.class_id=cs.class_id JOIN subjects s ON s.subject_id=cs.subject_id JOIN"
                  + " teacher_assignments ta ON ta.teacher_assignment_id=tt.teacher_assignment_id"
                  + " JOIN teachers te ON te.teacher_id=ta.teacher_id JOIN users u ON"
                  + " u.user_id=te.user_id ORDER BY tt.day_of_week,tt.start_time",
          "teacher-assignments",
              "SELECT ta.teacher_assignment_id,ta.teacher_id,u.full_name"
                  + " teacher_name,ta.class_subject_id,c.class_name,s.subject_name,t.term_name FROM"
                  + " teacher_assignments ta JOIN teachers te ON te.teacher_id=ta.teacher_id JOIN"
                  + " users u ON u.user_id=te.user_id JOIN class_subjects cs ON"
                  + " cs.class_subject_id=ta.class_subject_id JOIN classes c ON"
                  + " c.class_id=cs.class_id JOIN subjects s ON s.subject_id=cs.subject_id JOIN"
                  + " academic_terms t ON t.academic_term_id=cs.academic_term_id ORDER BY"
                  + " ta.teacher_assignment_id DESC");

  public List<Map<String, Object>> adminList(String key) throws SQLException {
    String sql = ADMIN_LISTS.get(key);
    if (sql == null) throw new IllegalArgumentException("Unknown list resource.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      return rows(rs);
    }
  }

  public List<Map<String, Object>> teacherClasses(long userId) throws SQLException {
    String sql =
        "SELECT"
            + " ta.teacher_assignment_id,cs.class_subject_id,c.class_id,c.class_name,c.class_code,s.subject_id,s.subject_code,s.subject_name,t.academic_term_id,t.term_name"
            + " FROM teachers te JOIN teacher_assignments ta ON ta.teacher_id=te.teacher_id JOIN"
            + " class_subjects cs ON cs.class_subject_id=ta.class_subject_id JOIN classes c ON"
            + " c.class_id=cs.class_id JOIN subjects s ON s.subject_id=cs.subject_id JOIN"
            + " academic_terms t ON t.academic_term_id=cs.academic_term_id WHERE te.user_id=? ORDER"
            + " BY t.start_date DESC,c.class_name,s.subject_code";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, userId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public List<Map<String, Object>> teacherRoster(long userId, long classSubjectId)
      throws SQLException {
    String sql =
        "SELECT e.enrollment_id,e.student_id,u.full_name student_name,e.roll_number,e.status FROM"
            + " teachers te JOIN teacher_assignments ta ON ta.teacher_id=te.teacher_id JOIN"
            + " class_subjects cs ON cs.class_subject_id=ta.class_subject_id JOIN enrollments e ON"
            + " e.class_id=cs.class_id AND e.academic_term_id=cs.academic_term_id JOIN students st"
            + " ON st.student_id=e.student_id JOIN users u ON u.user_id=st.user_id WHERE"
            + " te.user_id=? AND cs.class_subject_id=? AND e.status='ACTIVE' ORDER BY"
            + " e.roll_number,u.full_name";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, userId);
      ps.setLong(2, classSubjectId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public List<Map<String, Object>> studentTimetable(long userId, long termId) throws SQLException {
    String sql =
        "SELECT"
            + " tt.timetable_entry_id,c.class_name,s.subject_code,s.subject_name,tt.day_of_week,tt.start_time,tt.end_time,tt.room,u.full_name"
            + " teacher_name,tt.effective_from,tt.effective_to FROM students st JOIN enrollments e"
            + " ON e.student_id=st.student_id JOIN academic_terms term ON"
            + " term.academic_term_id=e.academic_term_id JOIN class_subjects cs ON"
            + " cs.class_id=e.class_id AND cs.academic_term_id=e.academic_term_id JOIN classes c ON"
            + " c.class_id=cs.class_id JOIN subjects s ON s.subject_id=cs.subject_id JOIN"
            + " teacher_assignments ta ON ta.class_subject_id=cs.class_subject_id JOIN teachers te"
            + " ON te.teacher_id=ta.teacher_id JOIN users u ON u.user_id=te.user_id JOIN"
            + " timetable_entries tt ON tt.teacher_assignment_id=ta.teacher_assignment_id AND"
            + " tt.class_subject_id=cs.class_subject_id AND (tt.effective_to IS NULL OR"
            + " tt.effective_to>=term.start_date) AND tt.effective_from<=term.end_date WHERE"
            + " st.user_id=? AND e.academic_term_id=? AND e.status='ACTIVE' ORDER BY"
            + " FIELD(tt.day_of_week,'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'),tt.start_time";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, userId);
      ps.setLong(2, termId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public List<Map<String, Object>> studentProfile(long userId) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "SELECT"
                    + " u.full_name,u.username,u.email,s.admission_number,s.date_of_birth,s.phone,c.class_name,e.roll_number,e.status,t.term_name,t.academic_year"
                    + " FROM students s JOIN users u ON u.user_id=s.user_id LEFT JOIN enrollments e"
                    + " USING(student_id) LEFT JOIN classes c USING(class_id) LEFT JOIN"
                    + " academic_terms t USING(academic_term_id) WHERE s.user_id=? ORDER BY"
                    + " (e.status='ACTIVE') DESC,t.start_date DESC LIMIT 1")) {
      ps.setLong(1, userId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public boolean hasStudentEnrollment(long userId, long termId) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "SELECT 1 FROM students st JOIN enrollments e ON e.student_id=st.student_id WHERE"
                    + " st.user_id=? AND e.academic_term_id=? LIMIT 1")) {
      ps.setLong(1, userId);
      ps.setLong(2, termId);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public List<Map<String, Object>> studentTerms(long userId) throws SQLException {
    String sql =
        "SELECT DISTINCT"
            + " t.academic_term_id,t.term_name,t.academic_year,t.start_date,t.end_date,t.status,e.enrollment_id,e.status"
            + " enrollment_status FROM students st JOIN enrollments e ON e.student_id=st.student_id"
            + " JOIN academic_terms t ON t.academic_term_id=e.academic_term_id WHERE st.user_id=?"
            + " ORDER BY t.start_date DESC";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, userId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public List<Map<String, Object>> studentEnrollments(long userId) throws SQLException {
    String sql =
        "SELECT"
            + " e.enrollment_id,e.student_id,e.class_id,c.class_name,c.class_code,e.academic_term_id,t.term_name,t.academic_year,e.roll_number,e.enrollment_date,e.status"
            + " FROM students st JOIN enrollments e ON e.student_id=st.student_id JOIN classes c ON"
            + " c.class_id=e.class_id JOIN academic_terms t ON"
            + " t.academic_term_id=e.academic_term_id WHERE st.user_id=? ORDER BY t.start_date"
            + " DESC";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, userId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public List<Map<String, Object>> studentAttendanceBySubject(long userId, long termId)
      throws SQLException {
    String sql =
        "SELECT sub.subject_id,sub.subject_code,sub.subject_name,COUNT(DISTINCT"
            + " ses.attendance_session_id) totalSessions,COUNT(DISTINCT CASE WHEN"
            + " ar.attendance_status IN ('PRESENT','LATE') THEN ses.attendance_session_id END)"
            + " attended,COUNT(DISTINCT CASE WHEN ar.attendance_status='ABSENT' THEN"
            + " ses.attendance_session_id END) absent,COUNT(DISTINCT CASE WHEN"
            + " ar.attendance_status='EXCUSED' THEN ses.attendance_session_id END)"
            + " excused,ROUND(100.0*COUNT(DISTINCT CASE WHEN ar.attendance_status IN"
            + " ('PRESENT','LATE') THEN ses.attendance_session_id END)/NULLIF(COUNT(DISTINCT"
            + " ses.attendance_session_id),0),2) attendancePercent FROM students st JOIN"
            + " enrollments e ON e.student_id=st.student_id JOIN class_subjects cs ON"
            + " cs.class_id=e.class_id AND cs.academic_term_id=e.academic_term_id JOIN subjects sub"
            + " ON sub.subject_id=cs.subject_id LEFT JOIN attendance_sessions ses ON"
            + " ses.class_subject_id=cs.class_subject_id AND ses.session_date BETWEEN (SELECT"
            + " start_date FROM academic_terms WHERE academic_term_id=?) AND (SELECT end_date FROM"
            + " academic_terms WHERE academic_term_id=?) LEFT JOIN attendance_records ar ON"
            + " ar.attendance_session_id=ses.attendance_session_id AND"
            + " ar.enrollment_id=e.enrollment_id WHERE st.user_id=? AND e.academic_term_id=? GROUP"
            + " BY sub.subject_id,sub.subject_code,sub.subject_name ORDER BY sub.subject_code";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, termId);
      ps.setLong(2, termId);
      ps.setLong(3, userId);
      ps.setLong(4, termId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  public List<Map<String, Object>> studentAttendanceHistory(long userId, long termId)
      throws SQLException {
    String sql =
        "SELECT"
            + " ses.attendance_session_id,ar.attendance_record_id,e.enrollment_id,sub.subject_code,sub.subject_name,ses.session_date,ses.session_number,ses.topic,ar.attendance_status,ar.remarks,ar.marked_at"
            + " FROM students st JOIN enrollments e ON e.student_id=st.student_id JOIN"
            + " academic_terms term ON term.academic_term_id=e.academic_term_id JOIN class_subjects"
            + " cs ON cs.class_id=e.class_id AND cs.academic_term_id=e.academic_term_id JOIN"
            + " subjects sub ON sub.subject_id=cs.subject_id JOIN attendance_sessions ses ON"
            + " ses.class_subject_id=cs.class_subject_id AND ses.session_date BETWEEN"
            + " term.start_date AND term.end_date LEFT JOIN attendance_records ar ON"
            + " ar.attendance_session_id=ses.attendance_session_id AND"
            + " ar.enrollment_id=e.enrollment_id WHERE st.user_id=? AND e.academic_term_id=? ORDER"
            + " BY ses.session_date DESC,ses.session_number DESC,sub.subject_code";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, userId);
      ps.setLong(2, termId);
      try (ResultSet rs = ps.executeQuery()) {
        return rows(rs);
      }
    }
  }

  private List<Map<String, Object>> rows(ResultSet rs) throws SQLException {
    List<Map<String, Object>> list = new ArrayList<>();
    int columns = rs.getMetaData().getColumnCount();
    while (rs.next()) {
      Map<String, Object> row = new LinkedHashMap<>();
      for (int i = 1; i <= columns; i++)
        row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
      list.add(row);
    }
    return list;
  }
}
