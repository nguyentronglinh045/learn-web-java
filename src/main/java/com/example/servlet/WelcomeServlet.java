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
 * Servlet for displaying welcome page after successful login
 * Handles user session and cookie management
 */
@WebServlet("/welcome")
public class WelcomeServlet extends HttpServlet {
  private UserService userService;

  @Override
  public void init() throws ServletException {
    super.init();
    this.userService = new UserService();
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    String username = null;
    String userInfo = null;

    // Check session first
    HttpSession session = request.getSession(false);
    if (session != null && session.getAttribute("username") != null) {
      username = (String) session.getAttribute("username");
      userInfo = (String) session.getAttribute("userInfo");
    }

    // If not in session, check cookie
    if (username == null) {
      Cookie[] cookies = request.getCookies();
      if (cookies != null) {
        String userRole = null;
        for (Cookie cookie : cookies) {
          if ("username".equals(cookie.getName())) {
            username = cookie.getValue();
          }
          if ("userRole".equals(cookie.getName())) {
            userRole = cookie.getValue();
          }
        }

        // If we found username in cookie, create session for better experience
        if (username != null) {
          HttpSession newSession = request.getSession();
          newSession.setAttribute("username", username);
          if (userRole != null) {
            try {
              newSession.setAttribute("userRole", Integer.parseInt(userRole));
            } catch (NumberFormatException e) {
              // Ignore invalid role
            }
          }

          // Get user info from cookie
          for (Cookie cookie : cookies) {
            if ("userInfo".equals(cookie.getName())) {
              userInfo = cookie.getValue();
              newSession.setAttribute("userInfo", userInfo);
              break;
            }
          }
        }
      }
    }

    // If no username found, redirect to login
    if (username == null) {
      response.sendRedirect(request.getContextPath() + "/login");
      return;
    }

    // Get full user information from database
    User user = userService.getUserByUsername(username);
    if (user != null) {
      // Set user information in request attributes for JSP/HTML
      request.setAttribute("user", user);
      request.setAttribute("username", user.getUsername());
      request.setAttribute("fullname", user.getFullname());
      request.setAttribute("email", user.getEmail());
      request.setAttribute("roleId", user.getRoleId());
    } else {
      // Fallback to cookie/session data
      request.setAttribute("username", username);
      request.setAttribute("fullname", userInfo != null ? userInfo : username);
    }

    // Forward to welcome JSP page
    request.getRequestDispatcher("/welcome.jsp").forward(request, response);
  }
}
