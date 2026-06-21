package com.smartattendance.servlet;

import com.smartattendance.dao.AttendanceDAO;
import com.smartattendance.dao.TimetableSessionDAO;
import com.smartattendance.model.Attendance;
import com.smartattendance.model.TimetableSession;
import com.smartattendance.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/teacher/history")
public class AttendanceHistoryServlet extends HttpServlet {

    private final TimetableSessionDAO sessionDAO    = new TimetableSessionDAO();
    private final AttendanceDAO       attendanceDAO = new AttendanceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        if (!user.isTeacher()) { resp.sendRedirect(req.getContextPath() + "/admin/dashboard"); return; }

        try {
            int sessionId = Integer.parseInt(req.getParameter("sessionId"));
            String dateParam = req.getParameter("date");

            TimetableSession ts = sessionDAO.getSessionById(sessionId);
            if (ts == null || ts.getTeacherId() != user.getId()) {
                resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
                return;
            }

            LocalDate selectedDate = (dateParam != null && !dateParam.isBlank())
                    ? LocalDate.parse(dateParam) : LocalDate.now().minusDays(1);

            if (selectedDate.isAfter(LocalDate.now())) {
                selectedDate = LocalDate.now();
            }

            List<Attendance> records = attendanceDAO.getAttendanceBySessionAndDate(
                    sessionId, Date.valueOf(selectedDate));

            req.setAttribute("session", ts);
            req.setAttribute("records", records);
            req.setAttribute("selectedDate", selectedDate.toString());
            req.setAttribute("maxDate", LocalDate.now().toString());

            req.getRequestDispatcher("/attendance-history.jsp").forward(req, resp);

        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            resp.sendRedirect(req.getContextPath() + "/teacher/dashboard");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not load attendance history.");
            req.getRequestDispatcher("/teacher-dashboard.jsp").forward(req, resp);
        }
    }
}