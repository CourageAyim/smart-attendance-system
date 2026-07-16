package com.smartattendance.service;

import com.smartattendance.dao.AttendanceDAO;
import com.smartattendance.dao.InstitutionDAO;
import com.smartattendance.dao.StudentDAO;
import com.smartattendance.model.Attendance;
import com.smartattendance.model.Institution;
import com.smartattendance.model.Student;
import com.smartattendance.util.DBConnection;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SmsService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AttendanceDAO attendanceDAO   = new AttendanceDAO();
    private final StudentDAO    studentDAO      = new StudentDAO();
    private final InstitutionDAO institutionDAO = new InstitutionDAO();

    private static boolean twilioInitialized = false;

    /** Initializes the Twilio SDK once, using credentials from environment variables. */
    private static synchronized void initTwilio() {
        if (twilioInitialized) return;
        String sid   = System.getenv("TWILIO_ACCOUNT_SID");
        String token = System.getenv("TWILIO_AUTH_TOKEN");
        if (sid == null || token == null || sid.isBlank() || token.isBlank()) {
            throw new IllegalStateException(
                "Twilio credentials not set. Please set TWILIO_ACCOUNT_SID and "
              + "TWILIO_AUTH_TOKEN as environment variables.");
        }
        Twilio.init(sid, token);
        twilioInitialized = true;
    }

    
    public int sendTodaysDigests() throws SQLException {
        List<Integer> studentIds = attendanceDAO.getStudentIdsWithIssuesToday();
        int sentCount = 0;
        for (int studentId : studentIds) {
            if (sendDigestForStudent(studentId, LocalDate.now())) {
                sentCount++;
            }
        }
        return sentCount;
    }

    public int sendTodaysDigestsForInstitution(int institutionId) throws SQLException {
        List<Integer> studentIds = attendanceDAO.getStudentIdsWithIssuesTodayByInstitution(institutionId);
        int sentCount = 0;
        for (int studentId : studentIds) {
            if (sendDigestForStudent(studentId, LocalDate.now())) {
                sentCount++;
            }
        }
        return sentCount;
    }

   
    public boolean sendDigestForStudent(int studentId, LocalDate date) throws SQLException {
        Date sqlDate = Date.valueOf(date);

        if (alreadySentToday(studentId, sqlDate)) {
            return false; 
        }

        List<Attendance> records = attendanceDAO.getAttendanceByStudentAndDate(studentId, sqlDate);
        if (records.isEmpty()) return false;

        List<String> absentSubjects = records.stream()
                .filter(a -> a.getStatus() == Attendance.Status.ABSENT)
                .map(Attendance::getSubjectName)
                .collect(Collectors.toList());

        List<String> lateSubjects = records.stream()
                .filter(a -> a.getStatus() == Attendance.Status.LATE)
                .map(Attendance::getSubjectName)
                .collect(Collectors.toList());

        if (absentSubjects.isEmpty() && lateSubjects.isEmpty()) {
            return false;
        }

        Student student = studentDAO.getStudentById(studentId);
        if (student == null) return false;

        int institutionId = studentDAO.getInstitutionIdByStudentId(studentId);
        Institution institution = institutionDAO.getById(institutionId);
        String schoolType = institution != null ? institution.getCategory().name() : "PRIMARY";
        String message = buildDigestMessage(student.getFullName(), date, absentSubjects, lateSubjects, schoolType);

        boolean sent = sendSms(student.getParentPhone(), message);
        logToDatabase(studentId, institutionId, student.getParentPhone(), message,
                sent ? "SENT" : "FAILED");
        return sent;
    }

   private String buildDigestMessage(String studentName, LocalDate date,
                                      List<String> absent, List<String> late,
                                      String schoolType) {
        String dateStr = date.format(DATE_FMT);

        if ("PRIMARY".equals(schoolType)) {
            return String.format(
                "SCHOOL ALERT: %s was absent from school today, %s. "
              + "Reply via USSD *123# to acknowledge or explain.",
                studentName, dateStr);

        } else if ("UNIVERSITY".equals(schoolType)) {
            StringBuilder sb = new StringBuilder();
            sb.append("UNIVERSITY ALERT: ").append(studentName)
              .append(" — ").append(dateStr).append(". ");
            if (!absent.isEmpty()) {
                sb.append("Missed session(s): ").append(String.join(", ", absent)).append(". ");
            }
            if (!late.isEmpty()) {
                sb.append("Late to: ").append(String.join(", ", late)).append(". ");
            }
            sb.append("Contact the faculty office for more information.");
            return sb.toString();

        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("SCHOOL ALERT: Attendance summary for ")
              .append(studentName).append(", ").append(dateStr).append(" — ");
            if (!absent.isEmpty()) {
                sb.append("Absent: ").append(String.join(", ", absent)).append(". ");
            }
            if (!late.isEmpty()) {
                sb.append("Late: ").append(String.join(", ", late)).append(". ");
            }
            sb.append("Reply via USSD *123# to acknowledge or explain.");
            return sb.toString();
        }
    }

    private boolean alreadySentToday(int studentId, Date date) throws SQLException {
        String sql = "SELECT 1 FROM sms_log WHERE student_id = ? AND DATE(sent_at) = ? AND status = 'SENT'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt (1, studentId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }


    public List<SmsLogRow> getRecentLogs(int limit) throws SQLException {
        String sql = "SELECT l.*, s.full_name AS student_name "
                   + "FROM sms_log l JOIN students s ON l.student_id = s.id "
                   + "ORDER BY l.sent_at DESC LIMIT ?";
        List<SmsLogRow> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SmsLogRow(
                        rs.getInt("id"), rs.getString("student_name"),
                        rs.getString("parent_phone"), rs.getString("message"),
                        rs.getString("status"), rs.getTimestamp("sent_at")
                    ));
                }
            }
        }
        return list;
    }

    public List<SmsLogRow> getRecentLogsByInstitution(int institutionId, int limit) throws SQLException {
        String sql = "SELECT l.*, s.full_name AS student_name "
                   + "FROM sms_log l "
                   + "JOIN students s ON l.student_id = s.id "
                   + "WHERE l.institution_id = ? "
                   + "ORDER BY l.sent_at DESC LIMIT ?";
        List<SmsLogRow> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SmsLogRow(
                        rs.getInt("id"), rs.getString("student_name"),
                        rs.getString("parent_phone"), rs.getString("message"),
                        rs.getString("status"), rs.getTimestamp("sent_at")
                    ));
                }
            }
        }
        return list;
    }

    public int countSmsSentToday() throws SQLException {
        String sql = "SELECT COUNT(*) FROM sms_log WHERE DATE(sent_at) = CURDATE() AND status = 'SENT'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countSmsSentTodayByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sms_log WHERE DATE(sent_at) = CURDATE() AND status = 'SENT' AND institution_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public static class SmsLogRow {
        private final int id;
        private final String studentName, parentPhone, message, status;
        private final Timestamp sentAt;

        public SmsLogRow(int id, String studentName, String parentPhone,
                         String message, String status, Timestamp sentAt) {
            this.id = id; this.studentName = studentName; this.parentPhone = parentPhone;
            this.message = message; this.status = status; this.sentAt = sentAt;
        }

        public int       getId()          { return id; }
        public String    getStudentName() { return studentName; }
        public String    getParentPhone() { return parentPhone; }
        public String    getMessage()     { return message; }
        public String    getStatus()      { return status; }
        public Timestamp getSentAt()      { return sentAt; }
    }


    private boolean sendSms(String to, String body) {
        try {
            initTwilio();
            String fromNumber = System.getenv("TWILIO_PHONE_NUMBER");
            if (fromNumber == null || fromNumber.isBlank()) {
                throw new IllegalStateException("TWILIO_PHONE_NUMBER not set.");
            }

            Message message = Message.creator(
                    new PhoneNumber(to),
                    new PhoneNumber(fromNumber),
                    body
            ).create();

            System.out.println("[SMS SENT] SID=" + message.getSid() + " to=" + to);
            return true;
        } catch (Exception e) {
            System.err.println("[SMS FAILED] to=" + to + " error=" + e.getMessage());
            return false;
        }
    }

    private void logToDatabase(int studentId, int institutionId, String phone, String message, String status) {
        String sql = "INSERT INTO sms_log (student_id, institution_id, parent_phone, message, status) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, studentId);
            ps.setInt   (2, institutionId);
            ps.setString(3, phone);
            ps.setString(4, message);
            ps.setString(5, status);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
