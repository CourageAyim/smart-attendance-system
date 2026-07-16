package com.smartattendance.dao;

import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RiskPredictionDAO {

    public static class RiskPrediction {
        private int    studentId;
        private int    offeringId;
        private String studentName;
        private String subjectName;
        private String riskLevel;
        private float  absenceRate;
        private int    consecutiveAbsences;
        private String smsTone;
        private Timestamp predictedAt;

        public int       getStudentId()             { return studentId; }
        public void      setStudentId(int v)        { this.studentId = v; }
        public int       getOfferingId()            { return offeringId; }
        public void      setOfferingId(int v)       { this.offeringId = v; }
        public String    getStudentName()           { return studentName; }
        public void      setStudentName(String v)   { this.studentName = v; }
        public String    getSubjectName()           { return subjectName; }
        public void      setSubjectName(String v)   { this.subjectName = v; }
        public String    getRiskLevel()             { return riskLevel; }
        public void      setRiskLevel(String v)     { this.riskLevel = v; }
        public float     getAbsenceRate()           { return absenceRate; }
        public void      setAbsenceRate(float v)    { this.absenceRate = v; }
        public int       getConsecutiveAbsences()   { return consecutiveAbsences; }
        public void      setConsecutiveAbsences(int v){ this.consecutiveAbsences = v; }
        public String    getSmsTone()               { return smsTone; }
        public void      setSmsTone(String v)       { this.smsTone = v; }
        public Timestamp getPredictedAt()           { return predictedAt; }
        public void      setPredictedAt(Timestamp v){ this.predictedAt = v; }

        public String getAbsencePct() {
            return Math.round(absenceRate * 100) + "%";
        }

        public String getRiskBadge() {
            switch (riskLevel) {
                case "CRITICAL": return "badge-absent";
                case "HIGH":     return "badge-absent";
                case "MEDIUM":   return "badge-late";
                case "LOW":      return "badge-present";
                default:         return "badge-present";
            }
        }
    }

    public List<RiskPrediction> getAllPredictions() throws SQLException {
        String sql = "SELECT rp.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name "
                   + "FROM risk_predictions rp "
                   + "JOIN students s ON rp.student_id = s.id "
                   + "JOIN subject_offerings o ON rp.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "ORDER BY FIELD(rp.risk_level,'CRITICAL','HIGH','MEDIUM','LOW'), "
                   + "s.full_name";
        List<RiskPrediction> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<RiskPrediction> getAtRiskPredictions() throws SQLException {
        String sql = "SELECT rp.*, s.full_name AS student_name, "
                   + "sub.name AS subject_name "
                   + "FROM risk_predictions rp "
                   + "JOIN students s ON rp.student_id = s.id "
                   + "JOIN subject_offerings o ON rp.offering_id = o.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "WHERE rp.risk_level IN ('HIGH','CRITICAL') "
                   + "ORDER BY FIELD(rp.risk_level,'CRITICAL','HIGH'), s.full_name";
        List<RiskPrediction> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    
    public String getSmsTone(int studentId, int offeringId) throws SQLException {
        String sql = "SELECT sms_tone FROM risk_predictions "
                   + "WHERE student_id = ? AND offering_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, offeringId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("sms_tone");
            }
        }
        return "NORMAL";
    }

    public Timestamp getLastPredictionTime() throws SQLException {
        String sql = "SELECT MAX(predicted_at) FROM risk_predictions";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getTimestamp(1);
        }
        return null;
    }

    public int countAtRisk() throws SQLException {
        String sql = "SELECT COUNT(DISTINCT student_id) FROM risk_predictions "
                   + "WHERE risk_level IN ('HIGH','CRITICAL')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<RiskPrediction> getAtRiskPredictionsByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT rp.*, s.full_name AS student_name, sub.name AS subject_name "
                   + "FROM risk_predictions rp "
                   + "JOIN subject_offerings o ON rp.offering_id = o.id "
                   + "JOIN students s ON rp.student_id = s.id "
                   + "JOIN subjects sub ON o.subject_id = sub.id "
                   + "WHERE o.institution_id = ? "
                   + "AND rp.risk_level IN ('HIGH','CRITICAL') "
                   + "ORDER BY FIELD(rp.risk_level,'CRITICAL','HIGH'), s.full_name";
        List<RiskPrediction> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int countAtRiskByInstitution(int institutionId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT rp.student_id) FROM risk_predictions rp "
                   + "JOIN subject_offerings o ON rp.offering_id = o.id "
                   + "WHERE o.institution_id = ? "
                   + "AND rp.risk_level IN ('HIGH','CRITICAL')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, institutionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private RiskPrediction map(ResultSet rs) throws SQLException {
        RiskPrediction r = new RiskPrediction();
        r.setStudentId          (rs.getInt      ("student_id"));
        r.setOfferingId         (rs.getInt      ("offering_id"));
        r.setStudentName        (rs.getString   ("student_name"));
        r.setSubjectName        (rs.getString   ("subject_name"));
        r.setRiskLevel          (rs.getString   ("risk_level"));
        r.setAbsenceRate        (rs.getFloat    ("absence_rate"));
        r.setConsecutiveAbsences(rs.getInt      ("consecutive_absences"));
        r.setSmsTone            (rs.getString   ("sms_tone"));
        r.setPredictedAt        (rs.getTimestamp("predicted_at"));
        return r;
    }
}