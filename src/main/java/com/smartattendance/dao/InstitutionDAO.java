package com.smartattendance.dao;

import com.smartattendance.model.Institution;
import com.smartattendance.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstitutionDAO {

    public Institution getById(int id) throws SQLException {
        String sql = "SELECT * FROM institutions WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Institution getByName(String name) throws SQLException {
        String sql = "SELECT * FROM institutions WHERE name = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Institution create(Institution institution) throws SQLException {
        String sql = "INSERT INTO institutions (name, category) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, institution.getName());
            ps.setString(2, institution.getCategory().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    institution.setId(keys.getInt(1));
                    return institution;
                }
            }
        }
        return null;
    }

    public List<Institution> getAll() throws SQLException {
        String sql = "SELECT * FROM institutions ORDER BY name";
        List<Institution> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Institution map(ResultSet rs) throws SQLException {
        Institution inst = new Institution();
        inst.setId(rs.getInt("id"));
        inst.setName(rs.getString("name"));
        inst.setCategory(Institution.Category.valueOf(rs.getString("category")));
        inst.setCreatedAt(rs.getTimestamp("created_at"));
        return inst;
    }
}
