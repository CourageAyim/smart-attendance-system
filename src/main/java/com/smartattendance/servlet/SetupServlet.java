package com.smartattendance.servlet;

import com.smartattendance.service.ConfigService;
import com.smartattendance.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/setup")
public class SetupServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
            return;
        }

        if (ConfigService.isConfigured()) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        req.getRequestDispatcher("/setup.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String schoolName = req.getParameter("schoolName");
        String schoolType = req.getParameter("schoolType");

        if (schoolName == null || schoolName.isBlank()
                || schoolType == null || schoolType.isBlank()) {
            req.setAttribute("error", "Both school name and type are required.");
            req.getRequestDispatcher("/setup.jsp").forward(req, resp);
            return;
        }

        boolean saved = ConfigService.saveConfig(schoolName.trim(), schoolType.trim());

        if (saved) {
            req.getSession().setAttribute("flashMessage",
                "System configured successfully as " + schoolType + " school. Welcome!");
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } else {
            req.setAttribute("error", "Could not save configuration. Please try again.");
            req.getRequestDispatcher("/setup.jsp").forward(req, resp);
        }
    }
}