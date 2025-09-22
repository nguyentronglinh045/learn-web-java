<%@ page contentType="text/html;charset=UTF-8" language="java" %>
  <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <meta charset="UTF-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <title>Error - Category Management</title>
      <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
      <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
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

        <div class="container mt-5">
          <div class="row justify-content-center">
            <div class="col-md-6 text-center">
              <div class="error-container">
                <i class="fas fa-exclamation-triangle fa-5x text-danger mb-4"></i>
                <h1 class="display-4 text-danger">Oops!</h1>
                <h4 class="mb-4">Something went wrong</h4>

                <c:choose>
                  <c:when test="${error != null}">
                    <div class="alert alert-danger" role="alert">
                      <i class="fas fa-info-circle"></i> ${error}
                    </div>
                  </c:when>
                  <c:otherwise>
                    <p class="text-muted mb-4">
                      An unexpected error occurred while processing your request.
                    </p>
                  </c:otherwise>
                </c:choose>

                <div class="mt-4">
                  <a href="${pageContext.request.contextPath}/categories" class="btn btn-primary me-2">
                    <i class="fas fa-arrow-left"></i> Back to Categories
                  </a>
                  <a href="${pageContext.request.contextPath}/" class="btn btn-secondary">
                    <i class="fas fa-home"></i> Home
                  </a>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>

    </html>