package com.smartattendance.servlet;

import com.smartattendance.dao.*;
import com.smartattendance.model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/subjects")
public class AdminSubjectServlet extends HttpServlet {

    private final SubjectDAO         subjectDAO  = new SubjectDAO();
    private final SubjectOfferingDAO offeringDAO = new SubjectOfferingDAO();
    private final ClassDAO           classDAO    = new ClassDAO();
    private final UserDAO            userDAO     = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            // Show offerings (subject + class + teacher) not raw subjects
            List<SubjectOffering>  offerings = offeringDAO.getAllOfferingsByInstitution(admin.getInstitutionId());
            List<Subject>          subjects  = subjectDAO.getAllSubjectsByInstitution(admin.getInstitutionId());
            Map<Integer, String>   classes   = classDAO.getAllClassesByInstitution(admin.getInstitutionId());
            List<User>             teachers  = userDAO.getTeachersByInstitution(admin.getInstitutionId());

            req.setAttribute("offerings", offerings);
            req.setAttribute("subjects",  subjects);
            req.setAttribute("classes",   classes);
            req.setAttribute("teachers",  teachers);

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
            String action = req.getParameter("action");

            if ("addOffering".equals(action)) {
                // Step A: resolve or create the abstract subject
                String subjectIdStr = req.getParameter("subjectId");
                String newName      = req.getParameter("newSubjectName");
                String newCode      = req.getParameter("newSubjectCode");
                String classIdStr   = req.getParameter("classId");
                int    teacherId    = Integer.parseInt(req.getParameter("teacherId"));
                Integer classId     = (classIdStr != null && !classIdStr.isBlank())
                                      ? Integer.parseInt(classIdStr) : null;

                int subjectId;

                if (subjectIdStr != null && !subjectIdStr.isBlank()) {
                    // Use existing subject
                    subjectId = Integer.parseInt(subjectIdStr);
                } else {
                    // Create new abstract subject first
                    if (newCode == null || newCode.isBlank()) {
                        req.getSession().setAttribute("flashMessage",
                            "Subject code is required when creating a new subject.");
                        resp.sendRedirect(req.getContextPath() + "/admin/subjects");
                        return;
                    }
                    if (subjectDAO.codeExists(newCode.trim())) {
                        req.getSession().setAttribute("flashMessage",
                            "Subject code \"" + newCode + "\" already exists. "
                          + "Select it from the dropdown instead.");
                        resp.sendRedirect(req.getContextPath() + "/admin/subjects");
                        return;
                    }
                    Subject newSubject = new Subject(newName.trim(), newCode.trim());
                    subjectDAO.addSubject(newSubject);
                    subjectId = subjectDAO.getSubjectByCode(newCode.trim()).getId();
                }

                // Step B: create the offering (subject + class + teacher)
                if (offeringDAO.offeringExists(subjectId, classId, teacherId, admin.getInstitutionId())) {
                    req.getSession().setAttribute("flashMessage",
                        "This subject is already assigned to that class and teacher.");
                    resp.sendRedirect(req.getContextPath() + "/admin/subjects");
                    return;
                }

                SubjectOffering offering = new SubjectOffering();
                offering.setSubjectId(subjectId);
                offering.setClassId(classId);
                offering.setTeacherId(teacherId);
                offering.setInstitutionId(admin.getInstitutionId());
                offeringDAO.addOffering(offering);

                req.getSession().setAttribute("flashMessage", "Subject offering created successfully.");

            } else if ("deleteOffering".equals(action)) {
                // For now: just remove the offering (not the abstract subject,
                // since it may be used by other offerings)
                int offeringId = Integer.parseInt(req.getParameter("offeringId"));
                offeringDAO.deleteOffering(offeringId);
                req.getSession().setAttribute("flashMessage", "Offering removed.");
            }

            resp.sendRedirect(req.getContextPath() + "/admin/subjects");

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("flashMessage", "Invalid input — please check all fields.");
            resp.sendRedirect(req.getContextPath() + "/admin/subjects");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage", "Database error: " + e.getMessage());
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