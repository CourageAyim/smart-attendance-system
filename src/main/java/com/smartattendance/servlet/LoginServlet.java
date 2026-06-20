package com.smartattendance.servlet;

import com.smartattendance.dao.UserDAO;
import com.smartattendance.model.User;
import com.smartattendance.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // If already logged in, skip straight to the right dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            redirectToDashboard((User) session.getAttribute("user"), resp, req);
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = userDAO.findByUsername(username);

            if (user == null || !PasswordUtil.verify(password, user.getPassword())) {
                req.setAttribute("error", "Invalid username or password.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);

            redirectToDashboard(user, resp, req);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "A database error occurred. Please try again.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    private void redirectToDashboard(User user, HttpServletResponse resp, HttpServletRequest req)
            throws IOException {
        String target = user.isAdmin()
                ? req.getContextPath() + "/admin/dashboard"
                : req.getContextPath() + "/teacher/dashboard";
        resp.sendRedirect(target);
    }
}