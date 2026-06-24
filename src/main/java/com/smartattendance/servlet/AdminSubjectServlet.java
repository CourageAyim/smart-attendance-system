package com.smartattendance.servlet;

import com.smartattendance.dao.*;
import com.smartattendance.model.*;
import com.smartattendance.model.SubjectOffering;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/subjects")
public class AdminSubjectServlet extends HttpServlet {

    private final SubjectDAO subjectDAO = new SubjectDAO();
    private final ClassDAO   classDAO   = new ClassDAO();
    private final UserDAO    userDAO    = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            List<Subject> subjects     = subjectDAO.getAllSubjects();
            Map<Integer, String> classes = classDAO.getAllClasses();
            List<User> teachers        = userDAO.getAllTeachers();

            req.setAttribute("subjects", subjects);
            req.setAttribute("classes",  classes);
            req.setAttribute("teachers", teachers);

            req.getRequestDispatcher("/admin-subjects.jsp").forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load subjects.");
            req.getRequestDispatcher("/admin-subjects.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            String name        = req.getParameter("name");
            String code        = req.getParameter("code");
            String classIdStr  = req.getParameter("classId");
            String teacherIdStr= req.getParameter("teacherId");

            if (code == null || code.isBlank()) {
                req.getSession().setAttribute("flashMessage", "Subject code is required.");
                resp.sendRedirect(req.getContextPath() + "/admin/subjects");
                return;
            }
            if (subjectDAO.codeExists(code.trim())) {
                req.getSession().setAttribute("flashMessage",
                    "A subject with code \"" + code + "\" already exists. Codes must be unique.");
                resp.sendRedirect(req.getContextPath() + "/admin/subjects");
                return;
            }

            Subject subject = new Subject(name.trim(), code.trim());
            subjectDAO.addSubject(subject);

            if (teacherIdStr != null && !teacherIdStr.isBlank()) {
                Subject created = subjectDAO.getSubjectByCode(code.trim());
                if (created != null) {
                    Integer classId = (classIdStr != null && !classIdStr.isBlank())
                            ? Integer.parseInt(classIdStr) : null;
                    int teacherId = Integer.parseInt(teacherIdStr);
                    SubjectOffering offering = new SubjectOffering();
                    offering.setSubjectId(created.getId());
                    offering.setClassId(classId);
                    offering.setTeacherId(teacherId);
                    new com.smartattendance.dao.SubjectOfferingDAO().addOffering(offering);
                }
            }

            req.getSession().setAttribute("flashMessage", "Subject \"" + name + "\" created.");
            resp.sendRedirect(req.getContextPath() + "/admin/subjects");

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("flashMessage", "Invalid input — please select a teacher.");
            resp.sendRedirect(req.getContextPath() + "/admin/subjects");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage", "Could not create subject — check inputs.");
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