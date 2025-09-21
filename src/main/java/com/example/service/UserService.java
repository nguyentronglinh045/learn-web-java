package com.example.service;

import com.example.dao.UserDAO;
import com.example.model.User;
import org.mindrot.jbcrypt.BCrypt;
import java.util.List;

/**
 * Service layer for User business logic
 * Handles user authentication, registration, and management operations
 */
public class UserService {
  private UserDAO userDAO;

  /**
   * Constructor
   */
  public UserService() {
    this.userDAO = new UserDAO();
  }

  /**
   * Authenticate user with username and password
   * 
   * @param username Username
   * @param password Plain text password
   * @return User object if authentication successful, null otherwise
   */
  public User authenticate(String username, String password) {
    if (username == null || username.trim().isEmpty() ||
        password == null || password.trim().isEmpty()) {
      return null;
    }

    // Get user by username (password will be hashed in database)
    User user = userDAO.findByUsername(username.trim());
    if (user != null) {
      // Check password using BCrypt
      if (BCrypt.checkpw(password, user.getPassword())) {
        return user;
      }
    }

    return null;
  }

  /**
   * Register new user
   * 
   * @param username Username
   * @param email    Email address
   * @param fullname Full name
   * @param password Plain text password (will be hashed)
   * @param phone    Phone number (optional)
   * @return User object if registration successful, null otherwise
   */
  public User registerUser(String username, String email, String fullname, String password, String phone) {
    // Validate input parameters
    if (!isValidRegistrationData(username, email, fullname, password)) {
      return null;
    }

    // Check if username already exists
    if (userDAO.usernameExists(username)) {
      System.err.println("Username already exists: " + username);
      return null;
    }

    // Check if email already exists
    if (userDAO.emailExists(email)) {
      System.err.println("Email already exists: " + email);
      return null;
    }

    // Hash password using BCrypt
    String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

    // Create new user with default role (roleId = 1 for regular user)
    User newUser = new User();
    newUser.setUsername(username.trim());
    newUser.setEmail(email.trim());
    newUser.setFullname(fullname.trim());
    newUser.setPassword(hashedPassword); // Store hashed password
    newUser.setPhone(phone != null ? phone.trim() : null);
    newUser.setRoleId(1); // Default role for regular users
    newUser.setAvatar(null); // No avatar initially

    // Save user to database
    if (userDAO.createUser(newUser)) {
      System.out.println("User registered successfully: " + username);
      return newUser;
    } else {
      System.err.println("Failed to register user: " + username);
      return null;
    }
  }

  /**
   * Get user by username
   * 
   * @param username Username
   * @return User object if found, null otherwise
   */
  public User getUserByUsername(String username) {
    if (username == null || username.trim().isEmpty()) {
      return null;
    }

    return userDAO.findByUsername(username.trim());
  }

  /**
   * Get user by email
   * 
   * @param email Email address
   * @return User object if found, null otherwise
   */
  public User getUserByEmail(String email) {
    if (email == null || email.trim().isEmpty()) {
      return null;
    }

    return userDAO.findByEmail(email.trim());
  }

  /**
   * Update user information
   * 
   * @param user User object with updated information
   * @return true if update successful, false otherwise
   */
  public boolean updateUser(User user) {
    if (user == null || user.getId() == null) {
      return false;
    }

    return userDAO.updateUser(user);
  }

  /**
   * Delete user
   * 
   * @param userId User ID
   * @return true if deletion successful, false otherwise
   */
  public boolean deleteUser(String userId) {
    if (userId == null || userId.trim().isEmpty()) {
      return false;
    }

    return userDAO.deleteUser(userId.trim());
  }

  /**
   * Get all users
   * 
   * @return List of all users
   */
  public List<User> getAllUsers() {
    return userDAO.getAllUsers();
  }

  /**
   * Check if username exists
   * 
   * @param username Username to check
   * @return true if username exists, false otherwise
   */
  public boolean usernameExists(String username) {
    if (username == null || username.trim().isEmpty()) {
      return false;
    }

    return userDAO.usernameExists(username.trim());
  }

  /**
   * Check if email exists
   * 
   * @param email Email to check
   * @return true if email exists, false otherwise
   */
  public boolean emailExists(String email) {
    if (email == null || email.trim().isEmpty()) {
      return false;
    }

    return userDAO.emailExists(email.trim());
  }

  /**
   * Validate registration data
   * 
   * @param username Username
   * @param email    Email
   * @param fullname Full name
   * @param password Password
   * @return true if data is valid, false otherwise
   */
  private boolean isValidRegistrationData(String username, String email, String fullname, String password) {
    // Check for null or empty values
    if (username == null || username.trim().isEmpty()) {
      System.err.println("Username is required");
      return false;
    }

    if (email == null || email.trim().isEmpty()) {
      System.err.println("Email is required");
      return false;
    }

    if (fullname == null || fullname.trim().isEmpty()) {
      System.err.println("Full name is required");
      return false;
    }

    if (password == null || password.trim().isEmpty()) {
      System.err.println("Password is required");
      return false;
    }

    // Validate username length and format
    if (username.trim().length() < 3 || username.trim().length() > 50) {
      System.err.println("Username must be between 3 and 50 characters");
      return false;
    }

    // Validate email format (basic validation)
    if (!isValidEmail(email.trim())) {
      System.err.println("Invalid email format");
      return false;
    }

    // Validate password length
    if (password.length() < 6) {
      System.err.println("Password must be at least 6 characters long");
      return false;
    }

    return true;
  }

  /**
   * Basic email validation
   * 
   * @param email Email to validate
   * @return true if email format is valid, false otherwise
   */
  private boolean isValidEmail(String email) {
    return email.contains("@") && email.contains(".") && email.length() > 5;
  }
}
