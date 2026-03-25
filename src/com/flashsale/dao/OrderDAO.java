package com.flashsale.dao;

import com.flashsale.util.DatabaseConnectionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OrderDAO {
    private final Connection connection;

    public OrderDAO() {
        this.connection = null;
    }

    public OrderDAO(Connection connection) {
        this.connection = connection;
    }

    public int createOrder(int userId, double totalAmount) throws SQLException {
        String sql = "INSERT INTO Orders (user_id, total_amount, status) VALUES (?, ?, ?)";
        if (connection != null) {
            return createOrder(connection, sql, userId, totalAmount);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return createOrder(currentConnection, sql, userId, totalAmount);
        }
    }

    public int countOrdersByProduct(int productId) throws SQLException {
        String sql = """
                SELECT COUNT(DISTINCT od.order_id) AS total_orders
                FROM Order_Details od
                WHERE od.product_id = ?
                """;
        if (connection != null) {
            return countOrdersByProduct(connection, sql, productId);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return countOrdersByProduct(currentConnection, sql, productId);
        }
    }

    private int createOrder(Connection currentConnection, String sql, int userId, double totalAmount) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setDouble(2, totalAmount);
            statement.setString(3, "CONFIRMED");
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Khong tao duoc order.");
    }

    private int countOrdersByProduct(Connection currentConnection, String sql, int productId) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("total_orders");
                }
            }
        }
        return 0;
    }
}
