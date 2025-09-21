package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    // Hủy session
    HttpSession session = request.getSession(false);
    if (session != null) {
      session.invalidate(); // Hủy toàn bộ session
    }

    // Xóa cookie nếu tồn tại
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
      for (Cookie cookie : cookies) {
        if ("username".equals(cookie.getName())) {
          // Xóa cookie bằng cách đặt thời gian tồn tại = 0
          cookie.setMaxAge(0);
          cookie.setPath("/");
          response.addCookie(cookie);
          break;
        }
      }
    }

    // Chuyển hướng về trang đăng nhập
    response.sendRedirect(request.getContextPath() + "/login");
  }
}
