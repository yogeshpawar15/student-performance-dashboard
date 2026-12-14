package com.mca.dashboard.dao;

import com.mca.dashboard.model.User;
import com.mca.dashboard.util.DBConnection;
import com.mca.dashboard.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class UserDAO {

  public long createAdmin(String username, String fullName, String email, String password)
      throws Exception {

    String checkSql = "SELECT user_id FROM users WHERE username = ?";

    String insertSql =
        """
        INSERT INTO users (username, password_hash, email, full_name, role)
        VALUES (?, ?, ?, ?, 'ADMIN')
        """;

    try (Connection connection = DBConnection.getConnection()) {

      try (PreparedStatement check = connection.prepareStatement(checkSql)) {
        check.setString(1, username);

        try (ResultSet rs = check.executeQuery()) {
          if (rs.next()) {
            throw new IllegalArgumentException("Username already exists!");
          }
        }
      }

      String hashedPassword = PasswordUtil.hashPassword(password);

      try (PreparedStatement statement =
          connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

        statement.setString(1, username);
        statement.setString(2, hashedPassword);

        if (email == null || email.isBlank()) {
          statement.setNull(3, java.sql.Types.VARCHAR);
        } else {
          statement.setString(3, email);
        }

        statement.setString(4, fullName);
        statement.executeUpdate();

        try (ResultSet keys = statement.getGeneratedKeys()) {
          if (keys.next()) {
            return keys.getLong(1);
          }
        }
      }
    }

    throw new Exception("Admin creation failed!");
  }

  // Authenticate user during login
  public User login(String username, String password) throws Exception {

    String sql =
        """
        SELECT user_id, username, full_name, password_hash, role, account_status
        FROM users
        WHERE username = ?
        """;

    try (Connection connection = DBConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {

      statement.setString(1, username);

      try (ResultSet rs = statement.executeQuery()) {

        if (rs.next()) {

          String storedHash = rs.getString("password_hash");
          String status = rs.getString("account_status");

          if (!"ACTIVE".equals(status)) {
            return null;
          }

          if (PasswordUtil.verifyPassword(password, storedHash)) {

            return new User(
                rs.getLong("user_id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("role"),
                status);
          }
        }
      }
    }

    return null;
  }
}
