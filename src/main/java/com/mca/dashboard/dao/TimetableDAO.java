package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;

/** Timetable persistence with overlap checks for both class and assigned teacher. */
public class TimetableDAO {
  public long addEntry(
      long teacherUserId,
      long teacherAssignmentId,
      String day,
      Time start,
      Time end,
      String room,
      Date from,
      Date to)
      throws SQLException {
    return save(0, teacherUserId, teacherAssignmentId, day, start, end, room, from, to);
  }

  public long addAdminEntry(
      long assignment, String day, Time start, Time end, String room, Date from, Date to)
      throws SQLException {
    return save(0, null, assignment, day, start, end, room, from, to);
  }

  public long save(
      long id,
      Long teacherUserId,
      long teacherAssignmentId,
      String day,
      Time start,
      Time end,
      String room,
      Date from,
      Date to)
      throws SQLException {
    if (id < 0 || teacherAssignmentId <= 0 || room != null && room.length() > 50)
      throw new IllegalArgumentException("Invalid entry, assignment or room.");
    if (!java.util.Set.of(
            "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
        .contains(day)) throw new IllegalArgumentException("Invalid day.");
    if (start == null
        || end == null
        || !end.after(start)
        || from == null
        || (to != null && to.before(from)))
      throw new IllegalArgumentException("Invalid timetable time or effective date range.");
    try (Connection c = DBConnection.getConnection()) {
      try (PreparedStatement lock =
              c.prepareStatement("SELECT GET_LOCK('spd_timetable_write',10)");
          ResultSet result = lock.executeQuery()) {
        if (!result.next() || result.getInt(1) != 1)
          throw new SQLException("Timetable is busy; retry.");
      }
      try {
        c.setAutoCommit(false);
        if (id > 0) {
          long owner =
              scalar(
                  c,
                  "SELECT te.user_id FROM timetable_entries t JOIN teacher_assignments a"
                      + " USING(teacher_assignment_id) JOIN teachers te USING(teacher_id) WHERE"
                      + " timetable_entry_id=? FOR UPDATE",
                  id);
          if (teacherUserId != null && owner != teacherUserId) throw new SecurityException();
        }
        long teacherId =
            teacherUserId == null
                ? scalar(
                    c,
                    "SELECT teacher_id FROM teacher_assignments WHERE teacher_assignment_id=?",
                    teacherAssignmentId)
                : scalar(c, "SELECT teacher_id FROM teachers WHERE user_id=?", teacherUserId);
        long classSubjectId =
            scalar(
                c,
                "SELECT class_subject_id FROM teacher_assignments WHERE teacher_assignment_id=? AND"
                    + " teacher_id=? FOR UPDATE",
                teacherAssignmentId,
                teacherId);
        long classId =
            scalar(
                c, "SELECT class_id FROM class_subjects WHERE class_subject_id=?", classSubjectId);
        // A time overlap is relevant only when effective date ranges intersect.
        String conflict =
            "SELECT 1 FROM timetable_entries t JOIN class_subjects cs ON"
                + " cs.class_subject_id=t.class_subject_id JOIN teacher_assignments ta ON"
                + " ta.teacher_assignment_id=t.teacher_assignment_id WHERE t.day_of_week=? AND"
                + " t.start_time < ? AND t.end_time > ? AND (t.effective_to IS NULL OR"
                + " t.effective_to >= ?) AND (? IS NULL OR t.effective_from <= ?) AND"
                + " (cs.class_id=? OR ta.teacher_id=? OR (TRIM(t.room)=? AND ? IS NOT NULL)) AND"
                + " t.timetable_entry_id<>? LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(conflict)) {
          ps.setString(1, day);
          ps.setTime(2, end);
          ps.setTime(3, start);
          ps.setDate(4, from);
          ps.setDate(5, to);
          ps.setDate(6, to);
          ps.setLong(7, classId);
          ps.setLong(8, teacherId);
          ps.setString(9, room);
          ps.setString(10, room);
          ps.setLong(11, id);
          try (ResultSet rs = ps.executeQuery()) {
            if (rs.next())
              throw new IllegalStateException(
                  "Timetable conflict: room, class or teacher already has a session in this time"
                      + " slot.");
          }
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                id > 0
                    ? "UPDATE timetable_entries SET"
                          + " class_subject_id=?,teacher_assignment_id=?,day_of_week=?,start_time=?,end_time=?,room=?,effective_from=?,effective_to=?"
                          + " WHERE timetable_entry_id=?"
                    : "INSERT INTO"
                          + " timetable_entries(class_subject_id,teacher_assignment_id,day_of_week,start_time,end_time,room,effective_from,effective_to)"
                          + " VALUES(?,?,?,?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
          ps.setLong(1, classSubjectId);
          ps.setLong(2, teacherAssignmentId);
          ps.setString(3, day);
          ps.setTime(4, start);
          ps.setTime(5, end);
          ps.setString(6, room);
          ps.setDate(7, from);
          ps.setDate(8, to);
          if (id > 0) ps.setLong(9, id);
          ps.executeUpdate();
          if (id > 0) {
            c.commit();
            return id;
          }
          try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
              long key = rs.getLong(1);
              c.commit();
              return key;
            }
          }
        }
      } catch (SQLException | RuntimeException ex) {
        c.rollback();
        throw ex;
      } finally {
        try (PreparedStatement unlock =
            c.prepareStatement("SELECT RELEASE_LOCK('spd_timetable_write')")) {
          unlock.executeQuery().close();
        }
      }
    }
    throw new SQLException("Timetable entry ID was not generated.");
  }

  public java.util.List<java.util.Map<String, Object>> listForTeacher(long teacherUserId)
      throws SQLException {
    String sql =
        "SELECT"
            + " tt.timetable_entry_id,tt.teacher_assignment_id,tt.class_subject_id,cs.class_id,c.class_name,c.class_code,sub.subject_id,sub.subject_code,sub.subject_name,cs.academic_term_id,term.term_name,term.academic_year,tt.day_of_week,tt.start_time,tt.end_time,tt.room,tt.effective_from,tt.effective_to"
            + " FROM teachers te JOIN teacher_assignments ta ON ta.teacher_id=te.teacher_id JOIN"
            + " timetable_entries tt ON tt.teacher_assignment_id=ta.teacher_assignment_id JOIN"
            + " class_subjects cs ON cs.class_subject_id=tt.class_subject_id JOIN classes c ON"
            + " c.class_id=cs.class_id JOIN subjects sub ON sub.subject_id=cs.subject_id JOIN"
            + " academic_terms term ON term.academic_term_id=cs.academic_term_id WHERE te.user_id=?"
            + " ORDER BY"
            + " FIELD(tt.day_of_week,'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'),tt.start_time,tt.effective_from"
            + " DESC";
    java.util.List<java.util.Map<String, Object>> rows = new java.util.ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, teacherUserId);
      try (ResultSet rs = ps.executeQuery()) {
        int n = rs.getMetaData().getColumnCount();
        while (rs.next()) {
          java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
          for (int i = 1; i <= n; i++) row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
          rows.add(row);
        }
      }
    }
    return rows;
  }

  private long scalar(Connection c, String sql, long id) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new java.util.NoSuchElementException();
        return rs.getLong(1);
      }
    }
  }

  private long scalar(Connection c, String sql, long first, long second) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, first);
      ps.setLong(2, second);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new SecurityException();
        return rs.getLong(1);
      }
    }
  }
}
