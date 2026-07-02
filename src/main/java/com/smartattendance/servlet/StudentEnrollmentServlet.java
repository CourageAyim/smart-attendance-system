package com.smartattendance.servlet;

import com.smartattendance.model.Student;
import com.smartattendance.model.SubjectOffering;
import com.smartattendance.model.User;
import com.smartattendance.service.EnrollmentService;
import com.smartattendance.service.EnrollmentService.EnrollmentResult;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/student/enrollment")
public class StudentEnrollmentServlet extends HttpServlet {

    private final EnrollmentService enrollmentService = new EnrollmentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = requireStudent(req, resp);
        if (user == null) return;

        try {
            Student student = enrollmentService.getLinkedStudent(user.getFullName());
            if (student == null) {
                resp.sendRedirect(req.getContextPath() + "/student/dashboard");
                return;
            }

            List<SubjectOffering> available = enrollmentService.getAvailableOfferings(student.getId());
            var openPeriod = enrollmentService.getCurrentOpenPeriod();
            var nextPeriod = enrollmentService.getNextUpcomingPeriod();

            req.setAttribute("student",     student);
            req.setAttribute("available",   available);
            req.setAttribute("openPeriod",  openPeriod);
            req.setAttribute("nextPeriod",  nextPeriod);

            req.getRequestDispatcher("/student-enrollment.jsp").forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load available courses.");
            req.getRequestDispatcher("/student-enrollment.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = requireStudent(req, resp);
        if (user == null) return;

        try {
            Student student = enrollmentService.getLinkedStudent(user.getFullName());
            if (student == null) {
                resp.sendRedirect(req.getContextPath() + "/student/dashboard");
                return;
            }

            String action     = req.getParameter("action");
            int    offeringId = Integer.parseInt(req.getParameter("offeringId"));

            EnrollmentResult result;

            if ("enroll".equals(action)) {
                result = enrollmentService.enroll(student.getId(), offeringId);
                switch (result) {
                    case SUCCESS:
                        req.getSession().setAttribute("flashMessage",
                            "Successfully enrolled in the course.");
                        break;
                    case WINDOW_CLOSED:
                        req.getSession().setAttribute("flashMessage",
                            "Registration is currently closed. "
                          + "You cannot enroll outside the registration window.");
                        break;
                    case ALREADY_ENROLLED:
                        req.getSession().setAttribute("flashMessage",
                            "You are already enrolled in this course.");
                        break;
                    default:
                        req.getSession().setAttribute("flashMessage",
                            "Could not complete enrollment. Please try again.");
                }

            } else if ("drop".equals(action)) {
                result = enrollmentService.drop(student.getId(), offeringId);
                switch (result) {
                    case SUCCESS:
                        req.getSession().setAttribute("flashMessage",
                            "Course dropped successfully.");
                        break;
                    case WINDOW_CLOSED:
                        req.getSession().setAttribute("flashMessage",
                            "Registration is currently closed. "
                          + "You cannot drop courses outside the registration window.");
                        break;
                    case NOT_ENROLLED:
                        req.getSession().setAttribute("flashMessage",
                            "You are not enrolled in this course.");
                        break;
                    default:
                        req.getSession().setAttribute("flashMessage",
                            "Could not complete drop request. Please try again.");
                }
            }

            resp.sendRedirect(req.getContextPath() + "/student/enrollment");

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/student/enrollment");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage",
                "A system error occurred. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/student/enrollment");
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