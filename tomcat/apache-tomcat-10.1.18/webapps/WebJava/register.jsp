<%@ page contentType="text/html; charset=UTF-8" %>
  <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <!DOCTYPE html>
    <html>

    <head>
      <meta charset="UTF-8">
      <title>Register - WebJava</title>
      <style>
        body {
          font-family: Arial, sans-serif;
          margin: 0;
          padding: 20px;
          display: flex;
          justify-content: center;
          align-items: center;
          min-height: 100vh;
          background-color: #f5f5f5;
          transition: opacity 0.2s ease-in-out;
        }

        .register-container {
          background-color: white;
          padding: 30px;
          border-radius: 8px;
          box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
          width: 400px;
          max-width: 90%;
        }

        h2 {
          text-align: center;
          color: #333;
          margin-bottom: 25px;
        }

        .form-group {
          margin-bottom: 20px;
        }

        label {
          display: block;
          margin-bottom: 5px;
          font-weight: bold;
          color: #555;
        }

        input[type="text"],
        input[type="email"],
        input[type="password"] {
          width: 100%;
          padding: 12px;
          border: 2px solid #ddd;
          border-radius: 6px;
          box-sizing: border-box;
          font-size: 14px;
          transition: border-color 0.3s;
        }

        input[type="text"]:focus,
        input[type="email"]:focus,
        input[type="password"]:focus {
          outline: none;
          border-color: #4CAF50;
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
          padding: 12px 20px;
          border: none;
          border-radius: 6px;
          cursor: pointer;
          width: 100%;
          font-size: 16px;
          font-weight: bold;
          transition: background-color 0.3s;
        }

        button:hover {
          background-color: #45a049;
        }

        .login-link {
          text-align: center;
          margin-top: 20px;
        }

        .login-link a {
          color: #4CAF50;
          text-decoration: none;
        }

        .login-link a:hover {
          text-decoration: underline;
        }

        a {
          transition: color 0.2s ease-in-out;
        }

        a:hover {
          text-decoration: underline !important;
        }

        /* Special styling for login button */
        a[href="login"]:hover {
          background-color: #45a049 !important;
          text-decoration: none !important;
        }

        .required {
          color: #f44336;
        }

        .field-error {
          border-color: #f44336 !important;
        }
      </style>
    </head>

    <body>
      <div class="register-container">
        <h2>🔥 Create Account</h2>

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
              <c:when test="${param.error eq 'password_mismatch'}">Passwords do not match</c:when>
              <c:when test="${param.error eq 'username_exists'}">Username already exists. Please choose another username
              </c:when>
              <c:when test="${param.error eq 'email_exists'}">Email address already exists. Please use another email
              </c:when>
              <c:when test="${param.error eq 'registration_failed'}">Registration failed. Please try again</c:when>
              <c:otherwise>An error occurred during registration</c:otherwise>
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
              <c:otherwise>Operation completed successfully</c:otherwise>
            </c:choose>
          </div>
        </c:if>

        <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post">
          <div class="form-group">
            <label for="username">Username <span class="required">*</span></label>
            <input type="text" id="username" name="username" value="${param.username}" required>
          </div>

          <div class="form-group">
            <label for="email">Email Address <span class="required">*</span></label>
            <input type="email" id="email" name="email" value="${param.email}" required>
          </div>

          <div class="form-group">
            <label for="fullname">Full Name <span class="required">*</span></label>
            <input type="text" id="fullname" name="fullname" value="${param.fullname}" required>
          </div>

          <div class="form-group">
            <label for="password">Password <span class="required">*</span></label>
            <input type="password" id="password" name="password" required>
            <small style="color: #666;">Minimum 6 characters</small>
          </div>

          <div class="form-group">
            <label for="confirmPassword">Confirm Password <span class="required">*</span></label>
            <input type="password" id="confirmPassword" name="confirmPassword" required>
          </div>

          <div class="form-group">
            <label for="phone">Phone Number</label>
            <input type="text" id="phone" name="phone" value="${param.phone}">
          </div>

          <button type="submit">📝 Register</button>
        </form>

        <!-- Login link section -->
        <div
          style="text-align: center; margin-top: 25px; padding: 15px; background-color: #f8f9fa; border-radius: 5px; border: 1px solid #e9ecef;">
          <p style="margin: 0; color: #666; font-size: 14px;">Already have an account?</p>
          <a href="${pageContext.request.contextPath}/login"
            style="color: #4CAF50; text-decoration: none; font-weight: bold; font-size: 16px; display: inline-block; margin-top: 5px; padding: 8px 16px; background-color: #4CAF50; color: white; border-radius: 4px; transition: background-color 0.2s;">🔑
            Sign In</a>
        </div>

        <!-- Additional navigation options -->
        <div style="text-align: center; margin-top: 15px;">
          <a href="${pageContext.request.contextPath}/" style="color: #666; text-decoration: none; font-size: 14px;">←
            Back to Home</a>
        </div>
      </div>

      <script>
        // Client-side password confirmation validation
        document.getElementById('confirmPassword').addEventListener('input', function () {
          const password = document.getElementById('password').value;
          const confirmPassword = this.value;

          if (password !== confirmPassword) {
            this.setCustomValidity('Passwords do not match');
            this.classList.add('field-error');
          } else {
            this.setCustomValidity('');
            this.classList.remove('field-error');
          }
        });

        // Form validation
        document.getElementById('registerForm').addEventListener('submit', function (e) {
          const password = document.getElementById('password').value;
          const confirmPassword = document.getElementById('confirmPassword').value;

          if (password !== confirmPassword) {
            e.preventDefault();
            alert('❌ Passwords do not match');
            return false;
          }

          if (password.length < 6) {
            e.preventDefault();
            alert('❌ Password must be at least 6 characters long');
            return false;
          }

          // Add loading state
          const submitButton = this.querySelector('button[type="submit"]');
          submitButton.innerHTML = '⏳ Registering...';
          submitButton.disabled = true;
        });

        // Add smooth transition effect for links
        document.addEventListener('DOMContentLoaded', function () {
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
        });
      </script>
    </body>

    </html>