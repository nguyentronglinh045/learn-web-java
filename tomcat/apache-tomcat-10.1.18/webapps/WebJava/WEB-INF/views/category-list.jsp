<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
      <!DOCTYPE html>
      <html lang="en">

      <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Category Management</title>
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
                </div>
              </nav>
            </div>
          </div>

          <div class="container mt-4">
            <!-- Success/Error Messages -->
            <c:if test="${sessionScope.success != null}">
              <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="fas fa-check-circle"></i> ${sessionScope.success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
              </div>
              <c:remove var="success" scope="session" />
            </c:if>

            <c:if test="${sessionScope.error != null}">
              <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="fas fa-exclamation-circle"></i> ${sessionScope.error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
              </div>
              <c:remove var="error" scope="session" />
            </c:if>

            <!-- Page Header -->
            <div class="row mb-4">
              <div class="col-md-6">
                <h2><i class="fas fa-list"></i> Categories</h2>
                <p class="text-muted">Manage your categories and upload images</p>
              </div>
              <div class="col-md-6 text-end">
                <a href="${pageContext.request.contextPath}/categories/new" class="btn btn-primary">
                  <i class="fas fa-plus"></i> Add New Category
                </a>
              </div>
            </div>

            <!-- Search and Filter -->
            <div class="row mb-3">
              <div class="col-md-6">
                <form action="${pageContext.request.contextPath}/categories/search" method="get" class="d-flex">
                  <input type="text" class="form-control me-2" name="keyword" placeholder="Search categories..."
                    value="${keyword}">
                  <button type="submit" class="btn btn-outline-secondary">
                    <i class="fas fa-search"></i>
                  </button>
                  <c:if test="${keyword != null}">
                    <a href="${pageContext.request.contextPath}/categories" class="btn btn-outline-danger ms-2">
                      <i class="fas fa-times"></i>
                    </a>
                  </c:if>
                </form>
              </div>
              <div class="col-md-6 text-end">
                <span class="text-muted">
                  Total: <strong>${totalCount}</strong> categories
                </span>
              </div>
            </div>

            <!-- Categories Table -->
            <div class="card">
              <div class="card-body">
                <c:choose>
                  <c:when test="${empty categories}">
                    <div class="text-center py-5">
                      <i class="fas fa-folder-open fa-3x text-muted mb-3"></i>
                      <h5 class="text-muted">No categories found</h5>
                      <p class="text-muted">
                        <c:choose>
                          <c:when test="${keyword != null}">
                            No categories match your search criteria.
                          </c:when>
                          <c:otherwise>
                            Start by creating your first category.
                          </c:otherwise>
                        </c:choose>
                      </p>
                      <a href="${pageContext.request.contextPath}/categories/new" class="btn btn-primary">
                        <i class="fas fa-plus"></i> Create First Category
                      </a>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <div class="table-responsive">
                      <table class="table table-hover">
                        <thead class="table-dark">
                          <tr>
                            <th>Image</th>
                            <th>Name</th>
                            <th>Description</th>
                            <th>Status</th>
                            <th>Created Date</th>
                            <th>Actions</th>
                          </tr>
                        </thead>
                        <tbody>
                          <c:forEach var="category" items="${categories}">
                            <tr>
                              <td>
                                <div class="category-image">
                                  <c:choose>
                                    <c:when test="${category.image != null && !category.image.isEmpty()}">
                                      <img src="${pageContext.request.contextPath}/uploads/${category.image}"
                                        alt="${category.name}" class="img-thumbnail category-thumb">
                                    </c:when>
                                    <c:otherwise>
                                      <div class="no-image-placeholder">
                                        <i class="fas fa-image"></i>
                                      </div>
                                    </c:otherwise>
                                  </c:choose>
                                </div>
                              </td>
                              <td>
                                <strong>${category.name}</strong>
                              </td>
                              <td>
                                <c:choose>
                                  <c:when test="${category.description.length() > 50}">
                                    ${category.description.substring(0, 50)}...
                                  </c:when>
                                  <c:otherwise>
                                    ${category.description}
                                  </c:otherwise>
                                </c:choose>
                              </td>
                              <td>
                                <c:choose>
                                  <c:when test="${category.status}">
                                    <span class="badge bg-success">Active</span>
                                  </c:when>
                                  <c:otherwise>
                                    <span class="badge bg-secondary">Inactive</span>
                                  </c:otherwise>
                                </c:choose>
                              </td>
                              <td>
                                <fmt:formatDate value="${category.createdDate}" pattern="dd/MM/yyyy HH:mm" />
                              </td>
                              <td>
                                <div class="btn-group" role="group">
                                  <a href="${pageContext.request.contextPath}/categories/edit?id=${category.id}"
                                    class="btn btn-sm btn-outline-primary" title="Edit">
                                    <i class="fas fa-edit"></i>
                                  </a>
                                  <a href="${pageContext.request.contextPath}/categories/toggle?id=${category.id}"
                                    class="btn btn-sm btn-outline-warning" title="Toggle Status">
                                    <i class="fas fa-power-off"></i>
                                  </a>
                                  <a href="${pageContext.request.contextPath}/categories/delete?id=${category.id}"
                                    class="btn btn-sm btn-outline-danger" title="Delete">
                                    <i class="fas fa-trash"></i>
                                  </a>
                                </div>
                              </td>
                            </tr>
                          </c:forEach>
                        </tbody>
                      </table>
                    </div>

                    <!-- Pagination -->
                    <c:if test="${totalPages > 1}">
                      <nav aria-label="Page navigation">
                        <ul class="pagination justify-content-center">
                          <c:if test="${currentPage > 1}">
                            <li class="page-item">
                              <a class="page-link" href="?page=${currentPage - 1}&size=${pageSize}">Previous</a>
                            </li>
                          </c:if>

                          <c:forEach begin="1" end="${totalPages}" var="i">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                              <a class="page-link" href="?page=${i}&size=${pageSize}">${i}</a>
                            </li>
                          </c:forEach>

                          <c:if test="${currentPage < totalPages}">
                            <li class="page-item">
                              <a class="page-link" href="?page=${currentPage + 1}&size=${pageSize}">Next</a>
                            </li>
                          </c:if>
                        </ul>
                      </nav>
                    </c:if>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>
          </div>
        </div>

        <!-- Scripts -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="${pageContext.request.contextPath}/js/category.js"></script>
      </body>

      </html>