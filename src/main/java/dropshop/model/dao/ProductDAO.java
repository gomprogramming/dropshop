// reads and writes the products table
// it loads all the products when the app starts, saves new ones and saves their changes
// (price, stock, units sold, profit and rating)
// same as the other DAOs: the SQL is only here and always with PreparedStatement
package dropshop.model.dao;

import dropshop.model.entities.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private final Connection conn;

    public ProductDAO(Database db) {
        this.conn = db.getConnection();
    }

    public List<Product> findAll() {
        String sql = "SELECT id, name, description, category, cost, price, rating, total_profit, "
                + "num_ratings, num_sales, stock FROM products ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("category"),
                        rs.getDouble("cost"),
                        rs.getDouble("price"),
                        rs.getDouble("rating"),
                        rs.getDouble("total_profit"),
                        rs.getInt("num_ratings"),
                        rs.getInt("num_sales"),
                        rs.getInt("stock")));
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load products", e);
        }
    }

    public void insert(Product p) {
        String sql = "INSERT INTO products (id, name, description, category, cost, price, rating, "
                + "num_ratings, num_sales, stock, total_profit) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setString(4, p.getCategory());
            ps.setDouble(5, p.getCostproduction());
            ps.setDouble(6, p.getCostsale());
            ps.setDouble(7, p.getRating());
            ps.setInt(8, p.getRatingCount());
            ps.setInt(9, p.getNumsales());
            ps.setInt(10, p.getStock());
            ps.setDouble(11, p.getTotalProfit());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save product " + p.getName(), e);
        }
    }

    public void update(Product p) {
        String sql = "UPDATE products SET price = ?, rating = ?, num_ratings = ?, num_sales = ?, "
                + "stock = ?, total_profit = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, p.getCostsale());
            ps.setDouble(2, p.getRating());
            ps.setInt(3, p.getRatingCount());
            ps.setInt(4, p.getNumsales());
            ps.setInt(5, p.getStock());
            ps.setDouble(6, p.getTotalProfit());
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update product " + p.getName(), e);
        }
    }
}
