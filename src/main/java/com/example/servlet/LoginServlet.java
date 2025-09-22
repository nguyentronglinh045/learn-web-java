package com.example.servlet;

import com.example.model.User;
import com.example.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet for handling user login
 * Handles both GET (display form) and POST (process login) requests
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
  private UserService userService;

  @Override
  public void init() throws ServletException {
    super.init();
    this.userService = new UserService();
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    // Check if user is already logged in (session or cookie)
    HttpSession session = request.getSession(false);
    if (session != null && session.getAttribute("username") != null) {
      // Check user role and redirect accordingly
      Integer userRole = (Integer) session.getAttribute("userRole");
      if (userRole != null && userRole == 1) {
        response.sendRedirect(request.getContextPath() + "/categories");
      } else {
        response.sendRedirect(request.getContextPath() + "/welcome");
      }
      return;
    }

    // Check cookie if no session
    Cookie[] cookies = request.getCookies();
    String username = null;
    if (cookies != null) {
      String userRoleStr = null;
      for (Cookie cookie : cookies) {
        if ("username".equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isEmpty()) {
          username = cookie.getValue();
        }
        if ("userRole".equals(cookie.getName())) {
          userRoleStr = cookie.getValue();
        }
      }

      // Check role and redirect accordingly
      if (username != null && userRoleStr != null) {
        try {
          int userRole = Integer.parseInt(userRoleStr);
          if (userRole == 1) {
            response.sendRedirect(request.getContextPath() + "/categories");
          } else {
            response.sendRedirect(request.getContextPath() + "/welcome");
          }
        } catch (NumberFormatException e) {
          response.sendRedirect(request.getContextPath() + "/welcome");
        }
        return;
      }
    }

    // Forward to login page
    request.getRequestDispatcher("/login.html").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    String username = request.getParameter("username");
    String password = request.getParameter("password");
    String rememberMe = request.getParameter("rememberMe");

    // Validate input
    if (username == null || username.trim().isEmpty() ||
        password == null || password.trim().isEmpty()) {
      response.sendRedirect(request.getContextPath() + "/login.html?error=missing_fields");
      return;
    }

    // Authenticate user using database
    User user = userService.authenticate(username.trim(), password);

    if (user != null) {
      // Authentication successful
      if (rememberMe != null && rememberMe.equals("on")) {
        // If "Remember Me" is checked, save information in cookie
        Cookie usernameCookie = new Cookie("username", user.getUsername());
        usernameCookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
        usernameCookie.setPath("/");
        response.addCookie(usernameCookie);

        // Also save user info in cookie for welcome page
        Cookie userInfoCookie = new Cookie("userInfo", user.getFullname());
        userInfoCookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
        userInfoCookie.setPath("/");
        response.addCookie(userInfoCookie);

        // Save role in cookie
        Cookie roleCookie = new Cookie("userRole", String.valueOf(user.getRoleId()));
        roleCookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
        roleCookie.setPath("/");
        response.addCookie(roleCookie);
      } else {
        // If "Remember Me" is not checked, save in session
        HttpSession session = request.getSession();
        session.setAttribute("username", user.getUsername());
        session.setAttribute("userInfo", user.getFullname());
        session.setAttribute("userId", user.getId());
        session.setAttribute("userRole", user.getRoleId());
      }

      // Redirect based on user role
      if (user.getRoleId() == 1) {
        response.sendRedirect(request.getContextPath() + "/categories");
      } else {
        response.sendRedirect(request.getContextPath() + "/welcome");
      }
    } else {
      // Authentication failed
      response.sendRedirect(request.getContextPath() + "/login.html?error=invalid_credentials");
    }
  }
}
