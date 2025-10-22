package com.example.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.example.model.User;
import com.example.utils.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

/**
 * Data Access Object for User operations
 * Handles all database interactions for User entity using JPA
 */
public class UserDAO {

  /**
   * Constructor - No longer needs DatabaseConnection
   */
  public UserDAO() {
    // JPA-based DAO - no initialization needed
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
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<User> query = em.createQuery(
          "SELECT u FROM User u WHERE u.username = :username AND u.password = :password", 
          User.class);
      query.setParameter("username", username);
      query.setParameter("password", password);
      
      return query.getSingleResult();
    } catch (NoResultException e) {
      return null;
    } catch (Exception e) {
      System.err.println("Error authenticating user: " + e.getMessage());
      return null;
    } finally {
      em.close();
    }
  }

  /**
   * Find user by username
   * 
   * @param username Username to search for
   * @return User object if found, null otherwise
   */
  public User findByUsername(String username) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<User> query = em.createQuery(
          "SELECT u FROM User u WHERE u.username = :username", 
          User.class);
      query.setParameter("username", username);
      
      return query.getSingleResult();
    } catch (NoResultException e) {
      return null;
    } catch (Exception e) {
      System.err.println("Error finding user by username: " + e.getMessage());
      return null;
    } finally {
      em.close();
    }
  }

  /**
   * Find user by email
   * 
   * @param email Email to search for
   * @return User object if found, null otherwise
   */
  public User findByEmail(String email) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<User> query = em.createQuery(
          "SELECT u FROM User u WHERE u.email = :email", 
          User.class);
      query.setParameter("email", email);
      
      return query.getSingleResult();
    } catch (NoResultException e) {
      return null;
    } catch (Exception e) {
      System.err.println("Error finding user by email: " + e.getMessage());
      return null;
    } finally {
      em.close();
    }
  }

  /**
   * Create new user
   * 
   * @param user User object to create
   * @return true if creation successful, false otherwise
   */
  public boolean createUser(User user) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      em.getTransaction().begin();
      
      // Generate UUID for user ID if not already set
      if (user.getId() == null || user.getId().isEmpty()) {
        user.setId(UUID.randomUUID().toString());
      }
      
      // Set created day to current timestamp if not set
      if (user.getCreatedDay() == null) {
        user.setCreatedDay(LocalDateTime.now());
      }
      
      em.persist(user);
      em.getTransaction().commit();
      return true;
      
    } catch (Exception e) {
      if (em.getTransaction().isActive()) {
        em.getTransaction().rollback();
      }
      System.err.println("Error creating user: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }

  /**
   * Update user information
   * 
   * @param user User object with updated information
   * @return true if update successful, false otherwise
   */
  public boolean updateUser(User user) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      em.getTransaction().begin();
      
      // Merge the user entity (update if exists)
      em.merge(user);
      
      em.getTransaction().commit();
      return true;
      
    } catch (Exception e) {
      if (em.getTransaction().isActive()) {
        em.getTransaction().rollback();
      }
      System.err.println("Error updating user: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }

  /**
   * Delete user by ID
   * 
   * @param userId User ID to delete
   * @return true if deletion successful, false otherwise
   */
  public boolean deleteUser(String userId) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      em.getTransaction().begin();
      
      // Find the user by ID
      User user = em.find(User.class, userId);
      if (user != null) {
        em.remove(user);
        em.getTransaction().commit();
        return true;
      } else {
        em.getTransaction().rollback();
        return false;
      }
      
    } catch (Exception e) {
      if (em.getTransaction().isActive()) {
        em.getTransaction().rollback();
      }
      System.err.println("Error deleting user: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }

  /**
   * Get all users
   * 
   * @return List of all users
   */
  public List<User> getAllUsers() {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<User> query = em.createQuery(
          "SELECT u FROM User u ORDER BY u.createdDay DESC", 
          User.class);
      
      return query.getResultList();
      
    } catch (Exception e) {
      System.err.println("Error getting all users: " + e.getMessage());
      return List.of(); // Return empty list on error
    } finally {
      em.close();
    }
  }

  /**
   * Check if username exists
   * 
   * @param username Username to check
   * @return true if username exists, false otherwise
   */
  public boolean usernameExists(String username) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<Long> query = em.createQuery(
          "SELECT COUNT(u) FROM User u WHERE u.username = :username", 
          Long.class);
      query.setParameter("username", username);
      
      return query.getSingleResult() > 0;
      
    } catch (Exception e) {
      System.err.println("Error checking username exists: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }

  /**
   * Check if email exists
   * 
   * @param email Email to check
   * @return true if email exists, false otherwise
   */
  public boolean emailExists(String email) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<Long> query = em.createQuery(
          "SELECT COUNT(u) FROM User u WHERE u.email = :email", 
          Long.class);
      query.setParameter("email", email);
      
      return query.getSingleResult() > 0;
      
    } catch (Exception e) {
      System.err.println("Error checking email exists: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }
}
