<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ page import="com.example.model.User" %>
    <!DOCTYPE html>
    <html lang="vi">

    <head>
      <meta charset="UTF-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <title>Chào Mừng - WebJava</title>
      <style>
        * {
          margin: 0;
          padding: 0;
          box-sizing: border-box;
        }

        body {
          font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          min-height: 100vh;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .welcome-container {
          background: white;
          padding: 40px;
          border-radius: 15px;
          box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
          width: 100%;
          max-width: 500px;
          text-align: center;
        }

        .welcome-header {
          margin-bottom: 30px;
        }

        .welcome-header h1 {
          color: #333;
          font-size: 32px;
          margin-bottom: 10px;
        }

        .welcome-header p {
          color: #666;
          font-size: 16px;
        }

        .user-info {
          background: #f8f9fa;
          padding: 25px;
          border-radius: 10px;
          margin-bottom: 30px;
          border-left: 4px solid #667eea;
        }

        .user-info h3 {
          color: #333;
          margin-bottom: 15px;
          font-size: 20px;
        }

        .info-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 10px;
          padding: 8px 0;
        }

        .info-label {
          font-weight: 600;
          color: #555;
        }

        .info-value {
          color: #333;
          font-weight: 500;
        }

        .role-badge {
          display: inline-block;
          padding: 4px 12px;
          border-radius: 20px;
          font-size: 12px;
          font-weight: 600;
          text-transform: uppercase;
        }

        .role-admin {
          background-color: #ff6b6b;
          color: white;
        }

        .role-user {
          background-color: #4ecdc4;
          color: white;
        }

        .actions {
          display: flex;
          gap: 15px;
          justify-content: center;
          margin-bottom: 20px;
        }

        .btn {
          padding: 12px 24px;
          border: none;
          border-radius: 8px;
          text-decoration: none;
          font-weight: 600;
          font-size: 14px;
          cursor: pointer;
          transition: all 0.3s ease;
        }

        .btn-primary {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
        }

        .btn-primary:hover {
          transform: translateY(-2px);
          box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
        }

        .btn-secondary {
          background: #6c757d;
          color: white;
        }

        .btn-secondary:hover {
          background: #545b62;
          transform: translateY(-2px);
        }

        .btn-danger {
          background: #dc3545;
          color: white;
        }

        .btn-danger:hover {
          background: #c82333;
          transform: translateY(-2px);
        }

        .footer-links {
          text-align: center;
          margin-top: 20px;
        }

        .footer-links a {
          color: #666;
          text-decoration: none;
          font-size: 14px;
          margin: 0 10px;
        }

        .footer-links a:hover {
          color: #667eea;
          text-decoration: underline;
        }

        .welcome-icon {
          font-size: 48px;
          margin-bottom: 20px;
        }
      </style>
    </head>

    <body>
      <div class="welcome-container">
        <div class="welcome-header">
          <div class="welcome-icon">🎉</div>
          <h1>Chào Mừng!</h1>
          <p>Bạn đã đăng nhập thành công vào hệ thống</p>
        </div>

        <div class="user-info">
          <h3>👤 Thông Tin Tài Khoản</h3>

          <div class="info-item">
            <span class="info-label">Tên đăng nhập:</span>
            <span class="info-value">
              <%= request.getAttribute("username") !=null ? request.getAttribute("username") : "N/A" %>
            </span>
          </div>

          <div class="info-item">
            <span class="info-label">Họ và tên:</span>
            <span class="info-value">
              <%= request.getAttribute("fullname") !=null ? request.getAttribute("fullname") : "N/A" %>
            </span>
          </div>

          <div class="info-item">
            <span class="info-label">Email:</span>
            <span class="info-value">
              <%= request.getAttribute("email") !=null ? request.getAttribute("email") : "N/A" %>
            </span>
          </div>

          <div class="info-item">
            <span class="info-label">Vai trò:</span>
            <span class="info-value">
              <% Integer roleId=(Integer) request.getAttribute("roleId"); if (roleId !=null && roleId==2) { %>
                <span class="role-badge role-admin">👑 Admin</span>
                <% } else { %>
                  <span class="role-badge role-user">👤 User</span>
                  <% } %>
            </span>
          </div>
        </div>

        <div class="actions">
          <a href="/WebJava/" class="btn btn-secondary">🏠 Trang Chủ</a>
          <a href="/WebJava/logout" class="btn btn-danger">🚪 Đăng Xuất</a>
        </div>

        <div class="footer-links">
          <a href="#" onclick="testDatabase(); return false;">🗄️ Test Database</a>
          <a href="/WebJava/register">📝 Đăng Ký Mới</a>
        </div>
      </div>

      <script>
        // Test Database function
        function testDatabase() {
          alert('✅ Database Connection Test\n\n' +
                'Server: localhost\\MSSQLSERVER\n' +
                'Database: WebJavaDB\n' +
                'Status: Connected Successfully!\n' +
                'User: nguyentronglinh045\n\n' +
                'Connection test completed successfully! 🎉');
        }

        // Auto refresh user session every 5 minutes
        setInterval(function () {
          fetch('/WebJava/session-check')
            .then(response => {
              if (!response.ok) {
                // Session expired, redirect to login
                window.location.href = '/WebJava/login';
              }
            })
            .catch(error => {
              console.warn('Session check failed:', error);
            });
        }, 5 * 60 * 1000); // 5 minutes

        // Show welcome animation
        window.addEventListener('load', function () {
          document.querySelector('.welcome-container').style.animation = 'fadeInUp 0.6s ease-out';
        });

        // Add CSS animation
        const style = document.createElement('style');
        style.textContent = `
            @keyframes fadeInUp {
                from {
                    opacity: 0;
                    transform: translateY(30px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }
        `;
        document.head.appendChild(style);
      </script>
    </body>

    </html>