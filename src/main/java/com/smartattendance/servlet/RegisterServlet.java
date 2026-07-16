package com.smartattendance.servlet;

import com.smartattendance.dao.InstitutionDAO;
import com.smartattendance.dao.UserDAO;
import com.smartattendance.model.Institution;
import com.smartattendance.model.User;
import com.smartattendance.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final InstitutionDAO institutionDAO = new InstitutionDAO();
    private final UserDAO        userDAO        = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String fullName      = req.getParameter("fullName");
        String email         = req.getParameter("email");
        String phone         = req.getParameter("phone");
        String password      = req.getParameter("password");
        String institution   = req.getParameter("institutionName");
        String category      = req.getParameter("institutionCategory");
        String username      = req.getParameter("username");

        if (fullName == null || fullName.isBlank() || institution == null || institution.isBlank()
                || category == null || category.isBlank() || password == null || password.length() < 6
                || username == null || username.isBlank()) {
            req.setAttribute("error", "All fields are required and password must be at least 6 characters.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        try {
            if (userDAO.findByLogin(username) != null) {
                req.setAttribute("error", "Username is already in use.");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }

            User existingByEmail = userDAO.findByLogin(email);
            if (existingByEmail != null) {
                req.setAttribute("error", "Email is already in use.");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }

            if (phone != null && !phone.isBlank() && userDAO.findByLogin(phone) != null) {
                req.setAttribute("error", "Phone number is already in use.");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }

            Institution inst = new Institution(institution.trim(), Institution.Category.valueOf(category));
            inst = institutionDAO.create(inst);

            User admin = new User();
            admin.setUsername(username.trim());
            admin.setPassword(PasswordUtil.hash(password));
            admin.setFullName(fullName.trim());
            admin.setEmail(email.trim());
            admin.setPhone(phone != null ? phone.trim() : null);
            admin.setRole(User.Role.ADMIN);
            admin.setInstitutionId(inst.getId());
            userDAO.addUser(admin);

            req.getSession().setAttribute("flashMessage",
                    "Institution created successfully. You may now log in.");
            resp.sendRedirect(req.getContextPath() + "/login");

        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "Invalid institution category selected.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "A database error occurred while creating your account.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        }
    }
}
