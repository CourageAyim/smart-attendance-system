package com.smartattendance.servlet;

import com.smartattendance.dao.StudentDAO;
import com.smartattendance.dao.UserDAO;
import com.smartattendance.model.Student;
import com.smartattendance.model.User;
import com.smartattendance.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private final UserDAO    userDAO    = new UserDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            List<User>    users    = userDAO.getAllUsers();
            List<Student> students = studentDAO.getAllStudents();

            req.setAttribute("users",    users);
            req.setAttribute("students", students);

            req.getRequestDispatcher("/admin-users.jsp").forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load users.");
            req.getRequestDispatcher("/admin-users.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            String action   = req.getParameter("action");

            if ("create".equals(action)) {
                String username = req.getParameter("username");
                String password = req.getParameter("password");
                String fullName = req.getParameter("fullName");
                String email    = req.getParameter("email");
                String roleStr  = req.getParameter("role");

                // Validate username uniqueness
                if (userDAO.findByUsername(username) != null) {
                    req.getSession().setAttribute("flashMessage",
                        "Username \"" + username + "\" is already taken.");
                    resp.sendRedirect(req.getContextPath() + "/admin/users");
                    return;
                }

                // Validate password length
                if (password == null || password.length() < 6) {
                    req.getSession().setAttribute("flashMessage",
                        "Password must be at least 6 characters.");
                    resp.sendRedirect(req.getContextPath() + "/admin/users");
                    return;
                }

                User newUser = new User();
                newUser.setUsername(username.trim());
                newUser.setPassword(PasswordUtil.hash(password));
                newUser.setFullName(fullName.trim());
                newUser.setEmail(email != null ? email.trim() : "");
                newUser.setRole(User.Role.valueOf(roleStr));
                newUser.setInstitutionId(admin.getInstitutionId());

                userDAO.addUser(newUser);
                req.getSession().setAttribute("flashMessage",
                    "User \"" + username + "\" created successfully as " + roleStr + ".");

            } else if ("delete".equals(action)) {
                int userId = Integer.parseInt(req.getParameter("userId"));
                // Prevent deleting yourself
                User currentUser = (User) req.getSession().getAttribute("user");
                if (userId == currentUser.getId()) {
                    req.getSession().setAttribute("flashMessage",
                        "You cannot delete your own account.");
                    resp.sendRedirect(req.getContextPath() + "/admin/users");
                    return;
                }
                userDAO.deleteUser(userId);
                req.getSession().setAttribute("flashMessage", "User deleted.");
            }

            resp.sendRedirect(req.getContextPath() + "/admin/users");

        } catch (IllegalArgumentException e) {
            req.getSession().setAttribute("flashMessage", "Invalid role specified.");
            resp.sendRedirect(req.getContextPath() + "/admin/users");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage", "Database error: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/users");
        }
    }

    private User requireAdmin(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) { resp.sendRedirect(req.getContextPath() + "/login"); return null; }
        if (!user.isAdmin()) { resp.sendRedirect(req.getContextPath() + "/teacher/dashboard"); return null; }
        return user;
    }
}