// reads and writes the suppliers table
// it loads all the suppliers at the start and saves the new ones
// SQL only in the DAOs and always with PreparedStatement, never concatenating strings
package dropshop.model.dao;

import dropshop.model.entities.Supplier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {
    private final Connection conn;

    public SupplierDAO(Database db) {
        this.conn = db.getConnection();
    }

    public List<Supplier> findAll() {
        String sql = "SELECT id, name, email, address, days_to_deliver FROM suppliers";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Supplier> suppliers = new ArrayList<>();
            while (rs.next()) {
                suppliers.add(new Supplier(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getInt("days_to_deliver")));
            }
            return suppliers;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load suppliers", e);
        }
    }

    public void insert(Supplier s) {
        String sql = "INSERT INTO suppliers (id, name, email, address, days_to_deliver) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getAddress());
            ps.setInt(5, s.getDaysToDeliver());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save supplier " + s.getName(), e);
        }
    }
}