package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/welcome-ajax")
public class WelcomeAjaxServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = null;

        // Kiểm tra session trước
        Object sessionUsername = request.getSession().getAttribute("username");
        if (sessionUsername != null) {
            username = sessionUsername.toString();
        }

        // Nếu không có trong session, kiểm tra cookie
        if (username == null) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("username".equals(cookie.getName())) {
                        username = cookie.getValue();
                        break;
                    }
                }
            }
        }

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        if (username != null) {
            // Return username as JSON
            out.print("{\"username\":\"" + username + "\"}");
        } else {
            // Not authenticated
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"Not authenticated\"}");
        }
    }
}
