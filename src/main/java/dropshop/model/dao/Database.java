// this class is the connection to the sqlite database, it's what makes the data persistent
// (saving and loading the data was one of the things in the assignment)
// it opens dropshop.db (sqlite creates the file if it doesn't exist) and creates the tables
// if they're missing: users, suppliers, products, orders and order_lines
// the DAOs use its connection, and it's AutoCloseable so Main closes it with try-with-resources
package dropshop.model.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database implements AutoCloseable {
    private final Connection conn;

    public Database(String file) {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:" + file);
            createTables();
        } catch (SQLException e) {
            throw new DataAccessException("Could not open the database " + file, e);
        }
    }

    public Connection getConnection() {
        return conn;
    }

    private void createTables() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id            INTEGER PRIMARY KEY,
                    username      TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    email         TEXT,
                    address       TEXT,
                    role          TEXT NOT NULL
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS suppliers (
                    id              INTEGER PRIMARY KEY,
                    name            TEXT NOT NULL,
                    email           TEXT,
                    address         TEXT,
                    days_to_deliver INTEGER
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS products (
                    id          INTEGER PRIMARY KEY,
                    name        TEXT NOT NULL,
                    description TEXT,
                    category    TEXT,
                    cost        REAL,
                    price       REAL,
                    rating      REAL,
                    num_ratings INTEGER,
                    num_sales   INTEGER,
                    stock       INTEGER,
                    total_profit REAL
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS orders (
                    id               INTEGER PRIMARY KEY,
                    user_id          INTEGER NOT NULL REFERENCES users(id),
                    date             TEXT NOT NULL,
                    status           TEXT NOT NULL,
                    shipping_address TEXT
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS order_lines (
                    order_id     INTEGER NOT NULL REFERENCES orders(id),
                    product_id   INTEGER NOT NULL,
                    product_name TEXT NOT NULL,
                    quantity     INTEGER NOT NULL,
                    unit_price   REAL NOT NULL,
                    unit_cost    REAL NOT NULL
                )""");
        }
    }

    @Override
    public void close() {
        try {
            conn.close();
        } catch (SQLException ignored) { }
    }
}