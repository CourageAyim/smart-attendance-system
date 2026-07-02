package com.smartattendance.servlet;

import com.smartattendance.dao.AttendanceDAO;
import com.smartattendance.model.Attendance;
import com.smartattendance.model.Enrollment;
import com.smartattendance.model.User;
import com.smartattendance.model.Student;
import com.smartattendance.service.EnrollmentService;
import com.smartattendance.dao.RegistrationPeriodDAO.RegistrationPeriod;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends HttpServlet {

    private final EnrollmentService enrollmentService = new EnrollmentService();
    private final AttendanceDAO     attendanceDAO     = new AttendanceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = requireStudent(req, resp);
        if (user == null) return;

        try {
            Student student = enrollmentService.getLinkedStudent(user.getFullName());

            if (student == null) {
                req.setAttribute("error",
                    "No student record found for your account. "
                  + "Please contact the administrator.");
                req.setAttribute("studentName", user.getFullName());
                req.getRequestDispatcher("/student-dashboard.jsp").forward(req, resp);
                return;
            }

            RegistrationPeriod openPeriod = enrollmentService.getCurrentOpenPeriod();
            RegistrationPeriod nextPeriod = enrollmentService.getNextUpcomingPeriod();
            List<Enrollment>   enrolled   = enrollmentService.getEnrolledCourses(student.getId());
            List<Attendance>   recent     = attendanceDAO.getAttendanceByStudent(student.getId());

            req.setAttribute("studentName",  user.getFullName());
            req.setAttribute("student",      student);
            req.setAttribute("openPeriod",   openPeriod);
            req.setAttribute("nextPeriod",   nextPeriod);
            req.setAttribute("enrolled",     enrolled);
            req.setAttribute("recentAttendance", recent.subList(0, Math.min(recent.size(), 10)));

            req.getRequestDispatcher("/student-dashboard.jsp").forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load your dashboard. Please try again.");
            req.getRequestDispatcher("/student-dashboard.jsp").forward(req, resp);
        }
    }

    private User requireStudent(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!user.isStudent()) {
            resp.sendRedirect(req.getContextPath() +
                (user.isAdmin() ? "/admin/dashboard" : "/teacher/dashboard"));
            return null;
        }
        return user;
    }
}