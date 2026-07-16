package com.smartattendance.servlet;

import com.smartattendance.dao.*;
import com.smartattendance.model.*;
import com.smartattendance.model.Attendance.Status;
import com.smartattendance.service.SmsService;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;




@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final StudentDAO           studentDAO    = new StudentDAO();
    private final ClassDAO             classDAO      = new ClassDAO();
    private final SubjectDAO           subjectDAO    = new SubjectDAO();
    private final AttendanceDAO        attendanceDAO = new AttendanceDAO();
    private final SmsService           smsService    = new SmsService();
    private final RiskPredictionDAO    riskDAO       = new RiskPredictionDAO();
    private final AnomalyDAO           anomalyDAO    = new AnomalyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            Institution institution = new InstitutionDAO().getById(admin.getInstitutionId());
            Institution.Category category = institution != null ? institution.getCategory() : Institution.Category.PRIMARY;
            int institutionId = admin.getInstitutionId();

            int classCount   = classDAO.countClassesByInstitution(institutionId);
            int studentCount = studentDAO.countStudentsByInstitution(institutionId);
            int teacherCount = new UserDAO().countTeachersByInstitution(institutionId);
            int subjectCount = subjectDAO.countSubjectsByInstitution(institutionId);
            int presentCount = attendanceDAO.countTodayByStatusAndInstitution(Status.PRESENT, institutionId);
            int totalAttendance = attendanceDAO.countTodayTotalByInstitution(institutionId);
            String attendanceRate = totalAttendance > 0
                    ? Math.round(presentCount * 100.0f / totalAttendance) + "%"
                    : "N/A";

            RegistrationPeriodDAO.RegistrationPeriod currentPeriod = new RegistrationPeriodDAO().getCurrentOpenPeriod();
            String registrationStatus = currentPeriod != null ? currentPeriod.getStatusLabel() : "CLOSED";
            String registrationLabel = currentPeriod != null ? currentPeriod.getLabel() : "No active registration period";

            req.setAttribute("institutionName",  institution != null ? institution.getName() : "Institution");
            req.setAttribute("dashboardCategory", category.name());
            req.setAttribute("adminName",         admin.getFullName());
            req.setAttribute("studentCount",      studentCount);
            req.setAttribute("classCount",        classCount);
            req.setAttribute("teacherCount",      teacherCount);
            req.setAttribute("subjectCount",      subjectCount);
            req.setAttribute("presentToday",      presentCount);
            req.setAttribute("absentToday",       attendanceDAO.countTodayByStatusAndInstitution(Status.ABSENT, institutionId));
            req.setAttribute("lateToday",         attendanceDAO.countTodayByStatusAndInstitution(Status.LATE, institutionId));
            req.setAttribute("attendanceRate",    attendanceRate);
            req.setAttribute("smsSentToday",      smsService.countSmsSentTodayByInstitution(institutionId));
            req.setAttribute("recentLogs",        smsService.getRecentLogsByInstitution(institutionId, 10));
            req.setAttribute("registrationStatus", registrationStatus);
            req.setAttribute("registrationLabel",  registrationLabel);

            // ML intelligence panel
            req.setAttribute("atRiskStudents",   riskDAO.getAtRiskPredictionsByInstitution(institutionId));
            req.setAttribute("atRiskCount",      riskDAO.countAtRiskByInstitution(institutionId));
            req.setAttribute("pendingAnomalies", anomalyDAO.getPendingFlagsByInstitution(institutionId));
            req.setAttribute("anomalyCount",     anomalyDAO.countPendingFlagsByInstitution(institutionId));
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
                int sentCount = smsService.sendTodaysDigestsForInstitution(admin.getInstitutionId());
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
}