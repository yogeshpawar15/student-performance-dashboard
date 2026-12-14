package com.mca.dashboard.dao;

import com.mca.dashboard.util.DBConnection;
import com.mca.dashboard.util.PasswordUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Admin operations for academic master data and account/profile provisioning. */
public class AdminAcademicDAO {
  public long createStudent(
      String username,
      String password,
      String fullName,
      String email,
      String admissionNumber,
      Date dob,
      String phone)
      throws SQLException {
    validateAccount(username, password, fullName);
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long userId = insertUser(c, username, password, fullName, email, "STUDENT");
        try (PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO students(user_id,admission_number,date_of_birth,phone)"
                    + " VALUES(?,?,?,?)")) {
          ps.setLong(1, userId);
          ps.setString(2, admissionNumber);
          ps.setDate(3, dob);
          ps.setString(4, phone);
          ps.executeUpdate();
        }
        c.commit();
        return userId;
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

  public long createTeacher(
      String username,
      String password,
      String fullName,
      String email,
      String employeeNumber,
      String phone,
      String designation)
      throws SQLException {
    validateAccount(username, password, fullName);
    try (Connection c = DBConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long userId = insertUser(c, username, password, fullName, email, "TEACHER");
        try (PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO teachers(user_id,employee_number,phone,designation)"
                    + " VALUES(?,?,?,?)")) {
          ps.setLong(1, userId);
          ps.setString(2, employeeNumber);
          ps.setString(3, phone);
          ps.setString(4, designation);
          ps.executeUpdate();
        }
        c.commit();
        return userId;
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

  public long createClass(String code, String name, String program, int year, String section)
      throws SQLException {
    if (year < 1 || year > 10)
      throw new IllegalArgumentException("Year level must be between 1 and 10.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO classes(class_code,class_name,program_name,year_level,section)"
                    + " VALUES(?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, required(code, "Class code"));
      ps.setString(2, required(name, "Class name"));
      ps.setString(3, required(program, "Program name"));
      ps.setInt(4, year);
      ps.setString(5, section);
      ps.executeUpdate();
      return generated(ps);
    }
  }

  public long createSubject(String code, String name, BigDecimal credits) throws SQLException {
    if (credits == null || credits.signum() < 0)
      throw new IllegalArgumentException("Credits must be zero or positive.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO subjects(subject_code,subject_name,credits) VALUES(?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, required(code, "Subject code"));
      ps.setString(2, required(name, "Subject name"));
      ps.setBigDecimal(3, credits);
      ps.executeUpdate();
      return generated(ps);
    }
  }

  public long createTerm(String name, String year, Date start, Date end, String status)
      throws SQLException {
    if (start == null || end == null || !end.after(start))
      throw new IllegalArgumentException("Term end date must be after start date.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO academic_terms(term_name,academic_year,start_date,end_date,status)"
                    + " VALUES(?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, required(name, "Term name"));
      ps.setString(2, required(year, "Academic year"));
      ps.setDate(3, start);
      ps.setDate(4, end);
      ps.setString(5, status);
      ps.executeUpdate();
      return generated(ps);
    }
  }

  public long enrollStudent(
      long studentId, long classId, long termId, String roll, Date enrollmentDate)
      throws SQLException {
    if (enrollmentDate == null) throw new IllegalArgumentException("Enrollment date is required.");
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO"
                    + " enrollments(student_id,class_id,academic_term_id,roll_number,enrollment_date)"
                    + " VALUES(?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setLong(1, studentId);
      ps.setLong(2, classId);
      ps.setLong(3, termId);
      ps.setString(4, roll);
      ps.setDate(5, enrollmentDate);
      ps.executeUpdate();
      return generated(ps);
    }
  }

  public long offerSubject(long classId, long subjectId, long termId) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO class_subjects(class_id,subject_id,academic_term_id) VALUES(?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setLong(1, classId);
      ps.setLong(2, subjectId);
      ps.setLong(3, termId);
      ps.executeUpdate();
      return generated(ps);
    }
  }

  public long assignTeacher(long teacherId, long classSubjectId) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement ps =
            c.prepareStatement(
                "INSERT INTO teacher_assignments(teacher_id,class_subject_id) VALUES(?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setLong(1, teacherId);
      ps.setLong(2, classSubjectId);
      ps.executeUpdate();
      return generated(ps);
    }
  }

  private long insertUser(
      Connection c, String username, String password, String fullName, String email, String role)
      throws SQLException {
    try (PreparedStatement ps =
        c.prepareStatement(
            "INSERT INTO users(username,password_hash,email,full_name,role) VALUES(?,?,?,?,?)",
            PreparedStatement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, required(username, "Username"));
      ps.setString(2, PasswordUtil.hashPassword(password));
      ps.setString(3, email);
      ps.setString(4, required(fullName, "Full name"));
      ps.setString(5, role);
      ps.executeUpdate();
      return generated(ps);
    }
  }

  private long generated(PreparedStatement ps) throws SQLException {
    try (ResultSet rs = ps.getGeneratedKeys()) {
      if (rs.next()) return rs.getLong(1);
    }
    throw new SQLException("Generated key was not returned.");
  }

  private void validateAccount(String u, String p, String n) {
    required(u, "Username");
    required(p, "Password");
    required(n, "Full name");
    if (p.length() < 8)
      throw new IllegalArgumentException("Password must contain at least 8 characters.");
  }

  private String required(String value, String label) {
    if (value == null || value.isBlank())
      throw new IllegalArgumentException(label + " is required.");
    return value.trim();
  }
}
