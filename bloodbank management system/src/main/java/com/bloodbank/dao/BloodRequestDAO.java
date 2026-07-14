package com.bloodbank.dao;

import com.bloodbank.db.DBConnection;
import com.bloodbank.model.BloodRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BloodRequestDAO {

    private static final String SELECT_ALL =
        "SELECT br.*, bg.group_name FROM blood_requests br " +
        "JOIN blood_groups bg ON br.blood_group_id = bg.id ORDER BY br.id DESC";

    private static final String SELECT_BY_STATUS =
        "SELECT br.*, bg.group_name FROM blood_requests br " +
        "JOIN blood_groups bg ON br.blood_group_id = bg.id WHERE br.status=? ORDER BY br.id DESC";

    private static final String INSERT =
        "INSERT INTO blood_requests (patient_name, blood_group_id, units_required, " +
        "hospital_name, contact_number, request_date, status) VALUES (?,?,?,?,?,?,?)";

    private static final String UPDATE_STATUS =
        "UPDATE blood_requests SET status=? WHERE id=?";

    private BloodRequest map(ResultSet rs) throws SQLException {
        BloodRequest r = new BloodRequest();
        r.setId(rs.getInt("id"));
        r.setPatientName(rs.getString("patient_name"));
        r.setBloodGroupId(rs.getInt("blood_group_id"));
        r.setBloodGroupName(rs.getString("group_name"));
        r.setUnitsRequired(rs.getInt("units_required"));
        r.setHospitalName(rs.getString("hospital_name"));
        r.setContactNumber(rs.getString("contact_number"));
        r.setRequestDate(rs.getDate("request_date"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }

    public List<BloodRequest> getAll() throws SQLException {
        List<BloodRequest> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<BloodRequest> getByStatus(String status) throws SQLException {
        List<BloodRequest> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BY_STATUS)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(BloodRequest r) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getPatientName());
            ps.setInt(2, r.getBloodGroupId());
            ps.setInt(3, r.getUnitsRequired());
            ps.setString(4, r.getHospitalName());
            ps.setString(5, r.getContactNumber());
            ps.setDate(6, r.getRequestDate());
            ps.setString(7, "Pending");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public BloodRequest getById(int id) throws SQLException {
        String sql = "SELECT br.*, bg.group_name FROM blood_requests br " +
                     "JOIN blood_groups bg ON br.blood_group_id = bg.id WHERE br.id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public int countPending() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT COUNT(*) FROM blood_requests WHERE status='Pending'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
