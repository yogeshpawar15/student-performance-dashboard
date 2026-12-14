package com.mca.dashboard.model;

public class User {

  private long userId;
  private String username;
  private String fullName;
  private String role;
  private String accountStatus;

  public User(long userId, String username, String fullName, String role, String accountStatus) {
    this.userId = userId;
    this.username = username;
    this.fullName = fullName;
    this.role = role;
    this.accountStatus = accountStatus;
  }

  public long getUserId() {
    return userId;
  }

  public String getUsername() {
    return username;
  }

  public String getFullName() {
    return fullName;
  }

  public String getRole() {
    return role;
  }

  public String getAccountStatus() {
    return accountStatus;
  }
}
