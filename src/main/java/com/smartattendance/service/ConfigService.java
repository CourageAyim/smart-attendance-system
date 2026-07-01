package com.smartattendance.service;

import com.smartattendance.util.DBConnection;

import java.sql.*;

public class ConfigService {

    private static String  cachedSchoolType = null;
    private static String  cachedSchoolName = null;
    private static Boolean cachedConfigured = null;

    public static boolean isConfigured() {
        if (cachedConfigured == null) load();
        return cachedConfigured != null && cachedConfigured;
    }

    public static String getSchoolType() {
        if (cachedSchoolType == null) load();
        return cachedSchoolType;
    }

    public static String getSchoolName() {
        if (cachedSchoolName == null) load();
        return cachedSchoolName;
    }

    public static boolean isPrimary()    { return "PRIMARY".equals(getSchoolType()); }
    public static boolean isSecondary()  { return "SECONDARY".equals(getSchoolType()); }
    public static boolean isUniversity() { return "UNIVERSITY".equals(getSchoolType()); }
    public static boolean saveConfig(String schoolName, String schoolType) {
        String sql = "INSERT INTO system_config (school_name, school_type, configured) "
                   + "VALUES (?, ?, TRUE) "
                   + "ON DUPLICATE KEY UPDATE "
                   + "school_name=VALUES(school_name), "
                   + "school_type=VALUES(school_type), "
                   + "configured=TRUE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, schoolName);
            ps.setString(2, schoolType);
            ps.executeUpdate();
            clearCache();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void clearCache() {
        cachedSchoolType = null;
        cachedSchoolName = null;
        cachedConfigured = null;
    }

    private static synchronized void load() {
        String sql = "SELECT school_name, school_type, configured FROM system_config LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                cachedSchoolName = rs.getString("school_name");
                cachedSchoolType = rs.getString("school_type");
                cachedConfigured = rs.getBoolean("configured");
            } else {
                cachedConfigured = false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            cachedConfigured = false;
        }
    }
}