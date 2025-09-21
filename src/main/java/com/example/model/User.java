package com.example.model;

import java.time.LocalDateTime;

/**
 * User model class representing user data from database
 * Maps to Users table in SQL Server database
 */
public class User {
  private String id; // Primary key
  private String username; // Unique username
  private String email; // User email
  private String fullname; // Full name
  private String password; // Encrypted password
  private String avatar; // Avatar URL (nullable)
  private int roleId; // Role ID (foreign key)
  private String phone; // Phone number (nullable)
  private LocalDateTime createdDay; // Creation date (nullable)

  /**
   * Default constructor
   */
  public User() {
  }

  /**
   * Constructor with basic user information
   * 
   * @param id       User ID
   * @param username Username
   * @param email    Email address
   * @param fullname Full name
   * @param password Password
   * @param roleId   Role ID
   */
  public User(String id, String username, String email, String fullname, String password, int roleId) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.fullname = fullname;
    this.password = password;
    this.roleId = roleId;
  }

  /**
   * Full constructor with all fields
   * 
   * @param id         User ID
   * @param username   Username
   * @param email      Email address
   * @param fullname   Full name
   * @param password   Password
   * @param avatar     Avatar URL
   * @param roleId     Role ID
   * @param phone      Phone number
   * @param createdDay Creation date
   */
  public User(String id, String username, String email, String fullname, String password,
      String avatar, int roleId, String phone, LocalDateTime createdDay) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.fullname = fullname;
    this.password = password;
    this.avatar = avatar;
    this.roleId = roleId;
    this.phone = phone;
    this.createdDay = createdDay;
  }

  // Getters and setters
  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getFullname() {
    return fullname;
  }

  public void setFullname(String fullname) {
    this.fullname = fullname;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getAvatar() {
    return avatar;
  }

  public void setAvatar(String avatar) {
    this.avatar = avatar;
  }

  public int getRoleId() {
    return roleId;
  }

  public void setRoleId(int roleId) {
    this.roleId = roleId;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public LocalDateTime getCreatedDay() {
    return createdDay;
  }

  public void setCreatedDay(LocalDateTime createdDay) {
    this.createdDay = createdDay;
  }

  @Override
  public String toString() {
    return "User{" +
        "id='" + id + '\'' +
        ", username='" + username + '\'' +
        ", email='" + email + '\'' +
        ", fullname='" + fullname + '\'' +
        ", roleId=" + roleId +
        ", phone='" + phone + '\'' +
        ", createdDay=" + createdDay +
        '}';
  }
}
