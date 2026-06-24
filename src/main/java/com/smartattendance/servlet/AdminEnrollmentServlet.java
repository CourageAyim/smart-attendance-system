package com.smartattendance.servlet;

import com.smartattendance.dao.*;
import com.smartattendance.model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/enrollments")
public class AdminEnrollmentServlet extends HttpServlet {

    private final SubjectOfferingDAO offeringDAO    = new SubjectOfferingDAO();
    private final EnrollmentDAO      enrollmentDAO  = new EnrollmentDAO();
    private final StudentDAO         studentDAO     = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            int offeringId = Integer.parseInt(req.getParameter("offeringId"));
            SubjectOffering offering = offeringDAO.getOfferingById(offeringId);

            if (offering == null) {
                resp.sendRedirect(req.getContextPath() + "/admin/subjects");
                return;
            }

            List<Enrollment> enrolled = enrollmentDAO.getEnrollmentsByOffering(offeringId);

            List<Integer> enrolledIds = enrollmentDAO.getEnrolledStudentIds(offeringId);
            List<Student> allStudents = studentDAO.getAllStudents();
            allStudents.removeIf(s -> enrolledIds.contains(s.getId()));

            req.setAttribute("offering",       offering);
            req.setAttribute("enrolled",       enrolled);
            req.setAttribute("unenrolledStudents", allStudents);

            req.getRequestDispatcher("/admin-enrollments.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/subjects");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load enrollment data.");
            req.getRequestDispatcher("/admin-enrollments.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            int offeringId = Integer.parseInt(req.getParameter("offeringId"));
            String action  = req.getParameter("action");

            if ("enroll".equals(action)) {
                int studentId = Integer.parseInt(req.getParameter("studentId"));
                if (!enrollmentDAO.isEnrolled(studentId, offeringId)) {
                    enrollmentDAO.enroll(studentId, offeringId);
                    req.getSession().setAttribute("flashMessage", "Student enrolled successfully.");
                } else {
                    req.getSession().setAttribute("flashMessage", "Student is already enrolled.");
                }

            } else if ("unenroll".equals(action)) {
                int studentId = Integer.parseInt(req.getParameter("studentId"));
                enrollmentDAO.unenroll(studentId, offeringId);
                req.getSession().setAttribute("flashMessage", "Student unenrolled.");
            }

            resp.sendRedirect(req.getContextPath() + "/admin/enrollments?offeringId=" + offeringId);

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/subjects");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage", "Operation failed — check server logs.");
            resp.sendRedirect(req.getContextPath() + "/admin/subjects");
        }
    }

    private User requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) { resp.sendRedirect(req.getContextPath() + "/login"); return null; }
        if (!user.isAdmin()) { resp.sendRedirect(req.getContextPath() + "/teacher/dashboard"); return null; }
        return user;
    }
}