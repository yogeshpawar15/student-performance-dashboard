package com.mca.dashboard.util;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central JDBC connection provider. Prefer an external Tomcat config file so database credentials
 * are not packaged inside the WAR.
 */
public final class DBConnection {

  private static final String URL;
  private static final String USER;
  private static final String PASSWORD;

  static {
    Properties properties = new Properties();
    String configPath = System.getProperty("spd.db.config");
    if (isBlank(configPath)) {
      configPath = System.getenv("SPD_DB_CONFIG");
    }
    if (isBlank(configPath)) {
      String catalinaBase = System.getenv("CATALINA_BASE");
      if (!isBlank(catalinaBase)) {
        configPath =
            Path.of(catalinaBase, "conf", "student-performance-dashboard-db.properties").toString();
      }
    }

    try {
      if (!isBlank(configPath) && Files.isRegularFile(Path.of(configPath))) {
        try (InputStream input = Files.newInputStream(Path.of(configPath))) {
          properties.load(input);
        }
      } else {
        // Optional compatibility fallback for local development.
        try (InputStream input =
            DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
          if (input != null) {
            properties.load(input);
          }
        }
      }
    } catch (Exception e) {
      throw new ExceptionInInitializerError(
          "Could not read database configuration: " + e.getMessage());
    }

    URL = firstNonBlank(System.getenv("DB_URL"), properties.getProperty("db.url"));
    USER = firstNonBlank(System.getenv("DB_USERNAME"), properties.getProperty("db.username"));
    PASSWORD = firstNonBlank(System.getenv("DB_PASSWORD"), properties.getProperty("db.password"));

    if (isBlank(URL) || isBlank(USER) || isBlank(PASSWORD) || "CHANGE_ME".equals(PASSWORD)) {
      throw new ExceptionInInitializerError(
          "Database configuration missing. Set DB_URL/DB_USERNAME/DB_PASSWORD "
              + "or configure CATALINA_BASE/conf/student-performance-dashboard-db.properties.");
    }

    try {
      Class.forName("com.mysql.cj.jdbc.Driver");
    } catch (ClassNotFoundException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private DBConnection() {}

  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(URL, USER, PASSWORD);
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private static String firstNonBlank(String first, String second) {
    return !isBlank(first) ? first : second;
  }
}
