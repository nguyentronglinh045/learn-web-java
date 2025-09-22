package com.example.controller;

import com.example.model.Category;
import com.example.service.CategoryService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * CategoryServlet handles CRUD operations and file upload for Categories
 * Supports: List, Create, Read, Update, Delete, Upload Image
 */
@WebServlet("/categories/*")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1 MB
    maxFileSize = 1024 * 1024 * 5, // 5 MB
    maxRequestSize = 1024 * 1024 * 10 // 10 MB
)
public class CategoryServlet extends HttpServlet {

  private CategoryService categoryService;
  private static final String UPLOAD_DIR = "uploads";
  private static final String[] ALLOWED_EXTENSIONS = { ".jpg", ".jpeg", ".png", ".gif" };

  @Override
  public void init() throws ServletException {
    categoryService = new CategoryService();
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String pathInfo = request.getPathInfo();
    String action = getActionFromPath(pathInfo);

    switch (action) {
      case "list":
        handleList(request, response);
        break;
      case "new":
        handleNew(request, response);
        break;
      case "edit":
        handleEdit(request, response);
        break;
      case "delete":
        handleDelete(request, response);
        break;
      case "toggle":
        handleToggleStatus(request, response);
        break;
      case "search":
        handleSearch(request, response);
        break;
      default:
        handleList(request, response);
        break;
    }
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String pathInfo = request.getPathInfo();
    String action = getActionFromPath(pathInfo);

    switch (action) {
      case "create":
        handleCreate(request, response);
        break;
      case "update":
        handleUpdate(request, response);
        break;
      default:
        response.sendRedirect(request.getContextPath() + "/categories");
        break;
    }
  }

  /**
   * Extract action from URL path
   */
  private String getActionFromPath(String pathInfo) {
    if (pathInfo == null || pathInfo.equals("/")) {
      return "list";
    }

    String[] pathParts = pathInfo.split("/");
    if (pathParts.length > 1) {
      return pathParts[1];
    }

    return "list";
  }

  /**
   * Handle list categories
   */
  private void handleList(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    try {
      // Get pagination parameters
      int page = 1;
      int size = 10;

      String pageParam = request.getParameter("page");
      String sizeParam = request.getParameter("size");

      if (pageParam != null && !pageParam.isEmpty()) {
        page = Integer.parseInt(pageParam);
      }
      if (sizeParam != null && !sizeParam.isEmpty()) {
        size = Integer.parseInt(sizeParam);
      }

      List<Category> categories = categoryService.getCategoriesWithPagination(page, size);
      int totalPages = categoryService.getTotalPages(size);
      int totalCount = categoryService.getTotalCount();

      request.setAttribute("categories", categories);
      request.setAttribute("currentPage", page);
      request.setAttribute("totalPages", totalPages);
      request.setAttribute("totalCount", totalCount);
      request.setAttribute("pageSize", size);

      request.getRequestDispatcher("/WEB-INF/views/category-list.jsp").forward(request, response);

    } catch (Exception e) {
      e.printStackTrace();
      request.setAttribute("error", "Error loading categories: " + e.getMessage());
      request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }
  }

  /**
   * Handle new category form
   */
  private void handleNew(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    request.setAttribute("action", "create");
    request.setAttribute("category", new Category());
    request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
  }

  /**
   * Handle edit category form
   */
  private void handleEdit(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String id = request.getParameter("id");
    if (id == null || id.isEmpty()) {
      response.sendRedirect(request.getContextPath() + "/categories");
      return;
    }

    Category category = categoryService.getCategoryById(id);
    if (category == null) {
      request.setAttribute("error", "Category not found");
      request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
      return;
    }

    request.setAttribute("action", "update");
    request.setAttribute("category", category);
    request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
  }

  /**
   * Handle create new category
   */
  private void handleCreate(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    try {
      // Get form parameters
      String name = request.getParameter("name");
      String description = request.getParameter("description");
      String statusParam = request.getParameter("status");
      boolean status = "true".equals(statusParam) || "on".equals(statusParam);

      // Validate required fields
      if (name == null || name.trim().isEmpty()) {
        request.setAttribute("error", "Category name is required");
        request.setAttribute("action", "create");
        request.setAttribute("category", new Category());
        request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
        return;
      }

      // Check for duplicate name
      if (categoryService.isCategoryNameExists(name, null)) {
        request.setAttribute("error", "Category name already exists");
        request.setAttribute("action", "create");
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setStatus(status);
        request.setAttribute("category", category);
        request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
        return;
      }

      // Handle image upload
      String imagePath = handleImageUpload(request);

      // Create category
      Category category = new Category(name.trim(), description != null ? description.trim() : "");
      category.setImage(imagePath);
      category.setStatus(status);

      boolean success = categoryService.createCategory(category);

      if (success) {
        request.getSession().setAttribute("success", "Category created successfully!");
        response.sendRedirect(request.getContextPath() + "/categories");
      } else {
        request.setAttribute("error", "Failed to create category");
        request.setAttribute("action", "create");
        request.setAttribute("category", category);
        request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
      }

    } catch (Exception e) {
      e.printStackTrace();
      request.setAttribute("error", "Error creating category: " + e.getMessage());
      request.setAttribute("action", "create");
      request.setAttribute("category", new Category());
      request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
    }
  }

