package com.example.dao;

import com.example.database.DatabaseConnection;
import com.example.model.User;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object for User operations
 * Handles all database interactions for User entity
 */
public class UserDAO {

  private DatabaseConnection dbConnection;

  /**
   * Constructor
   */
  public UserDAO() {
    this.dbConnection = DatabaseConnection.getInstance();
  }

  /**
   * Authenticate user by username and password (DEPRECATED)
   * This method is deprecated - use UserService.authenticate() instead
   * which uses BCrypt for password hashing
   * 
   * @param username Username
   * @param password Password
   * @return User object if authentication successful, null otherwise
   * @deprecated Use UserService.authenticate() with BCrypt instead
   */
  @Deprecated
  public User authenticate(String username, String password) {
    // This method is kept for backward compatibility but should not be used
    // Real authentication should use BCrypt in UserService
    String sql = "SELECT * FROM Users WHERE username = ? AND password = ?";

    try (Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, username);
      stmt.setString(2, password);

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return mapResultSetToUser(rs);
        }
      }
    } catch (SQLException e) {
      System.err.println("Error authenticating user: " + e.getMessage());
    }

    return null;
  }

  /**
   * Find user by username
   * 
   * @param username Username to search for
   * @return User object if found, null otherwise
   */
  public User findByUsername(String username) {
    String sql = "SELECT * FROM Users WHERE username = ?";

    try (Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, username);

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return mapResultSetToUser(rs);
        }
      }
    } catch (SQLException e) {
      System.err.println("Error finding user by username: " + e.getMessage());
    }

    return null;
  }

  /**
   * Find user by email
   * 
   * @param email Email to search for
   * @return User object if found, null otherwise
   */
  public User findByEmail(String email) {
    String sql = "SELECT * FROM Users WHERE email = ?";

    try (Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, email);

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return mapResultSetToUser(rs);
        }
      }
    } catch (SQLException e) {
      System.err.println("Error finding user by email: " + e.getMessage());
    }

    return null;
  }

  /**
   * Create new user
   * 
   * @param user User object to create
   * @return true if creation successful, false otherwise
   */
  public boolean createUser(User user) {
    String sql = "INSERT INTO Users (id, username, email, fullname, password, avatar, roleid, phone, createdday) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      // Generate UUID for user ID
      String userId = UUID.randomUUID().toString();
      user.setId(userId);

      stmt.setString(1, user.getId());
      stmt.setString(2, user.getUsername());
      stmt.setString(3, user.getEmail());
      stmt.setString(4, user.getFullname());
      stmt.setString(5, user.getPassword());
      stmt.setString(6, user.getAvatar());
      stmt.setInt(7, user.getRoleId());
      stmt.setString(8, user.getPhone());

      // Set created day to current timestamp
      Timestamp currentTime = Timestamp.valueOf(LocalDateTime.now());
      stmt.setTimestamp(9, currentTime);

      int rowsAffected = stmt.executeUpdate();
      return rowsAffected > 0;

    } catch (SQLException e) {
      System.err.println("Error creating user: " + e.getMessage());
      return false;
    }
  }

  /**
   * Update user information
   * 
   * @param user User object with updated information
   * @return true if update successful, false otherwise
   */
  public boolean updateUser(User user) {
    String sql = "UPDATE Users SET username = ?, email = ?, fullname = ?, password = ?, " +
        "avatar = ?, roleid = ?, phone = ? WHERE id = ?";

    try (Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, user.getUsername());
      stmt.setString(2, user.getEmail());
      stmt.setString(3, user.getFullname());
      stmt.setString(4, user.getPassword());
      stmt.setString(5, user.getAvatar());
      stmt.setInt(6, user.getRoleId());
      stmt.setString(7, user.getPhone());
      stmt.setString(8, user.getId());

      int rowsAffected = stmt.executeUpdate();
      return rowsAffected > 0;

    } catch (SQLException e) {
      System.err.println("Error updating user: " + e.getMessage());
      return false;
    }
  }

  /**
   * Delete user by ID
   * 
   * @param userId User ID to delete
   * @return true if deletion successful, false otherwise
   */
  public boolean deleteUser(String userId) {
    String sql = "DELETE FROM Users WHERE id = ?";

    try (Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, userId);

      int rowsAffected = stmt.executeUpdate();
      return rowsAffected > 0;

    } catch (SQLException e) {
      System.err.println("Error deleting user: " + e.getMessage());
      return false;
    }
  }

  /**
   * Get all users
   * 
   * @return List of all users
   */
  public List<User> getAllUsers() {
    List<User> users = new ArrayList<>();
    String sql = "SELECT * FROM Users ORDER BY createdday DESC";

    try (Connection conn = dbConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery()) {

      while (rs.next()) {
        users.add(mapResultSetToUser(rs));
      }
    } catch (SQLException e) {
      System.err.println("Error getting all users: " + e.getMessage());
    }

    return users;
  }

  /**
   * Check if username exists
   * 
   * @param username Username to check
   * @return true if username exists, false otherwise
   */
  public boolean usernameExists(String username) {
    return findByUsername(username) != null;
  }

  /**
   * Check if email exists
   * 
   * @param email Email to check
   * @return true if email exists, false otherwise
   */
  public boolean emailExists(String email) {
    return findByEmail(email) != null;
  }

  /**
   * Map ResultSet to User object
   * 
   * @param rs ResultSet from database query
   * @return User object
   * @throws SQLException if mapping fails
   */
  private User mapResultSetToUser(ResultSet rs) throws SQLException {
    User user = new User();
    user.setId(rs.getString("id"));
    user.setUsername(rs.getString("username"));
    user.setEmail(rs.getString("email"));
    user.setFullname(rs.getString("fullname"));
    user.setPassword(rs.getString("password"));
    user.setAvatar(rs.getString("avatar"));
    user.setRoleId(rs.getInt("roleid"));
    user.setPhone(rs.getString("phone"));

    // Handle createdday timestamp
    Timestamp createdDay = rs.getTimestamp("createdday");
    if (createdDay != null) {
      user.setCreatedDay(createdDay.toLocalDateTime());
    }

    return user;
  }
}
