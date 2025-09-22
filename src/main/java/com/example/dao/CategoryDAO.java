package com.example.dao;

import com.example.model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Category entity
 * Handles database operations for Category table
 */
public class CategoryDAO {

  // Database connection details - Load from properties file
  private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=WebJAVA;encrypt=true;trustServerCertificate=true";
  private static final String DB_USER = "sa";
  private static final String DB_PASSWORD = "123456";

  // SQL Queries
  private static final String SELECT_ALL = "SELECT * FROM Categories ORDER BY createdDate DESC";
  private static final String SELECT_BY_ID = "SELECT * FROM Categories WHERE id = ?";
  private static final String INSERT_CATEGORY = "INSERT INTO Categories (id, name, description, image, status, createdDate, updatedDate) "
      +
      "VALUES (?, ?, ?, ?, ?, ?, ?)";
  private static final String UPDATE_CATEGORY = "UPDATE Categories SET name = ?, description = ?, image = ?, status = ?, updatedDate = ? "
      +
      "WHERE id = ?";
  private static final String DELETE_CATEGORY = "DELETE FROM Categories WHERE id = ?";
  private static final String SEARCH_CATEGORIES = "SELECT * FROM Categories WHERE name LIKE ? OR description LIKE ? ORDER BY createdDate DESC";
  private static final String COUNT_CATEGORIES = "SELECT COUNT(*) FROM Categories";

  /**
   * Get database connection
   */
  private Connection getConnection() throws SQLException {
    try {
      Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
      return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    } catch (ClassNotFoundException e) {
      throw new SQLException("SQL Server JDBC Driver not found", e);
    }
  }

  /**
   * Get all categories
   */
  public List<Category> getAllCategories() {
    List<Category> categories = new ArrayList<>();
    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(SELECT_ALL);
        ResultSet rs = stmt.executeQuery()) {

      while (rs.next()) {
        categories.add(mapResultSetToCategory(rs));
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return categories;
  }

  /**
   * Get category by ID
   */
  public Category getCategoryById(String id) {
    Category category = null;
    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {

      stmt.setString(1, id);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          category = mapResultSetToCategory(rs);
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return category;
  }

  /**
   * Insert new category
   */
  public boolean insertCategory(Category category) {
    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(INSERT_CATEGORY)) {

      stmt.setString(1, category.getId());
      stmt.setString(2, category.getName());
      stmt.setString(3, category.getDescription());
      stmt.setString(4, category.getImage());
      stmt.setBoolean(5, category.isStatus());
      stmt.setTimestamp(6, new Timestamp(category.getCreatedDate().getTime()));
      stmt.setTimestamp(7, new Timestamp(category.getUpdatedDate().getTime()));

      return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  /**
   * Update existing category
   */
  public boolean updateCategory(Category category) {
    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(UPDATE_CATEGORY)) {

      stmt.setString(1, category.getName());
      stmt.setString(2, category.getDescription());
      stmt.setString(3, category.getImage());
      stmt.setBoolean(4, category.isStatus());
      stmt.setTimestamp(5, new Timestamp(category.getUpdatedDate().getTime()));
      stmt.setString(6, category.getId());

      return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  /**
   * Delete category
   */
  public boolean deleteCategory(String id) {
    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(DELETE_CATEGORY)) {

      stmt.setString(1, id);
      return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  /**
   * Search categories by name or description
   */
  public List<Category> searchCategories(String keyword) {
    List<Category> categories = new ArrayList<>();
    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(SEARCH_CATEGORIES)) {

      String searchPattern = "%" + keyword + "%";
      stmt.setString(1, searchPattern);
      stmt.setString(2, searchPattern);

      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          categories.add(mapResultSetToCategory(rs));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return categories;
  }

  /**
   * Get total count of categories
   */
  public int getTotalCount() {
    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(COUNT_CATEGORIES);
        ResultSet rs = stmt.executeQuery()) {

      if (rs.next()) {
        return rs.getInt(1);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return 0;
  }

  /**
   * Get categories with pagination
   */
  public List<Category> getCategoriesWithPagination(int offset, int limit) {
    List<Category> categories = new ArrayList<>();
    String query = SELECT_ALL + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(query)) {

      stmt.setInt(1, offset);
      stmt.setInt(2, limit);

      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          categories.add(mapResultSetToCategory(rs));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return categories;
  }

  /**
   * Map ResultSet to Category object
   */
  private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
    Category category = new Category();
    category.setId(rs.getString("id"));
    category.setName(rs.getString("name"));
    category.setDescription(rs.getString("description"));
    category.setImage(rs.getString("image"));
    category.setStatus(rs.getBoolean("status"));
    category.setCreatedDate(rs.getTimestamp("createdDate"));
    category.setUpdatedDate(rs.getTimestamp("updatedDate"));
    return category;
  }

  /**
   * Test database connection
   */
  public boolean testConnection() {
    try (Connection conn = getConnection()) {
      return conn != null && !conn.isClosed();
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }
}