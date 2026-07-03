package com.smartattendance.servlet;

import com.smartattendance.dao.AnomalyDAO;
import com.smartattendance.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;

@WebServlet("/admin/ml")
public class AdminMLServlet extends HttpServlet {

    private final AnomalyDAO anomalyDAO = new AnomalyDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User admin = requireAdmin(req, resp);
        if (admin == null) return;

        String action = req.getParameter("action");

        try {
            if ("runML".equals(action)) {
                String enginePath = getServletContext().getRealPath("/")
                        + "../../ml_engine.py";

                java.io.File engineFile = new java.io.File(enginePath);
                if (!engineFile.exists()) {
                    engineFile = new java.io.File("ml_engine.py");
                }

                ProcessBuilder pb = new ProcessBuilder("python3", engineFile.getAbsolutePath());
                pb.environment().put("DB_PASSWORD",
                    System.getenv("DB_PASSWORD") != null
                        ? System.getenv("DB_PASSWORD") : "SmartAttendance");
                pb.redirectErrorStream(true);
                pb.directory(engineFile.getParentFile());

                Process process = pb.start();

                // Read output
                InputStream is = process.getInputStream();
                String output = new String(is.readAllBytes());

                int exitCode;
                try {
                    exitCode = process.waitFor();
                } catch (InterruptedException e) {
                    exitCode = -1;
                }

                if (exitCode == 0) {
                    req.getSession().setAttribute("flashMessage",
                        "ML analysis completed successfully. Predictions updated.");
                } else {
                    req.getSession().setAttribute("flashMessage",
                        "ML engine encountered an error. Check server logs. Output: "
                        + output.substring(0, Math.min(output.length(), 200)));
                }

            } else if ("approve".equals(action)) {
                int id = Integer.parseInt(req.getParameter("flagId"));
                anomalyDAO.approve(id);
                req.getSession().setAttribute("flashMessage",
                    "Anomaly approved — SMS digest will send normally for this session.");

            } else if ("suppress".equals(action)) {
                int id = Integer.parseInt(req.getParameter("flagId"));
                anomalyDAO.suppress(id);
                req.getSession().setAttribute("flashMessage",
                    "Anomaly suppressed — SMS digest will NOT send for this session.");
            }

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("flashMessage", "Invalid request.");
        } catch (SQLException e) {
            e.printStackTrace();
            req.getSession().setAttribute("flashMessage",
                "Database error: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }

    private User requireAdmin(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) { resp.sendRedirect(req.getContextPath() + "/login"); return null; }
        if (!user.isAdmin()) { resp.sendRedirect(req.getContextPath() + "/teacher/dashboard"); return null; }
        return user;
    }
}