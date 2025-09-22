package com.example.service;

import com.example.dao.CategoryDAO;
import com.example.model.Category;
import java.io.File;
import java.util.Date;
import java.util.List;

/**
 * Service layer for Category management
 * Handles business logic and coordinates between Controller and DAO
 */
public class CategoryService {

  private CategoryDAO categoryDAO;

  public CategoryService() {
    this.categoryDAO = new CategoryDAO();
  }

  /**
   * Get all categories
   */
  public List<Category> getAllCategories() {
    return categoryDAO.getAllCategories();
  }

  /**
   * Get category by ID
   */
  public Category getCategoryById(String id) {
    if (id == null || id.trim().isEmpty()) {
      return null;
    }
    return categoryDAO.getCategoryById(id);
  }

  /**
   * Create new category
   */
  public boolean createCategory(Category category) {
    if (category == null) {
      return false;
    }

    // Validate required fields
    if (!isValidCategory(category)) {
      return false;
    }

    // Set timestamps
    Date now = new Date();
    category.setCreatedDate(now);
    category.setUpdatedDate(now);

    return categoryDAO.insertCategory(category);
  }

  /**
   * Update existing category
   */
  public boolean updateCategory(Category category) {
    if (category == null || category.getId() == null) {
      return false;
    }

    // Validate required fields
    if (!isValidCategory(category)) {
      return false;
    }

    // Check if category exists
    Category existingCategory = categoryDAO.getCategoryById(category.getId());
    if (existingCategory == null) {
      return false;
    }

    // Keep original created date
    category.setCreatedDate(existingCategory.getCreatedDate());
    category.setUpdatedDate(new Date());

    return categoryDAO.updateCategory(category);
  }

  /**
   * Delete category
   */
  public boolean deleteCategory(String id) {
    if (id == null || id.trim().isEmpty()) {
      return false;
    }

    // Get category to check if it has an image
    Category category = categoryDAO.getCategoryById(id);
    if (category != null && category.getImage() != null) {
      // Delete the image file
      deleteImageFile(category.getImage());
    }

    return categoryDAO.deleteCategory(id);
  }

  /**
   * Search categories
   */
  public List<Category> searchCategories(String keyword) {
    if (keyword == null || keyword.trim().isEmpty()) {
      return getAllCategories();
    }
    return categoryDAO.searchCategories(keyword.trim());
  }

  /**
   * Get categories with pagination
   */
  public List<Category> getCategoriesWithPagination(int page, int size) {
    if (page < 1)
      page = 1;
    if (size < 1)
      size = 10;

    int offset = (page - 1) * size;
    return categoryDAO.getCategoriesWithPagination(offset, size);
  }

  /**
   * Get total count of categories
   */
  public int getTotalCount() {
    return categoryDAO.getTotalCount();
  }

  /**
   * Calculate total pages for pagination
   */
  public int getTotalPages(int pageSize) {
    if (pageSize <= 0)
      pageSize = 10;
    int totalCount = getTotalCount();
    return (int) Math.ceil((double) totalCount / pageSize);
  }

  /**
   * Toggle category status
   */
  public boolean toggleCategoryStatus(String id) {
    Category category = getCategoryById(id);
    if (category == null) {
      return false;
    }

    category.setStatus(!category.isStatus());
    category.setUpdatedDate(new Date());

    return categoryDAO.updateCategory(category);
  }

  /**
   * Validate category data
   */
  private boolean isValidCategory(Category category) {
    if (category.getName() == null || category.getName().trim().isEmpty()) {
      return false;
    }

    if (category.getName().length() > 100) {
      return false;
    }

    if (category.getDescription() != null && category.getDescription().length() > 500) {
      return false;
    }

    return true;
  }

  /**
   * Delete image file from file system
   */
  private void deleteImageFile(String imagePath) {
    if (imagePath == null || imagePath.isEmpty()) {
      return;
    }

    try {
      // Construct full path to the image file
      String uploadsDir = System.getProperty("catalina.home") + "/webapps/WebJava/uploads/";
      File imageFile = new File(uploadsDir + imagePath);

      if (imageFile.exists()) {
        imageFile.delete();
      }
    } catch (Exception e) {
      System.err.println("Error deleting image file: " + e.getMessage());
    }
  }

  /**
   * Check if category name already exists (for unique validation)
   */
  public boolean isCategoryNameExists(String name, String excludeId) {
    List<Category> allCategories = getAllCategories();
    for (Category category : allCategories) {
      if (category.getName().equalsIgnoreCase(name.trim())) {
        // If excludeId is provided, skip the category with that ID (for updates)
        if (excludeId != null && excludeId.equals(category.getId())) {
          continue;
        }
        return true;
      }
    }
    return false;
  }

  /**
   * Get active categories only
   */
  public List<Category> getActiveCategories() {
    List<Category> allCategories = getAllCategories();
    allCategories.removeIf(category -> !category.isStatus());
    return allCategories;
  }

  /**
   * Test database connection
   */
  public boolean testDatabaseConnection() {
    return categoryDAO.testConnection();
  }
}