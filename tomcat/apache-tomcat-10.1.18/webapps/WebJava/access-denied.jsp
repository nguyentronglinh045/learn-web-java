<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Truy cập bị từ chối</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="error-container">
            <h1>403 - Truy cập bị từ chối</h1>
            <p>Bạn không có quyền truy cập vào trang này.</p>
            <div class="error-actions">
                <a href="${pageContext.request.contextPath}/welcome" class="btn btn-primary">Về trang chủ</a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary">Đăng xuất</a>
            </div>
        </div>
    </div>
</body>
</html>