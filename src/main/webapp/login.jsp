<%@ page contentType="text/html; charset=UTF-8" %>
  <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <!DOCTYPE html>
    <html>

    <head>
      <meta charset="UTF-8">
      <title>Login - WebJava</title>
      <style>
        body {
          font-family: Arial, sans-serif;
          margin: 0;
          padding: 20px;
          display: flex;
          justify-content: center;
          align-items: center;
          height: 100vh;
          background-color: #f5f5f5;
          transition: opacity 0.2s ease-in-out;
        }

        .login-container {
          background-color: white;
          padding: 20px;
          border-radius: 5px;
          box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
          width: 350px;
        }

        h2 {
          text-align: center;
          color: #333;
        }

        .form-group {
          margin-bottom: 15px;
        }

        label {
          display: block;
          margin-bottom: 5px;
          font-weight: bold;
        }

        input[type="text"],
        input[type="password"] {
          width: 100%;
          padding: 8px;
          border: 1px solid #ddd;
          border-radius: 4px;
          box-sizing: border-box;
        }

        .remember-me {
          display: flex;
          align-items: center;
          margin: 15px 0;
        }

        .remember-me input[type="checkbox"] {
          width: 16px;
          height: 16px;
          margin-right: 8px;
          cursor: pointer;
        }

        .remember-me label {
          cursor: pointer;
          font-size: 14px;
          color: #666;
          font-weight: normal;
          margin-bottom: 0;
          transition: all 0.3s ease;
        }

        .remember-me label:hover {
          color: #4CAF50;
        }

        .error-message {
          color: #f44336;
          margin-bottom: 15px;
          padding: 10px;
          background-color: #ffebee;
          border-radius: 4px;
          border-left: 4px solid #f44336;
        }

        .success-message {
          color: #4CAF50;
          margin-bottom: 15px;
          padding: 10px;
          background-color: #e8f5e8;
          border-radius: 4px;
          border-left: 4px solid #4CAF50;
        }

        button {
          background-color: #4CAF50;
          color: white;
          padding: 10px 15px;
          border: none;
          border-radius: 4px;
          cursor: pointer;
          width: 100%;
          font-size: 16px;
          transition: background-color 0.3s;
        }

        button:hover {
          background-color: #45a049;
        }

        a {
          transition: color 0.2s ease-in-out;
        }

        a:hover {
          text-decoration: underline !important;
        }

        /* Special styling for register button */
        a[href*="register"]:hover {
          background-color: #45a049 !important;
          text-decoration: none !important;
        }
      </style>
    </head>

    <body>
      <div class="login-container">
        <h2>🔑 Login</h2>

        <!-- Server-side Error Messages -->
        <c:if test="${not empty requestScope.error}">
          <div class="error-message">
            <strong>❌ Error:</strong> ${requestScope.error}
          </div>
        </c:if>

        <!-- Server-side Success Messages -->
        <c:if test="${not empty requestScope.success}">
          <div class="success-message">
            <strong>✅ Success:</strong> ${requestScope.success}
          </div>
        </c:if>

        <!-- URL Parameter Error Messages (for backward compatibility) -->
        <c:if test="${not empty param.error}">
          <div class="error-message">
            <strong>❌ Error:</strong>
            <c:choose>
              <c:when test="${param.error eq 'missing_fields'}">Please fill in all required fields</c:when>
              <c:when test="${param.error eq 'invalid_credentials'}">Invalid username or password</c:when>
              <c:when test="${param.error eq 'true'}">Invalid username or password</c:when>
              <c:otherwise>An error occurred during login</c:otherwise>
            </c:choose>
          </div>
        </c:if>

        <!-- URL Parameter Success Messages (for backward compatibility) -->
        <c:if test="${not empty param.success}">
          <div class="success-message">
            <strong>✅ Success:</strong>
            <c:choose>
              <c:when test="${param.success eq 'registered'}">Registration successful! You can now login with your
                credentials</c:when>
              <c:when test="${param.success eq 'logged_out'}">You have been logged out successfully</c:when>
              <c:otherwise>Operation completed successfully</c:otherwise>
            </c:choose>
          </div>
        </c:if>

        <form id="loginForm" action="${pageContext.request.contextPath}/login" method="post">
          <div class="form-group">
            <label for="username">Username:</label>
            <input type="text" id="username" name="username" value="${param.username}" required>
          </div>

          <div class="form-group">
            <label for="password">Password:</label>
            <input type="password" id="password" name="password" required>
          </div>

          <div class="form-group remember-me">
            <input type="checkbox" id="rememberMe" name="rememberMe" value="on">
            <label for="rememberMe">🍪 Remember me (Keep me logged in for 30 days)</label>
          </div>

          <button type="submit">🚀 Login</button>
        </form>

        <!-- Register link section -->
        <div
          style="text-align: center; margin-top: 25px; padding: 15px; background-color: #f8f9fa; border-radius: 5px; border: 1px solid #e9ecef;">
          <p style="margin: 0; color: #666; font-size: 14px;">Don't have an account?</p>
          <a href="${pageContext.request.contextPath}/register"
            style="color: #4CAF50; text-decoration: none; font-weight: bold; font-size: 16px; display: inline-block; margin-top: 5px; padding: 8px 16px; background-color: #4CAF50; color: white; border-radius: 4px; transition: background-color 0.2s;">📝
            Create Account</a>
        </div>

        <!-- Additional navigation options -->
        <div style="text-align: center; margin-top: 15px;">
          <a href="${pageContext.request.contextPath}/" style="color: #666; text-decoration: none; font-size: 14px;">←
            Back to Home</a>
        </div>
      </div>

      <script>
        // Add functionality for Remember Me checkbox
        document.addEventListener('DOMContentLoaded', function () {
          const rememberMeCheckbox = document.getElementById('rememberMe');
          if (rememberMeCheckbox) {
            rememberMeCheckbox.addEventListener('change', function () {
              const label = document.querySelector('label[for="rememberMe"]');
              if (this.checked) {
                label.style.color = '#4CAF50';
                label.style.fontWeight = 'bold';
              } else {
                label.style.color = '';
                label.style.fontWeight = '';
              }
            });
          }

          // Add smooth transition effect for links
          const links = document.querySelectorAll('a');
          links.forEach(link => {
            link.addEventListener('click', function (e) {
              // Add a subtle fade effect
              document.body.style.opacity = '0.8';
              setTimeout(() => {
                document.body.style.opacity = '1';
              }, 100);
            });
          });

          // Form submit loading state
          document.getElementById('loginForm').addEventListener('submit', function (e) {
            const submitButton = this.querySelector('button[type="submit"]');
            submitButton.innerHTML = '⏳ Logging in...';
            submitButton.disabled = true;
          });
        });
      </script>
    </body>

    </html>