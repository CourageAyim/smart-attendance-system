package com.smartattendance.dao;

import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnomalyDAO {

    public static class AnomalyFlag {
        private int       id;
        private int       offeringId;
        private String    subjectName;
        private Date      flagDate;
        private float     absenceRate;
        private boolean   flagged;
        private boolean   smsSupressed;
        private boolean   adminReviewed;
        private Timestamp flaggedAt;

        public int       getId()                  { return id; }
        public void      setId(int v)             { this.id = v; }
        public int       getOfferingId()          { return offeringId; }
        public void      setOfferingId(int v)     { this.offeringId = v; }
        public String    getSubjectName()         { return subjectName; }
        public void      setSubjectName(String v) { this.subjectName = v; }
        public Date      getFlagDate()            { return flagDate; }
        public void      setFlagDate(Date v)      { this.flagDate = v; }
        public float     getAbsenceRate()         { return absenceRate; }
        public void      setAbsenceRate(float v)  { this.absenceRate = v; }
        public boolean   isFlagged()              { return flagged; }
        public void      setFlagged(boolean v)    { this.flagged = v; }
        public boolean   isSmsSupressed()         { return smsSupressed; }
        public void      setSmsSupressed(boolean v){ this.smsSupressed = v; }
        public boolean   isAdminReviewed()        { return adminReviewed; }
        public void      setAdminReviewed(boolean v){ this.adminReviewed = v; }
        public Timestamp getFlaggedAt()           { return flaggedAt; }
        public void      setFlaggedAt(Timestamp v){ this.flaggedAt = v; }

        public String getAbsencePct() {
            return Math.round(absenceRate * 100) + "%";
        }
    }

    public List<AnomalyFlag> getPendingFlags() throws SQLException {
        String sql = "SELECT af.*, sub.name AS subject_name "
                   + "FROM anomaly_flags af "
                   + "JOIN subject_offerings o ON af.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "WHERE af.admin_reviewed = FALSE "
                   + "ORDER BY af.flag_date DESC";
        List<AnomalyFlag> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<AnomalyFlag> getAllFlags() throws SQLException {
        String sql = "SELECT af.*, sub.name AS subject_name "
                   + "FROM anomaly_flags af "
                   + "JOIN subject_offerings o ON af.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "ORDER BY af.flag_date DESC";
        List<AnomalyFlag> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean approve(int id) throws SQLException {
        String sql = "UPDATE anomaly_flags SET admin_reviewed=TRUE, "
                   + "sms_suppressed=FALSE WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean suppress(int id) throws SQLException {
        String sql = "UPDATE anomaly_flags SET admin_reviewed=TRUE, "
                   + "sms_suppressed=TRUE WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }


    public boolean isSuppressed(int offeringId, Date date) throws SQLException {
        String sql = "SELECT sms_suppressed FROM anomaly_flags "
                   + "WHERE offering_id=? AND flag_date=? AND sms_suppressed=TRUE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt (1, offeringId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int countPendingFlags() throws SQLException {
        String sql = "SELECT COUNT(*) FROM anomaly_flags WHERE admin_reviewed=FALSE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countPendingFlagsByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anomaly_flags af "
                   + "JOIN subject_offerings o ON af.offering_id = o.id "
                   + "WHERE af.admin_reviewed=FALSE AND o.institution_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<AnomalyFlag> getPendingFlagsByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT af.*, sub.name AS subject_name "
                   + "FROM anomaly_flags af "
                   + "JOIN subject_offerings o ON af.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "WHERE af.admin_reviewed = FALSE AND o.institution_id = ? "
                   + "ORDER BY af.flag_date DESC";
        List<AnomalyFlag> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private AnomalyFlag map(ResultSet rs) throws SQLException {
        AnomalyFlag f = new AnomalyFlag();
        f.setId           (rs.getInt      ("id"));
        f.setOfferingId   (rs.getInt      ("offering_id"));
        f.setSubjectName  (rs.getString   ("subject_name"));
        f.setFlagDate     (rs.getDate     ("flag_date"));
        f.setAbsenceRate  (rs.getFloat    ("absence_rate"));
        f.setFlagged      (rs.getBoolean  ("flagged"));
        f.setSmsSupressed (rs.getBoolean  ("sms_suppressed"));
        f.setAdminReviewed(rs.getBoolean  ("admin_reviewed"));
        f.setFlaggedAt    (rs.getTimestamp("flagged_at"));
        return f;
    }
}