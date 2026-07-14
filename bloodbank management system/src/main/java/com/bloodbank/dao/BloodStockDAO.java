package com.bloodbank.dao;

import com.bloodbank.db.DBConnection;
import com.bloodbank.model.BloodStock;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BloodStockDAO {

    private static final String SELECT_ALL =
        "SELECT bs.*, bg.group_name FROM blood_stock bs " +
        "JOIN blood_groups bg ON bs.blood_group_id = bg.id ORDER BY bg.id";

    private static final String UPDATE_STOCK =
        "UPDATE blood_stock SET units_available=? WHERE id=?";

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
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean updateUnits(int id, int units) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_STOCK)) {
            ps.setInt(1, units);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Adds delta units to a blood_group's stock (used after donation).
     */
    public boolean addUnits(int bloodGroupId, int delta) throws SQLException {
        String sql = "UPDATE blood_stock SET units_available = units_available + ? " +
                     "WHERE blood_group_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, bloodGroupId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Subtracts units from stock (used after request approval).
     * Returns false if insufficient stock.
     */
    public boolean subtractUnits(int bloodGroupId, int delta) throws SQLException {
        String check = "SELECT units_available FROM blood_stock WHERE blood_group_id=?";
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(check)) {
                ps.setInt(1, bloodGroupId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= delta) {
                        String upd = "UPDATE blood_stock SET units_available = units_available - ? " +
                                     "WHERE blood_group_id = ?";
                        try (PreparedStatement ups = c.prepareStatement(upd)) {
                            ups.setInt(1, delta);
                            ups.setInt(2, bloodGroupId);
                            return ups.executeUpdate() > 0;
                        }
                    }
                }
            }
        }
        return false;
    }
}
