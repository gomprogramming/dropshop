// this part reads and writes the orders and order_lines tables
// it loads all the orders with their lines, saves new orders and updates their status
// an order and its lines are saved in one transaction, so either everything is saved or nothing
// only the DAOs have SQL in the whole project, and we always use PreparedStatement with ?
// instead of concatenating strings, to avoid sql injection
package dropshop.model.dao;

import dropshop.model.entities.Order;
import dropshop.model.entities.OrderLine;
import dropshop.model.entities.OrderStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {
    private final Connection conn;

    public OrderDAO(Database db) {
        this.conn = db.getConnection();
    }

    public List<Order> findAll() {
        Map<Integer, List<OrderLine>> linesByOrder = new HashMap<>();
        String linesSql = "SELECT order_id, product_id, product_name, quantity, unit_price, unit_cost "
                + "FROM order_lines ORDER BY rowid";
        String ordersSql = "SELECT id, user_id, date, status, shipping_address FROM orders ORDER BY id";
        try (PreparedStatement psLines = conn.prepareStatement(linesSql);
             ResultSet rs = psLines.executeQuery()) {
            while (rs.next()) {
                linesByOrder.computeIfAbsent(rs.getInt("order_id"), k -> new ArrayList<>())
                        .add(new OrderLine(
                                rs.getInt("product_id"),
                                rs.getInt("quantity"),
                                rs.getString("product_name"),
                                rs.getDouble("unit_price"),
                                rs.getDouble("unit_cost")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load order lines", e);
        }

        try (PreparedStatement ps = conn.prepareStatement(ordersSql);
             ResultSet rs = ps.executeQuery()) {
            List<Order> orders = new ArrayList<>();
            while (rs.next()) {
                int id = rs.getInt("id");
                orders.add(new Order(
                        id,
                        rs.getInt("user_id"),
                        LocalDateTime.parse(rs.getString("date")),
                        OrderStatus.valueOf(rs.getString("status")),
                        linesByOrder.getOrDefault(id, List.of()),
                        rs.getString("shipping_address")));
            }
            return orders;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load orders", e);
        }
    }

    public void insert(Order o) {
        String orderSql = "INSERT INTO orders (id, user_id, date, status, shipping_address) VALUES (?, ?, ?, ?, ?)";
        String lineSql = "INSERT INTO order_lines (order_id, product_id, product_name, quantity, unit_price, unit_cost) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement psOrder = conn.prepareStatement(orderSql);
                 PreparedStatement psLine = conn.prepareStatement(lineSql)) {
                psOrder.setInt(1, o.getId());
                psOrder.setInt(2, o.getUserId());
                psOrder.setString(3, o.getDate().toString());
                psOrder.setString(4, o.getStatus().name());
                psOrder.setString(5, o.getShippingAddress());
                psOrder.executeUpdate();

                for (OrderLine l : o.getOrderLines()) {
                    psLine.setInt(1, o.getId());
                    psLine.setInt(2, l.getProductId());
                    psLine.setString(3, l.getProductName());
                    psLine.setInt(4, l.getQuantity());
                    psLine.setDouble(5, l.getProductPrice());
                    psLine.setDouble(6, l.getProductCost());
                    psLine.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save order #" + o.getId(), e);
        }
    }

    public void updateStatus(Order o) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, o.getStatus().name());
            ps.setInt(2, o.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update order #" + o.getId(), e);
        }
    }
}
