package com.bloodbank.dao;

import com.bloodbank.db.DBConnection;
import com.bloodbank.model.BloodStock;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BloodStockDAO {

    private BloodStock map(ResultSet rs) throws SQLException {
        BloodStock s = new BloodStock();
        s.setId(rs.getInt("id"));
        s.setBloodGroupId(rs.getInt("blood_group_id"));
        s.setBloodGroupName(rs.getString("group_name"));
        s.setUnitsAvailable(rs.getInt("units_available"));
        s.setLastUpdated(rs.getTimestamp("last_updated"));
        return s;
    }

    public List<BloodStock> getAll() throws SQLException {
        List<BloodStock> list = new ArrayList<>();
        String sql = "SELECT bs.*, bg.group_name FROM blood_stock bs " +
                     "JOIN blood_groups bg ON bs.blood_group_id = bg.id ORDER BY bg.id";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean updateUnits(int id, int units) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE blood_stock SET units_available=? WHERE id=?")) {
            ps.setInt(1, units); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean addUnits(int bloodGroupId, int delta) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE blood_stock SET units_available = units_available + ? WHERE blood_group_id=?")) {
            ps.setInt(1, delta); ps.setInt(2, bloodGroupId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean subtractUnits(int bloodGroupId, int delta) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT units_available FROM blood_stock WHERE blood_group_id=?")) {
                ps.setInt(1, bloodGroupId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= delta) {
                        try (PreparedStatement upd = c.prepareStatement(
                                "UPDATE blood_stock SET units_available = units_available - ? WHERE blood_group_id=?")) {
                            upd.setInt(1, delta); upd.setInt(2, bloodGroupId);
                            return upd.executeUpdate() > 0;
                        }
                    }
                }
            }
        }
        return false;
    }
}
