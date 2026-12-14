package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Transactional admin updates for the editable academic master records. */
public class AdminUpdateDAO {
  public boolean updateStudent(
      long id, String fullName, String email, String admissionNumber, Date dob, String phone)
      throws SQLException {
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        if (!exists(c, "SELECT 1 FROM students WHERE student_id=?", id)) {
          c.rollback();
          return false;
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "UPDATE users u JOIN students s ON s.user_id=u.user_id SET u.full_name=?,u.email=?"
                    + " WHERE s.student_id=?")) {
          ps.setString(1, required(fullName, "Full name"));
          ps.setString(2, email);
          ps.setLong(3, id);
          ps.executeUpdate();
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "UPDATE students SET admission_number=?,date_of_birth=?,phone=? WHERE"
                    + " student_id=?")) {
          ps.setString(1, required(admissionNumber, "Admission number"));
          ps.setDate(2, dob);
          ps.setString(3, phone);
          ps.setLong(4, id);
          ps.executeUpdate();
        }
        c.commit();
        return true;
      } catch (Exception e) {
        c.rollback();
        if (e instanceof SQLException x) throw x;
        if (e instanceof RuntimeException x) throw x;
        throw new SQLException(e);
      } finally {
        c.setAutoCommit(true);
      }
    }
  }

  public boolean updateTeacher(
      long id,
      String fullName,
      String email,
      String employeeNumber,
      String phone,
      String designation)
      throws SQLException {
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        if (!exists(c, "SELECT 1 FROM teachers WHERE teacher_id=?", id)) {
          c.rollback();
          return false;
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "UPDATE users u JOIN teachers t ON t.user_id=u.user_id SET u.full_name=?,u.email=?"
                    + " WHERE t.teacher_id=?")) {
          ps.setString(1, required(fullName, "Full name"));
          ps.setString(2, email);
          ps.setLong(3, id);
          ps.executeUpdate();
        }
        try (PreparedStatement ps =
            c.prepareStatement(
                "UPDATE teachers SET employee_number=?,phone=?,designation=? WHERE teacher_id=?")) {
          ps.setString(1, required(employeeNumber, "Employee number"));
          ps.setString(2, phone);
          ps.setString(3, designation);
          ps.setLong(4, id);
          ps.executeUpdate();
        }
        c.commit();
        return true;
      } catch (Exception e) {
        c.rollback();
        if (e instanceof SQLException x) throw x;
        if (e instanceof RuntimeException x) throw x;
        throw new SQLException(e);
      } finally {
        c.setAutoCommit(true);
      }
    }
  }

  public boolean updateClass(
      long id, String code, String name, String program, int year, String section)
      throws SQLException {
    if (year < 1 || year > 10)
      throw new IllegalArgumentException("Year level must be between 1 and 10.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "UPDATE classes SET class_code=?,class_name=?,program_name=?,year_level=?,section=?"
                    + " WHERE class_id=?")) {
      ps.setString(1, required(code, "Class code"));
      ps.setString(2, required(name, "Class name"));
      ps.setString(3, required(program, "Program name"));
      ps.setInt(4, year);
      ps.setString(5, section);
      ps.setLong(6, id);
      return ps.executeUpdate() > 0;
    }
  }

  public boolean updateSubject(long id, String code, String name, BigDecimal credits)
      throws SQLException {
    if (credits == null
        || credits.signum() < 0
        || credits.compareTo(new BigDecimal("999.9")) > 0
        || credits.stripTrailingZeros().scale() > 1)
      throw new IllegalArgumentException(
          "Credits must be between 0 and 999.9 with at most one decimal place.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "UPDATE subjects SET subject_code=?,subject_name=?,credits=? WHERE subject_id=?")) {
      ps.setString(1, required(code, "Subject code"));
      ps.setString(2, required(name, "Subject name"));
      ps.setBigDecimal(3, credits);
      ps.setLong(4, id);
      return ps.executeUpdate() > 0;
    }
  }

  public boolean updateTerm(long id, String name, String year, Date start, Date end, String status)
      throws SQLException {
    if (start == null || end == null || !end.after(start))
      throw new IllegalArgumentException("Term end date must be after start date.");
    if (!("UPCOMING".equals(status) || "ACTIVE".equals(status) || "COMPLETED".equals(status)))
      throw new IllegalArgumentException("Invalid academic term status.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "UPDATE academic_terms SET"
                    + " term_name=?,academic_year=?,start_date=?,end_date=?,status=? WHERE"
                    + " academic_term_id=? AND NOT EXISTS (SELECT 1 FROM class_subjects cs JOIN"
                    + " attendance_sessions s USING(class_subject_id) WHERE cs.academic_term_id=?"
                    + " AND s.session_date NOT BETWEEN ? AND ?) AND NOT EXISTS (SELECT 1 FROM"
                    + " class_subjects cs JOIN assessments a USING(class_subject_id) WHERE"
                    + " cs.academic_term_id=? AND a.assessment_date NOT BETWEEN ? AND ?)")) {
      ps.setString(1, required(name, "Term name"));
      ps.setString(2, required(year, "Academic year"));
      ps.setDate(3, start);
      ps.setDate(4, end);
      ps.setString(5, status);
      ps.setLong(6, id);
      for (int i : new int[] {7, 10}) {
        ps.setLong(i, id);
        ps.setDate(i + 1, start);
        ps.setDate(i + 2, end);
      }
      if (ps.executeUpdate() == 0) throw new IllegalStateException();
      return true;
    }
  }

  private boolean exists(Connection c, String sql, long id) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setLong(1, id);
      try (java.sql.ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  private String required(String value, String label) {
    if (value == null || value.isBlank())
      throw new IllegalArgumentException(label + " is required.");
    return value.trim();
  }
}
