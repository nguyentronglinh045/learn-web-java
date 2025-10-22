package com.example.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * AuthorizationFilter kiểm tra quyền truy cập dựa trên role của user
 * User (role=1): chỉ truy cập được /welcome
 * Admin (role=2): truy cập được tất cả URL được bảo vệ
 */
@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Không cần khởi tạo gì đặc biệt
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        // Các URL public không cần kiểm tra
        if (isPublicUrl(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Kiểm tra session và role
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            // Không có session, redirect đến login
            httpResponse.sendRedirect(contextPath + "/login");
            return;
        }

        Integer userRole = (Integer) session.getAttribute("userRole");
        if (userRole == null) {
            // Không có role trong session, redirect đến login
            httpResponse.sendRedirect(contextPath + "/login");
            return;
        }

        // Kiểm tra quyền truy cập
        if (!hasAccess(userRole, path)) {
            // Không có quyền, redirect đến access denied
            httpResponse.sendRedirect(contextPath + "/access-denied");
            return;
        }

        // Có quyền, tiếp tục xử lý request
        chain.doFilter(request, response);
    }

    /**
     * Kiểm tra URL có phải public không
     */
    private boolean isPublicUrl(String path) {
        // URL public
        return path.equals("/") ||
               path.startsWith("/login") ||
               path.startsWith("/register") ||
               path.startsWith("/logout") ||
               path.startsWith("/css/") ||
               path.startsWith("/js/") ||
               path.startsWith("/images/") ||
               path.startsWith("/index") ||
               path.equals("/welcome.jsp") ||
               path.equals("/login.jsp") ||
               path.equals("/register.jsp");
    }

    /**
     * Kiểm tra user có quyền truy cập URL không
     */
    private boolean hasAccess(Integer userRole, String path) {
        // Admin (role=2) có quyền truy cập tất cả
        if (userRole == 2) {
            return true;
        }

        // User (role=1) chỉ truy cập được /welcome
        if (userRole == 1) {
            return path.startsWith("/welcome");
        }

        // Role khác không có quyền
        return false;
    }

    @Override
    public void destroy() {
        // Cleanup nếu cần
    }
}