  /**
   * Handle update category
   */
  private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    try {
      String id = request.getParameter("id");
      if (id == null || id.isEmpty()) {
        response.sendRedirect(request.getContextPath() + "/categories");
        return;
      }

      // Get existing category
      Category existingCategory = categoryService.getCategoryById(id);
      if (existingCategory == null) {
        request.setAttribute("error", "Category not found");
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
        return;
      }

      // Get form parameters
      String name = request.getParameter("name");
      String description = request.getParameter("description");
      String statusParam = request.getParameter("status");
      boolean status = "true".equals(statusParam) || "on".equals(statusParam);

      // Validate required fields
      if (name == null || name.trim().isEmpty()) {
        request.setAttribute("error", "Category name is required");
        request.setAttribute("action", "update");
        request.setAttribute("category", existingCategory);
        request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
        return;
      }

      // Check for duplicate name (excluding current category)
      if (categoryService.isCategoryNameExists(name, id)) {
        request.setAttribute("error", "Category name already exists");
        request.setAttribute("action", "update");
        existingCategory.setName(name);
        existingCategory.setDescription(description);
        existingCategory.setStatus(status);
        request.setAttribute("category", existingCategory);
        request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
        return;
      }

      // Handle image upload
      String imagePath = handleImageUpload(request);

      // Update category
      existingCategory.setName(name.trim());
      existingCategory.setDescription(description != null ? description.trim() : "");
      existingCategory.setStatus(status);

      // Only update image if a new one was uploaded
      if (imagePath != null && !imagePath.isEmpty()) {
        existingCategory.setImage(imagePath);
      }

      boolean success = categoryService.updateCategory(existingCategory);

      if (success) {
        request.getSession().setAttribute("success", "Category updated successfully!");
        response.sendRedirect(request.getContextPath() + "/categories");
      } else {
        request.setAttribute("error", "Failed to update category");
        request.setAttribute("action", "update");
        request.setAttribute("category", existingCategory);
        request.getRequestDispatcher("/WEB-INF/views/category-form.jsp").forward(request, response);
      }

    } catch (Exception e) {
      e.printStackTrace();
      request.setAttribute("error", "Error updating category: " + e.getMessage());
      response.sendRedirect(request.getContextPath() + "/categories");
    }
  }

  /**
   * Handle delete category
   */
  private void handleDelete(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String id = request.getParameter("id");
    if (id == null || id.isEmpty()) {
      response.sendRedirect(request.getContextPath() + "/categories");
      return;
    }

    boolean success = categoryService.deleteCategory(id);

    if (success) {
      request.getSession().setAttribute("success", "Category deleted successfully!");
    } else {
      request.getSession().setAttribute("error", "Failed to delete category");
    }

    response.sendRedirect(request.getContextPath() + "/categories");
  }

  /**
   * Handle toggle category status
   */
  private void handleToggleStatus(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String id = request.getParameter("id");
    if (id == null || id.isEmpty()) {
      response.sendRedirect(request.getContextPath() + "/categories");
      return;
    }

    boolean success = categoryService.toggleCategoryStatus(id);

    if (success) {
      request.getSession().setAttribute("success", "Category status updated successfully!");
    } else {
      request.getSession().setAttribute("error", "Failed to update category status");
    }

    response.sendRedirect(request.getContextPath() + "/categories");
  }

  /**
   * Handle search categories
   */
  private void handleSearch(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    String keyword = request.getParameter("keyword");
    List<Category> categories;

    if (keyword != null && !keyword.trim().isEmpty()) {
      categories = categoryService.searchCategories(keyword.trim());
      request.setAttribute("keyword", keyword.trim());
    } else {
      categories = categoryService.getAllCategories();
    }

    request.setAttribute("categories", categories);
    request.setAttribute("totalCount", categories.size());
    request.getRequestDispatcher("/WEB-INF/views/category-list.jsp").forward(request, response);
  }

  /**
   * Handle image upload
   */
  private String handleImageUpload(HttpServletRequest request) throws ServletException, IOException {
    Part filePart = request.getPart("image");

    if (filePart == null || filePart.getSize() == 0) {
      return null;
    }

    String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();

    // Validate file extension
    if (!isValidImageFile(fileName)) {
      throw new ServletException("Invalid file type. Only JPG, JPEG, PNG, and GIF files are allowed.");
    }

    // Generate unique filename
    String fileExtension = fileName.substring(fileName.lastIndexOf("."));
    String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

    // Create upload directory if it doesn't exist
    String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
    File uploadDir = new File(uploadPath);
    if (!uploadDir.exists()) {
      uploadDir.mkdirs();
    }

    // Save the file
    String filePath = uploadPath + File.separator + uniqueFileName;
    filePart.write(filePath);

    return uniqueFileName;
  }

  /**
   * Validate image file extension
   */
  private boolean isValidImageFile(String fileName) {
    if (fileName == null || fileName.isEmpty()) {
      return false;
    }

    String lowerCaseFileName = fileName.toLowerCase();
    for (String extension : ALLOWED_EXTENSIONS) {
      if (lowerCaseFileName.endsWith(extension)) {
        return true;
      }
    }
    return false;
  }
}