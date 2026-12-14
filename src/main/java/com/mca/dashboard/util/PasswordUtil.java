package com.mca.dashboard.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

  private PasswordUtil() {
    // Prevent object creation
  }

  public static String hashPassword(String plainPassword) {

    if (plainPassword == null
        || plainPassword.isBlank()
        || plainPassword.length() < 8
        || plainPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
      throw new IllegalArgumentException("Use at least 8 characters and at most 72 UTF-8 bytes.");
    }

    return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
  }

  public static boolean verifyPassword(String plainPassword, String hashedPassword) {

    if (plainPassword == null
        || hashedPassword == null
        || plainPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
      return false;
    }

    try {
      return BCrypt.checkpw(plainPassword, hashedPassword);
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
}
