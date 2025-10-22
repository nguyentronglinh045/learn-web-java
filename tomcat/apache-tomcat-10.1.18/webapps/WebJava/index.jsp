<%@ page contentType="text/html; charset=UTF-8" %>
  <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <!DOCTYPE html>
    <html>

    <head>
      <meta charset="UTF-8">
      <meta http-equiv="refresh" content="0;url=${pageContext.request.contextPath}/index">
      <title>WebJava - Redirecting...</title>
      <style>
        body {
          font-family: Arial, sans-serif;
          display: flex;
          justify-content: center;
          align-items: center;
          height: 100vh;
          margin: 0;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
          text-align: center;
        }

        .loading-container {
          background: rgba(255, 255, 255, 0.1);
          backdrop-filter: blur(10px);
          padding: 40px;
          border-radius: 15px;
          border: 1px solid rgba(255, 255, 255, 0.2);
          box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
        }

        .spinner {
          border: 4px solid rgba(255, 255, 255, 0.3);
          border-radius: 50%;
          border-top: 4px solid white;
          width: 40px;
          height: 40px;
          animation: spin 1s linear infinite;
          margin: 0 auto 20px;
        }

        @keyframes spin {
          0% {
            transform: rotate(0deg);
          }

          100% {
            transform: rotate(360deg);
          }
        }

        h2 {
          margin: 0 0 10px 0;
          font-size: 24px;
        }

        p {
          margin: 0;
          opacity: 0.8;
          font-size: 14px;
        }

        .manual-link {
          margin-top: 20px;
          padding: 10px 20px;
          background: rgba(255, 255, 255, 0.2);
          border: 1px solid rgba(255, 255, 255, 0.3);
          border-radius: 25px;
          color: white;
          text-decoration: none;
          display: inline-block;
          transition: all 0.3s ease;
          font-size: 14px;
        }

        .manual-link:hover {
          background: rgba(255, 255, 255, 0.3);
          transform: translateY(-2px);
        }
      </style>
    </head>

    <body>
      <div class="loading-container">
        <div class="spinner"></div>
        <h2>🚀 WebJava</h2>
        <p>Redirecting to authentication check...</p>
        <p style="margin-top: 10px; font-size: 12px; opacity: 0.6;">
          If not redirected automatically,
          <a href="${pageContext.request.contextPath}/index" class="manual-link">click here</a>
        </p>
      </div>

      <script>
        // Fallback redirect if meta refresh doesn't work
        setTimeout(function () {
          window.location.href = '${pageContext.request.contextPath}/index';
        }, 2000);
      </script>
    </body>

    </html>