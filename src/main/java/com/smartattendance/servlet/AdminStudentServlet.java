package com.smartattendance.servlet;

import com.smartattendance.dao.ClassDAO;
import com.smartattendance.dao.StudentDAO;
import com.smartattendance.model.Student;
import com.smartattendance.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/students")
public class AdminStudentServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();
    private final ClassDAO   classDAO   = new ClassDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        try {
            List<Student>        students = studentDAO.getAllStudents();
            Map<Integer, String> classes  = classDAO.getAllClasses();

            req.setAttribute("students", students);
            req.setAttribute("classes",  classes);

            // If editing, load the specific student
            String editId = req.getParameter("edit");
            if (editId != null) {
                Student toEdit = studentDAO.getStudentById(Integer.parseInt(editId));
                req.setAttribute("editStudent", toEdit);
            }

            req.getRequestDispatcher("/admin-students.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin/students");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load students.");
            req.getRequestDispatcher("/admin-students.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        String action = req.getParameter("action");

        try {
            if ("add".equals(action)) {
                Student s = buildFromRequest(req);
                studentDAO.addStudent(s);
                req.getSession().setAttribute("flashMessage",
                        "Student \"" + s.getFullName() + "\" added successfully.");

            } else if ("update".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Student s = buildFromRequest(req);
                s.setId(id);
                studentDAO.updateStudent(s);
                req.getSession().setAttribute("flashMessage",
                        "Student \"" + s.getFullName() + "\" updated.");

            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Student s = studentDAO.getStudentById(id);
                studentDAO.deleteStudent(id);
                req.getSession().setAttribute("flashMessage",
                        "Student \"" + (s != null ? s.getFullName() : id) + "\" deleted.");
            }

            resp.sendRedirect(req.getContextPath() + "/admin/students");

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("flashMessage", "Invalid input — please check the form.");
            resp.sendRedirect(req.getContextPath() + "/admin/students");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage", "Database error — " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/students");
        }
    }

    private Student buildFromRequest(HttpServletRequest req) {
        String fullName    = req.getParameter("fullName");
        String matricule   = req.getParameter("matricule");
        String classIdStr  = req.getParameter("classId");
        String parentPhone = req.getParameter("parentPhone");
        String parentName  = req.getParameter("parentName");
        String gender      = req.getParameter("gender");

        Integer classId = (classIdStr != null && !classIdStr.isBlank())
                ? Integer.parseInt(classIdStr) : null;

        return new Student(fullName, matricule, classId, parentPhone, parentName, gender);
    }

    private User requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) { resp.sendRedirect(req.getContextPath() + "/login"); return null; }
        if (!user.isAdmin()) { resp.sendRedirect(req.getContextPath() + "/teacher/dashboard"); return null; }
        return user;
    }
}