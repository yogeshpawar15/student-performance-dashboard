package com.mca.dashboard.util;

import com.mca.dashboard.dao.UserDAO;
import java.io.Console;
import java.util.Arrays;

public class AdminSetup {

  public static void main(String[] args) throws Exception {

    Console console = System.console();

    if (console == null) {
      System.out.println("Please run this program from an interactive terminal.");
      return;
    }

    System.out.println("=== Admin Account Setup ===");

    String username = console.readLine("Username: ");
    String fullName = console.readLine("Full name: ");
    String email = console.readLine("Email (optional): ");

    char[] password = console.readPassword("Password: ");
    char[] confirmPassword = console.readPassword("Confirm password: ");

    try {
      if (!Arrays.equals(password, confirmPassword)) {
        System.out.println("Passwords do not match!");
        return;
      }

      long userId = new UserDAO().createAdmin(username, fullName, email, new String(password));

      System.out.println("Admin account created successfully!");
      System.out.println("User ID: " + userId);

    } finally {
      Arrays.fill(password, '\0');
      Arrays.fill(confirmPassword, '\0');
    }
  }
}
