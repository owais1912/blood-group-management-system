package com.bloodbank.dao;

import com.bloodbank.db.DBConnection;
import com.bloodbank.model.Donor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonorDAO {

    private Donor map(ResultSet rs) throws SQLException {
        Donor d = new Donor();
        d.setId(rs.getInt("id"));
        d.setName(rs.getString("name"));
        d.setAge(rs.getInt("age"));
        d.setGender(rs.getString("gender"));
        d.setBloodGroupId(rs.getInt("blood_group_id"));
        d.setBloodGroupName(rs.getString("group_name"));
        d.setPhone(rs.getString("phone"));
        d.setEmail(rs.getString("email"));
        d.setAddress(rs.getString("address"));
        d.setLastDonationDate(rs.getDate("last_donation_date"));
        d.setCreatedAt(rs.getTimestamp("created_at"));
        return d;
    }

    public List<Donor> getAll() throws SQLException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT d.*, bg.group_name FROM donors d " +
                     "JOIN blood_groups bg ON d.blood_group_id = bg.id ORDER BY d.id DESC";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Donor> search(String query) throws SQLException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT d.*, bg.group_name FROM donors d " +
                     "JOIN blood_groups bg ON d.blood_group_id = bg.id " +
                     "WHERE d.name LIKE ? OR bg.group_name LIKE ? ORDER BY d.id DESC";
        String like = "%" + query + "%";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like); ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Donor d) throws SQLException {
        String sql = "INSERT INTO donors (name,age,gender,blood_group_id,phone,email,address,last_donation_date) " +
                     "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getName());
            ps.setInt(2, d.getAge());
            ps.setString(3, d.getGender());
            ps.setInt(4, d.getBloodGroupId());
            ps.setString(5, d.getPhone());
            ps.setString(6, d.getEmail());
            ps.setString(7, d.getAddress());
            ps.setDate(8, d.getLastDonationDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean update(Donor d) throws SQLException {
        String sql = "UPDATE donors SET name=?,age=?,gender=?,blood_group_id=?,phone=?,email=?,address=?," +
                     "last_donation_date=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getName()); ps.setInt(2, d.getAge()); ps.setString(3, d.getGender());
            ps.setInt(4, d.getBloodGroupId()); ps.setString(5, d.getPhone()); ps.setString(6, d.getEmail());
            ps.setString(7, d.getAddress()); ps.setDate(8, d.getLastDonationDate()); ps.setInt(9, d.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM donors WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int count() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM donors")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
