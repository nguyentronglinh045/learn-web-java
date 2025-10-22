package com.example.dao;

import java.time.LocalDateTime;
import java.util.List;

import com.example.model.Category;
import com.example.utils.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

/**
 * Data Access Object for Category entity
 * Handles database operations for Category table using JPA
 */
public class CategoryDAO {

  /**
   * Constructor - JPA based DAO
   */
  public CategoryDAO() {
    // No initialization needed for JPA-based DAO
  }

  /**
   * Get all categories
   */
  public List<Category> getAllCategories() {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<Category> query = em.createQuery(
          "SELECT c FROM Category c ORDER BY c.createdDate DESC", 
          Category.class);
      
      return query.getResultList();
      
    } catch (Exception e) {
      System.err.println("Error getting all categories: " + e.getMessage());
      return List.of(); // Return empty list on error
    } finally {
      em.close();
    }
  }

  /**
   * Get category by ID
   */
  public Category getCategoryById(String id) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      return em.find(Category.class, id);
    } catch (Exception e) {
      System.err.println("Error getting category by ID: " + e.getMessage());
      return null;
    } finally {
      em.close();
    }
  }

  /**
   * Insert new category
   */
  public boolean insertCategory(Category category) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      em.getTransaction().begin();
      
      // Set timestamps if not already set
      if (category.getCreatedDate() == null) {
        category.setCreatedDate(LocalDateTime.now());
      }
      if (category.getUpdatedDate() == null) {
        category.setUpdatedDate(LocalDateTime.now());
      }
      
      em.persist(category);
      em.getTransaction().commit();
      return true;
      
    } catch (Exception e) {
      if (em.getTransaction().isActive()) {
        em.getTransaction().rollback();
      }
      System.err.println("Error inserting category: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }

  /**
   * Update existing category
   */
  public boolean updateCategory(Category category) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      em.getTransaction().begin();
      
      // Set updated timestamp
      category.setUpdatedDate(LocalDateTime.now());
      
      em.merge(category);
      em.getTransaction().commit();
      return true;
      
    } catch (Exception e) {
      if (em.getTransaction().isActive()) {
        em.getTransaction().rollback();
      }
      System.err.println("Error updating category: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }

  /**
   * Delete category
   */
  public boolean deleteCategory(String id) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      em.getTransaction().begin();
      
      Category category = em.find(Category.class, id);
      if (category != null) {
        em.remove(category);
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
      System.err.println("Error deleting category: " + e.getMessage());
      return false;
    } finally {
      em.close();
    }
  }

  /**
   * Search categories by name or description
   */
  public List<Category> searchCategories(String keyword) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<Category> query = em.createQuery(
          "SELECT c FROM Category c WHERE c.name LIKE :keyword OR c.description LIKE :keyword ORDER BY c.createdDate DESC", 
          Category.class);
      
      String searchPattern = "%" + keyword + "%";
      query.setParameter("keyword", searchPattern);
      
      return query.getResultList();
      
    } catch (Exception e) {
      System.err.println("Error searching categories: " + e.getMessage());
      return List.of();
    } finally {
      em.close();
    }
  }

  /**
   * Get total count of categories
   */
  public int getTotalCount() {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<Long> query = em.createQuery(
          "SELECT COUNT(c) FROM Category c", 
          Long.class);
      
      return query.getSingleResult().intValue();
      
    } catch (Exception e) {
      System.err.println("Error getting total count: " + e.getMessage());
      return 0;
    } finally {
      em.close();
    }
  }

  /**
   * Get categories with pagination
   */
  public List<Category> getCategoriesWithPagination(int offset, int limit) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<Category> query = em.createQuery(
          "SELECT c FROM Category c ORDER BY c.createdDate DESC", 
          Category.class);
      
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      
      return query.getResultList();
      
    } catch (Exception e) {
      System.err.println("Error getting paginated categories: " + e.getMessage());
      return List.of();
    } finally {
      em.close();
    }
  }
}