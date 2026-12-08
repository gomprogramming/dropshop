// reads and writes the users table
// it loads all the users at the start and saves the new ones
// we only save the hash of the password (never the real one) and the role is saved as text
// (ADMIN or CUSTOMER)
// like the other DAOs, all the SQL uses PreparedStatement
package dropshop.model.dao;

import dropshop.model.entities.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private final Connection conn;

    public UserDAO(Database db) {
        this.conn = db.getConnection();
    }

    public List<User> findAll() {
        String sql = "SELECT id, username, password_hash, email, address, role FROM users";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("email"),
                        rs.getString("address"),
                        User.Role.valueOf(rs.getString("role"))));
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load users", e);
        }
    }

    public void insert(User u) {
        String sql = "INSERT INTO users (id, username, password_hash, email, address, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, u.getId());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getAddress());
            ps.setString(6, u.getRole().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save user " + u.getUsername(), e);
        }
    }
}