package com.smartattendance.dao;

import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RegistrationPeriodDAO {


    public static class RegistrationPeriod {
        private int     id;
        private String  academicYear;
        private String  semester;
        private Date    startDate;
        private Date    endDate;
        private boolean isActive;
        private Timestamp createdAt;

        public int       getId()           { return id; }
        public void      setId(int v)      { this.id = v; }

        public String    getAcademicYear()          { return academicYear; }
        public void      setAcademicYear(String v)  { this.academicYear = v; }

        public String    getSemester()              { return semester; }
        public void      setSemester(String v)      { this.semester = v; }

        public Date      getStartDate()             { return startDate; }
        public void      setStartDate(Date v)       { this.startDate = v; }

        public Date      getEndDate()               { return endDate; }
        public void      setEndDate(Date v)         { this.endDate = v; }

        public boolean   isActive()                 { return isActive; }
        public void      setActive(boolean v)       { this.isActive = v; }

        public Timestamp getCreatedAt()             { return createdAt; }
        public void      setCreatedAt(Timestamp v)  { this.createdAt = v; }

        public boolean isCurrentlyOpen() {
            if (!isActive) return false;
            LocalDate today = LocalDate.now();
            LocalDate start = startDate.toLocalDate();
            LocalDate end   = endDate.toLocalDate();
            return !today.isBefore(start) && !today.isAfter(end);
        }

        public String getLabel() {
            return academicYear + " — Semester " + semester;
        }

        /** Status label for display */
        public String getStatusLabel() {
            if (!isActive) return "CLOSED";
            if (isCurrentlyOpen()) return "OPEN";
            LocalDate today = LocalDate.now();
            if (today.isBefore(startDate.toLocalDate())) return "UPCOMING";
            return "EXPIRED";
        }
    }

    
    public RegistrationPeriod getCurrentOpenPeriod() throws SQLException {
        String sql = "SELECT * FROM registration_periods "
                   + "WHERE is_active = TRUE "
                   + "AND start_date <= CURDATE() "
                   + "AND end_date >= CURDATE() "
                   + "LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public RegistrationPeriod getNextUpcomingPeriod() throws SQLException {
        String sql = "SELECT * FROM registration_periods "
                   + "WHERE is_active = TRUE AND start_date > CURDATE() "
                   + "ORDER BY start_date ASC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public List<RegistrationPeriod> getAllPeriods() throws SQLException {
        String sql = "SELECT * FROM registration_periods ORDER BY academic_year DESC, semester DESC";
        List<RegistrationPeriod> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean createPeriod(String academicYear, String semester,
                                Date startDate, Date endDate) throws SQLException {
        String sql = "INSERT INTO registration_periods "
                   + "(academic_year, semester, start_date, end_date) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, academicYear);
            ps.setString(2, semester);
            ps.setDate  (3, startDate);
            ps.setDate  (4, endDate);
            return ps.executeUpdate() > 0;
        }
    }

    /** Admin can manually close a period early. */
    public boolean closePeriod(int id) throws SQLException {
        String sql = "UPDATE registration_periods SET is_active = FALSE WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletePeriod(int id) throws SQLException {
        String sql = "DELETE FROM registration_periods WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private RegistrationPeriod map(ResultSet rs) throws SQLException {
        RegistrationPeriod p = new RegistrationPeriod();
        p.setId          (rs.getInt      ("id"));
        p.setAcademicYear(rs.getString   ("academic_year"));
        p.setSemester    (rs.getString   ("semester"));
        p.setStartDate   (rs.getDate     ("start_date"));
        p.setEndDate     (rs.getDate     ("end_date"));
        p.setActive      (rs.getBoolean  ("is_active"));
        p.setCreatedAt   (rs.getTimestamp("created_at"));
        return p;
    }
}