<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <meta charset="UTF-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <title>${action == 'create' ? 'Add New Category' : 'Edit Category'}</title>
      <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
      <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
      <link href="${pageContext.request.contextPath}/css/category.css" rel="stylesheet">
    </head>

    <body>
      <div class="container-fluid">
        <div class="row">
          <!-- Header -->
          <div class="col-12">
            <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
              <div class="container">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/">
                  <i class="fas fa-tags"></i> Category Management
                </a>
                <div class="navbar-nav ms-auto">
                  <a class="nav-link" href="${pageContext.request.contextPath}/categories">
                    <i class="fas fa-arrow-left"></i> Back to List
                  </a>
                </div>
              </div>
            </nav>
          </div>
        </div>

        <div class="container mt-4">
          <!-- Error Messages -->
          <c:if test="${error != null}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
              <i class="fas fa-exclamation-circle"></i> ${error}
              <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
          </c:if>

          <!-- Page Header -->
          <div class="row mb-4">
            <div class="col-12">
              <h2>
                <i class="fas fa-${action == 'create' ? 'plus' : 'edit'}"></i>
                ${action == 'create' ? 'Add New Category' : 'Edit Category'}
              </h2>
              <p class="text-muted">
                ${action == 'create' ? 'Create a new category with image upload' : 'Update category information'}
              </p>
            </div>
          </div>

          <!-- Category Form -->
          <div class="row justify-content-center">
            <div class="col-lg-8">
              <div class="card">
                <div class="card-header">
                  <h5 class="card-title mb-0">Category Information</h5>
                </div>
                <div class="card-body">
                  <form action="${pageContext.request.contextPath}/categories/${action}" method="post"
                    enctype="multipart/form-data" id="categoryForm">

                    <!-- Hidden ID field for edit -->
                    <c:if test="${action == 'update'}">
                      <input type="hidden" name="id" value="${category.id}">
                    </c:if>

                    <!-- Category Name -->
                    <div class="mb-3">
                      <label for="name" class="form-label">
                        Category Name <span class="text-danger">*</span>
                      </label>
                      <input type="text" class="form-control" id="name" name="name" value="${category.name}" required
                        maxlength="100" placeholder="Enter category name">
                      <div class="form-text">Maximum 100 characters</div>
                    </div>

                    <!-- Description -->
                    <div class="mb-3">
                      <label for="description" class="form-label">Description</label>
                      <textarea class="form-control" id="description" name="description" rows="4" maxlength="500"
                        placeholder="Enter category description">${category.description}</textarea>
                      <div class="form-text">Maximum 500 characters</div>
                    </div>

                    <!-- Image Upload -->
                    <div class="mb-3">
                      <label for="image" class="form-label">Category Image</label>

                      <!-- Current Image Display -->
                      <c:if test="${action == 'update' && category.image != null && !category.image.isEmpty()}">
                        <div class="current-image mb-3">
                          <label class="form-label text-muted">Current Image:</label>
                          <div class="current-image-container">
                            <img src="${pageContext.request.contextPath}/uploads/${category.image}"
                              alt="${category.name}" class="img-thumbnail current-image-preview">
                          </div>
                        </div>
                      </c:if>

                      <!-- File Input -->
                      <input type="file" class="form-control" id="image" name="image" accept="image/*"
                        onchange="previewImage(this)">
                      <div class="form-text">
                        Supported formats: JPG, JPEG, PNG, GIF. Maximum size: 5MB.
                        <c:if test="${action == 'update'}">
                          Leave empty to keep current image.
                        </c:if>
                      </div>

                      <!-- Image Preview -->
                      <div id="imagePreview" class="image-preview mt-3" style="display: none;">
                        <label class="form-label text-muted">Preview:</label>
                        <div class="preview-container">
                          <img id="preview" src="" alt="Preview" class="img-thumbnail image-preview-img">
                          <button type="button" class="btn btn-sm btn-outline-danger remove-preview"
                            onclick="removeImagePreview()">
                            <i class="fas fa-times"></i>
                          </button>
                        </div>
                      </div>
                    </div>

                    <!-- Status -->
                    <div class="mb-4">
                      <div class="form-check form-switch">
                        <input class="form-check-input" type="checkbox" id="status" name="status" value="true"
                          ${category.status ? 'checked' : '' }>
                        <label class="form-check-label" for="status">
                          Active Status
                        </label>
                      </div>
                      <div class="form-text">Inactive categories will not be displayed to users</div>
                    </div>

                    <!-- Form Actions -->
                    <div class="d-flex justify-content-between">
                      <a href="${pageContext.request.contextPath}/categories" class="btn btn-secondary">
                        <i class="fas fa-times"></i> Cancel
                      </a>
                      <button type="submit" class="btn btn-primary">
                        <i class="fas fa-save"></i>
                        ${action == 'create' ? 'Create Category' : 'Update Category'}
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Scripts -->
      <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
      <script src="${pageContext.request.contextPath}/js/category-form.js"></script>

      <script>
        // Image preview functionality
        function previewImage(input) {
          if (input.files && input.files[0]) {
            const reader = new FileReader();

            reader.onload = function (e) {
              document.getElementById('preview').src = e.target.result;
              document.getElementById('imagePreview').style.display = 'block';
            };

            reader.readAsDataURL(input.files[0]);
          }
        }

        function removeImagePreview() {
          document.getElementById('image').value = '';
          document.getElementById('imagePreview').style.display = 'none';
          document.getElementById('preview').src = '';
        }

        // Form validation
        document.getElementById('categoryForm').addEventListener('submit', function (e) {
          const name = document.getElementById('name').value.trim();

          if (name === '') {
            e.preventDefault();
            alert('Category name is required.');
            document.getElementById('name').focus();
            return false;
          }

          if (name.length > 100) {
            e.preventDefault();
            alert('Category name must not exceed 100 characters.');
            document.getElementById('name').focus();
            return false;
          }

          const description = document.getElementById('description').value;
          if (description.length > 500) {
            e.preventDefault();
            alert('Description must not exceed 500 characters.');
            document.getElementById('description').focus();
            return false;
          }

          // Validate image file if selected
          const imageInput = document.getElementById('image');
          if (imageInput.files.length > 0) {
            const file = imageInput.files[0];
            const maxSize = 5 * 1024 * 1024; // 5MB

            if (file.size > maxSize) {
              e.preventDefault();
              alert('Image file size must not exceed 5MB.');
              return false;
            }

            const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif'];
            if (!allowedTypes.includes(file.type)) {
              e.preventDefault();
              alert('Only JPG, JPEG, PNG, and GIF files are allowed.');
              return false;
            }
          }
        });
      </script>
    </body>

    </html>