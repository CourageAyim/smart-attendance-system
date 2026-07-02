package com.smartattendance.servlet;

import com.smartattendance.dao.*;
import com.smartattendance.model.*;
import com.smartattendance.model.Attendance.Status;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

@WebServlet("/teacher/mark")
public class MarkAttendanceServlet extends HttpServlet {

    private final TimetableSessionDAO sessionDAO    = new TimetableSessionDAO();
    private final EnrollmentDAO       enrollmentDAO = new EnrollmentDAO();
    private final StudentDAO          studentDAO    = new StudentDAO();
    private final AttendanceDAO       attendanceDAO = new AttendanceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = requireTeacher(req, resp);
        if (user == null) return;

        try {
            int sessionId = Integer.parseInt(req.getParameter("sessionId"));
            TimetableSession session = sessionDAO.getSessionById(sessionId);

            if (session == null || session.getTeacherId() != user.getId()) {
                resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
                return;
            }

           List<Student> students;
            if (com.smartattendance.service.ConfigService.isPrimary()) {
                com.smartattendance.dao.SubjectOfferingDAO offeringDAO =
                    new com.smartattendance.dao.SubjectOfferingDAO();
                com.smartattendance.model.SubjectOffering offering =
                    offeringDAO.getOfferingById(session.getOfferingId());
                if (offering != null && offering.getClassId() != null) {
                    students = studentDAO.getStudentsByClass(offering.getClassId());
                } else {
                    students = new java.util.ArrayList<>();
                }
            } else {
                List<Integer> enrolledIds =
                    enrollmentDAO.getEnrolledStudentIds(session.getOfferingId());
                students = new java.util.ArrayList<>();
                for (int sid : enrolledIds) {
                    Student s = studentDAO.getStudentById(sid);
                    if (s != null) students.add(s);
                }
            }
            students.sort(Comparator.comparing(Student::getFullName));

            Date today = Date.valueOf(LocalDate.now());
            List<Attendance> existing = attendanceDAO.getAttendanceBySessionAndDate(sessionId, today);
            Map<Integer, String> existingStatusByStudent = new HashMap<>();
            for (Attendance a : existing) {
                existingStatusByStudent.put(a.getStudentId(), a.getStatus().name());
            }

            req.setAttribute("session", session);
            req.setAttribute("students", students);
            req.setAttribute("existingStatus", existingStatusByStudent);
            req.setAttribute("todayLabel", today.toString());

            req.getRequestDispatcher("/mark-attendance.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load session details.");
            req.getRequestDispatcher("/teacher-dashboard.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = requireTeacher(req, resp);
        if (user == null) return;

        try {
            int sessionId = Integer.parseInt(req.getParameter("sessionId"));
            TimetableSession session = sessionDAO.getSessionById(sessionId);

            if (session == null || session.getTeacherId() != user.getId()) {
                resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
                return;
            }

           List<Student> students;
            if (com.smartattendance.service.ConfigService.isPrimary()) {
                com.smartattendance.dao.SubjectOfferingDAO offeringDAO =
                    new com.smartattendance.dao.SubjectOfferingDAO();
                com.smartattendance.model.SubjectOffering offering =
                    offeringDAO.getOfferingById(session.getOfferingId());
                if (offering != null && offering.getClassId() != null) {
                    students = studentDAO.getStudentsByClass(offering.getClassId());
                } else {
                    students = new java.util.ArrayList<>();
                }
            } else {
                List<Integer> enrolledIds =
                    enrollmentDAO.getEnrolledStudentIds(session.getOfferingId());
                students = new java.util.ArrayList<>();
                for (int sid : enrolledIds) {
                    Student s = studentDAO.getStudentById(sid);
                    if (s != null) students.add(s);
                }
            }
            Date today = Date.valueOf(LocalDate.now());

            for (Student studentObj : students) {
                int studentId = studentObj.getId();
                String statusParam = req.getParameter("status_" + studentId);
                if (statusParam == null) continue; 

                Attendance a = new Attendance(studentId, sessionId, today,
                        Status.valueOf(statusParam), user.getId());
                attendanceDAO.saveAttendance(a);
            }

            req.getSession().setAttribute("flashMessage", "Attendance saved for " + session.getSubjectName() + ".");
            resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");

        }  catch (IllegalArgumentException e) {
            resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not save attendance.");
            req.getRequestDispatcher("/teacher-dashboard.jsp").forward(req, resp);
        }
    }

    private User requireTeacher(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!user.isTeacher()) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return null;
        }
        return user;
    }
}