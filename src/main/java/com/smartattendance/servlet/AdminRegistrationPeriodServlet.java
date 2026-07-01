package com.smartattendance.servlet;

import com.smartattendance.dao.RegistrationPeriodDAO;
import com.smartattendance.dao.RegistrationPeriodDAO.RegistrationPeriod;
import com.smartattendance.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * AdminRegistrationPeriodServlet — manage course registration windows.
 * University only — admin creates periods, students enroll within them.
 */
@WebServlet("/admin/registration-periods")
public class AdminRegistrationPeriodServlet extends HttpServlet {

    private final RegistrationPeriodDAO periodDAO = new RegistrationPeriodDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            List<RegistrationPeriod> periods = periodDAO.getAllPeriods();
            RegistrationPeriod current = periodDAO.getCurrentOpenPeriod();

            req.setAttribute("periods", periods);
            req.setAttribute("currentPeriod", current);

            req.getRequestDispatcher("/admin-registration-periods.jsp").forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load registration periods.");
            req.getRequestDispatcher("/admin-registration-periods.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            String action = req.getParameter("action");

            if ("create".equals(action)) {
                String academicYear = req.getParameter("academicYear");
                String semester     = req.getParameter("semester");
                Date   startDate    = Date.valueOf(req.getParameter("startDate"));
                Date   endDate      = Date.valueOf(req.getParameter("endDate"));

                if (endDate.before(startDate)) {
                    req.getSession().setAttribute("flashMessage",
                        "End date must be after start date.");
                    resp.sendRedirect(req.getContextPath() + "/admin/registration-periods");
                    return;
                }

                periodDAO.createPeriod(academicYear, semester, startDate, endDate);
                req.getSession().setAttribute("flashMessage",
                    "Registration period created: " + academicYear
                    + " Semester " + semester + ".");

            } else if ("close".equals(action)) {
                int id = Integer.parseInt(req.getParameter("periodId"));
                periodDAO.closePeriod(id);
                req.getSession().setAttribute("flashMessage",
                    "Registration period closed manually.");

            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("periodId"));
                periodDAO.deletePeriod(id);
                req.getSession().setAttribute("flashMessage",
                    "Registration period deleted.");
            }

            resp.sendRedirect(req.getContextPath() + "/admin/registration-periods");

        } catch (IllegalArgumentException e) {
            req.getSession().setAttribute("flashMessage",
                "Invalid date format — use YYYY-MM-DD.");
            resp.sendRedirect(req.getContextPath() + "/admin/registration-periods");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage",
                "Database error: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/registration-periods");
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