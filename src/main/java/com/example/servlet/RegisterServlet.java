package com.example.servlet;

import com.example.model.User;
import com.example.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet for handling user registration
 * Handles both GET (display form) and POST (process registration) requests
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
  private UserService userService;

  @Override
  public void init() throws ServletException {
    super.init();
    this.userService = new UserService();
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    // Forward to registration HTML page
    request.getRequestDispatcher("/register.html").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    // Get form parameters
    String username = request.getParameter("username");
    String email = request.getParameter("email");
    String fullname = request.getParameter("fullname");
    String password = request.getParameter("password");
    String confirmPassword = request.getParameter("confirmPassword");
    String phone = request.getParameter("phone");

    // Validate required fields
    if (username == null || username.trim().isEmpty() ||
        email == null || email.trim().isEmpty() ||
        fullname == null || fullname.trim().isEmpty() ||
        password == null || password.trim().isEmpty()) {

      response.sendRedirect(request.getContextPath() + "/register.html?error=missing_fields");
      return;
    }

    // Validate password confirmation
    if (!password.equals(confirmPassword)) {
      response.sendRedirect(request.getContextPath() + "/register.html?error=password_mismatch");
      return;
    }

    // Check if username already exists
    if (userService.usernameExists(username)) {
      response.sendRedirect(request.getContextPath() + "/register.html?error=username_exists");
      return;
    }

    // Check if email already exists
    if (userService.emailExists(email)) {
      response.sendRedirect(request.getContextPath() + "/register.html?error=email_exists");
      return;
    }

    // Attempt to register user
    User newUser = userService.registerUser(username, email, fullname, password, phone);

    if (newUser != null) {
      // Registration successful - redirect to login with success message
      response.sendRedirect(request.getContextPath() + "/login.html?success=registered");
    } else {
      // Registration failed - redirect back to register with error
      response.sendRedirect(request.getContextPath() + "/register.html?error=registration_failed");
    }
  }
}
