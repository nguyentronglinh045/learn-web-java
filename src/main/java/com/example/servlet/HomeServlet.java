package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Home servlet that redirects to login if not authenticated
 * or to welcome page if authenticated
 */
@WebServlet(urlPatterns = { "/index" })
public class HomeServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    // Check if user is authenticated
    if (isUserAuthenticated(request)) {
      // User is authenticated, redirect to welcome page
      response.sendRedirect(request.getContextPath() + "/welcome");
    } else {
      // User not authenticated, redirect to login
      response.sendRedirect(request.getContextPath() + "/login");
    }
  }

  /**
   * Check if user is authenticated via session or cookie
   */
  private boolean isUserAuthenticated(HttpServletRequest request) {
    // Check session first
    HttpSession session = request.getSession(false);
    if (session != null && session.getAttribute("username") != null) {
      return true;
    }

    // Check cookies
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
      for (Cookie cookie : cookies) {
        if ("username".equals(cookie.getName()) &&
            cookie.getValue() != null &&
            !cookie.getValue().trim().isEmpty()) {
          return true;
        }
      }
    }

    return false;
  }
}