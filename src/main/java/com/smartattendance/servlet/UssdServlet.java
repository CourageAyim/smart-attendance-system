package com.smartattendance.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.smartattendance.dao.StudentDAO;
import com.smartattendance.model.Student;
import com.smartattendance.util.DBConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.List;

@WebServlet("/ussd")
public class UssdServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");

        String phoneNumber = req.getParameter("phoneNumber");
        String sessionId   = req.getParameter("sessionId");
        String text        = req.getParameter("text");

        JsonObject result = new JsonObject();

        try {
            if (text == null || text.isBlank()) {
                result = handleStep0(phoneNumber);
            } else {
                result = handleNextStep(sessionId, phoneNumber, text);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            result.addProperty("type", "END");
            result.addProperty("message", "A system error occurred. Please try again later.");
        }

        resp.getWriter().write(gson.toJson(result));
    }

    private JsonObject handleStep0(String phoneNumber) throws SQLException {
        JsonObject out = new JsonObject();
        List<Student> children = studentDAO.getStudentsByParentPhone(phoneNumber);

        if (children.isEmpty()) {
            out.addProperty("type", "END");
            out.addProperty("message", "No student records found for this number.");
            return out;
        }

        Student student = children.get(0);
        List<String[]> alerts = getTodaysAlertsForStudent(student.getId());

        if (alerts.isEmpty()) {
            out.addProperty("type", "END");
            out.addProperty("message", "No attendance alerts for " + student.getFullName() + " today.");
            return out;
        }

        StringBuilder menu = new StringBuilder();
        menu.append("Attendance alert for ").append(student.getFullName()).append(":\n");
        for (String[] a : alerts) {
            menu.append("- ").append(a[0]).append(": ").append(a[1]).append("\n");
        }
        menu.append("\n1. Acknowledge\n2. Give a reason\n3. Request more info");

        out.addProperty("type", "CON");
        out.addProperty("message", menu.toString());
        out.addProperty("studentId", student.getId());
        return out;
    }

    private JsonObject handleNextStep(String sessionId, String phoneNumber, String text) throws SQLException {
        JsonObject out = new JsonObject();
        String[] inputs = text.split("\\*"); 

        List<Student> children = studentDAO.getStudentsByParentPhone(phoneNumber);
        if (children.isEmpty()) {
            out.addProperty("type", "END");
            out.addProperty("message", "No student records found for this number.");
            return out;
        }
        Student student = children.get(0);
        String choice = inputs[inputs.length - 1]; 

        if (inputs.length == 1) {
            switch (choice) {
                case "1":
                    saveReply(student.getId(), phoneNumber, "ACKNOWLEDGED", null);
                    out.addProperty("type", "END");
                    out.addProperty("message", "Thank you. Your acknowledgement has been recorded.");
                    return out;
                case "2":
                    out.addProperty("type", "CON");
                    out.addProperty("message", "Please type the reason for the absence/lateness:");
                    return out;
                case "3":
                    out.addProperty("type", "END");
                    out.addProperty("message",
                        "For more information, please contact the school office during working hours.");
                    return out;
                default:
                    out.addProperty("type", "END");
                    out.addProperty("message",
                        "Invalid option '" + choice + "'. Please dial *123# again and reply with 1, 2, or 3.");
                    return out;
            }
        }

       
        saveReply(student.getId(), phoneNumber, "REASON_PROVIDED", choice);
        out.addProperty("type", "END");
        out.addProperty("message", "Thank you. Your explanation has been recorded and sent to the school.");
        return out;
    }

    private List<String[]> getTodaysAlertsForStudent(int studentId) throws SQLException {
        String sql = "SELECT sub.name AS subject_name, a.status "
                   + "FROM attendance a "
                   + "JOIN timetable_sessions ts ON a.session_id = ts.id "
                   + "JOIN subjects sub ON ts.subject_id = sub.id "
                   + "WHERE a.student_id = ? AND a.attendance_date = CURDATE() "
                   + "AND a.status IN ('ABSENT','LATE')";
        List<String[]> list = new java.util.ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{ rs.getString("subject_name"), rs.getString("status") });
                }
            }
        }
        return list;
    }

    private void saveReply(int studentId, String phone, String replyType, String reasonText) throws SQLException {
        String sql = "INSERT INTO parent_replies (attendance_id, phone_number, reply_type, reason_text) "
                   + "SELECT a.id, ?, ?, ? FROM attendance a "
                   + "WHERE a.student_id = ? AND a.attendance_date = CURDATE() "
                   + "AND a.status IN ('ABSENT','LATE') LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, replyType);
            ps.setString(3, reasonText);
            ps.setInt   (4, studentId);
            ps.executeUpdate();
        }
    }
}