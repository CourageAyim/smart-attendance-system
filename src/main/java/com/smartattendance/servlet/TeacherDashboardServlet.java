package com.smartattendance.servlet;

import com.smartattendance.dao.InstitutionDAO;
import com.smartattendance.dao.TimetableSessionDAO;
import com.smartattendance.model.Institution;
import com.smartattendance.model.TimetableSession;
import com.smartattendance.model.TimetableSession.Day;
import com.smartattendance.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/teacher/dashboard")
public class TeacherDashboardServlet extends HttpServlet {

    private final TimetableSessionDAO sessionDAO = new TimetableSessionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!user.isTeacher()) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        try {
            Day today = Day.fromJavaDayOfWeek(LocalDate.now().getDayOfWeek());
            List<TimetableSession> todaysSessions =
                    sessionDAO.getTodaysSessionsForTeacher(user.getId(), today);
            Institution institution = new InstitutionDAO().getById(user.getInstitutionId());

            req.setAttribute("institutionName", institution != null ? institution.getName() : "Institution");
            req.setAttribute("todaysSessions", todaysSessions);
            req.setAttribute("sessionCount", todaysSessions.size());
            req.setAttribute("teacherName", user.getFullName());
            req.setAttribute("todayLabel", LocalDate.now().toString());

            req.getRequestDispatcher("/teacher-dashboard.jsp").forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load today's sessions.");
            req.getRequestDispatcher("/teacher-dashboard.jsp").forward(req, resp);
        }
    }
}