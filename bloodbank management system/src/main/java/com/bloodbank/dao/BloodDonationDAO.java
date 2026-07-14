package com.bloodbank.dao;

import com.bloodbank.db.DBConnection;
import com.bloodbank.model.BloodDonation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BloodDonationDAO {

    private static final String SELECT_ALL =
        "SELECT bd.*, d.name AS donor_name, bg.group_name FROM blood_donations bd " +
        "JOIN donors d ON bd.donor_id = d.id " +
        "JOIN blood_groups bg ON bd.blood_group_id = bg.id ORDER BY bd.id DESC";

    private static final String INSERT =
        "INSERT INTO blood_donations (donor_id, blood_group_id, units_donated, donation_date) " +
        "VALUES (?, ?, ?, ?)";

    private BloodDonation map(ResultSet rs) throws SQLException {
        BloodDonation bd = new BloodDonation();
        bd.setId(rs.getInt("id"));
        bd.setDonorId(rs.getInt("donor_id"));
        bd.setDonorName(rs.getString("donor_name"));
        bd.setBloodGroupId(rs.getInt("blood_group_id"));
        bd.setBloodGroupName(rs.getString("group_name"));
        bd.setUnitsDonated(rs.getInt("units_donated"));
        bd.setDonationDate(rs.getDate("donation_date"));
        bd.setCreatedAt(rs.getTimestamp("created_at"));
        return bd;
    }

    public List<BloodDonation> getAll() throws SQLException {
        List<BloodDonation> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public int insert(BloodDonation d) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getDonorId());
            ps.setInt(2, d.getBloodGroupId());
            ps.setInt(3, d.getUnitsDonated());
            ps.setDate(4, d.getDonationDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public int countTotal() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM blood_donations")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}
