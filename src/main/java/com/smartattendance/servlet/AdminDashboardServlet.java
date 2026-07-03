package com.smartattendance.servlet;

import com.smartattendance.dao.*;
import com.smartattendance.model.*;
import com.smartattendance.model.Attendance.Status;
import com.smartattendance.service.SmsService;
import com.smartattendance.dao.RiskPredictionDAO.RiskPrediction;
import com.smartattendance.dao.AnomalyDAO.AnomalyFlag;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;




@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final StudentDAO    studentDAO    = new StudentDAO();
    private final ClassDAO      classDAO      = new ClassDAO();
    private final SubjectDAO    subjectDAO    = new SubjectDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final SmsService    smsService    = new SmsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
           req.setAttribute("adminName",      admin.getFullName());
            req.setAttribute("studentCount",   studentDAO.countStudents());
            req.setAttribute("classCount",     classDAO.countClasses());
            req.setAttribute("subjectCount",   subjectDAO.countSubjects());
            req.setAttribute("presentToday",   attendanceDAO.countTodayByStatus(Status.PRESENT));
            req.setAttribute("absentToday",    attendanceDAO.countTodayByStatus(Status.ABSENT));
            req.setAttribute("lateToday",      attendanceDAO.countTodayByStatus(Status.LATE));
            req.setAttribute("smsSentToday",   smsService.countSmsSentToday());
            req.setAttribute("recentLogs",     smsService.getRecentLogs(10));

            // ML intelligence panel
            req.setAttribute("atRiskStudents",   riskDAO.getAtRiskPredictions());
            req.setAttribute("atRiskCount",      riskDAO.countAtRisk());
            req.setAttribute("pendingAnomalies", anomalyDAO.getPendingFlags());
            req.setAttribute("anomalyCount",     anomalyDAO.countPendingFlags());
            req.setAttribute("lastMLRun",        riskDAO.getLastPredictionTime());

            req.getRequestDispatcher("/admin-dashboard.jsp").forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load dashboard data.");
            req.getRequestDispatcher("/admin-dashboard.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        String action = req.getParameter("action");

        if ("sendDigest".equals(action)) {
            try {
                int sentCount = smsService.sendTodaysDigests();
                req.getSession().setAttribute("flashMessage",
                        sentCount == 0
                            ? "Digest run complete — no students had absences/lates today, so no SMS was needed."
                            : "Digest sent: " + sentCount + " SMS message(s) delivered.");
            } catch (SQLException e) {
                e.printStackTrace();
                req.getSession().setAttribute("flashMessage", "Digest run failed — check server logs.");
            }
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }

    private User requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
            return null;
        }
        return user;
    }

    private final RiskPredictionDAO riskDAO   = new RiskPredictionDAO();
    private final AnomalyDAO        anomalyDAO = new AnomalyDAO();
}