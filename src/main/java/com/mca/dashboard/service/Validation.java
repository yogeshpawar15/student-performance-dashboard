package com.mca.dashboard.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public final class Validation {
  private Validation() {}

  public static void check(String key, String value) {
    if (value == null || value.isBlank()) return;
    int limit =
        switch (key) {
          case "phone" -> 15;
          case "section", "academicYear" -> 20;
          case "admissionNumber", "employeeNumber", "classCode", "subjectCode", "rollNumber" -> 30;
          case "username", "termName", "room" -> 50;
          case "name",
              "designation",
              "fullName",
              "email",
              "programName",
              "className",
              "subjectName" ->
              100;
          case "topic" -> 200;
          case "remarks" -> 255;
          case "requestedValue" -> 500;
          default -> 1000;
        };
    if (value.length() > limit) throw new IllegalArgumentException(key + " is too long.");
    boolean ok =
        switch (key) {
          case "email" -> value.matches("[^@\\s]+@[^@\\s]+[.][^@\\s]+");
          case "phone" -> value.matches("[+]?[0-9]{7,15}");
          case "dateOfBirth" -> LocalDate.parse(value).isBefore(LocalDate.now());
          case "date",
              "assessmentDate",
              "startDate",
              "endDate",
              "effectiveFrom",
              "effectiveTo",
              "enrollmentDate" ->
              LocalDate.parse(value).getYear() >= 1000;
          case "marks", "maxMarks" -> {
            BigDecimal n = new BigDecimal(value);
            yield n.scale() <= 2
                && n.signum() >= 0
                && n.compareTo(new BigDecimal("99999.99")) <= 0
                && (!key.equals("maxMarks") || n.signum() > 0);
          }
          case "type" ->
              Set.of(
                      "INTERNAL",
                      "ASSIGNMENT",
                      "PRACTICAL",
                      "MIDTERM",
                      "FINAL",
                      "OTHER",
                      "PROFILE",
                      "ATTENDANCE",
                      "MARKS")
                  .contains(value);
          case "yearLevel" -> Integer.parseInt(value) > 0 && Integer.parseInt(value) <= 10;
          case "sessionNumber" -> Integer.parseInt(value) > 0 && Integer.parseInt(value) <= 127;
          case "status" -> Set.of("ACTIVE", "UPCOMING", "COMPLETED", "CANCELLED").contains(value);
          case "credits" -> new BigDecimal(value).signum() >= 0;
          default -> true;
        };
    if (!ok) throw new IllegalArgumentException("Invalid " + key + ".");
  }
}
