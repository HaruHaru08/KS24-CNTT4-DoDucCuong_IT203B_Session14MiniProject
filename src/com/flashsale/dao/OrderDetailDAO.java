package com.flashsale.dao;

import com.flashsale.entity.OrderDetailRecord;
import com.flashsale.util.DatabaseConnectionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class OrderDetailDAO {
    private final Connection connection;

    public OrderDetailDAO() {
        this.connection = null;
    }

    public OrderDetailDAO(Connection connection) {
        this.connection = connection;
    }

    public void addOrderDetailsBatch(int orderId, List<OrderDetailRecord> details) throws SQLException {
        String sql = "INSERT INTO Order_Details (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        if (connection != null) {
            addOrderDetailsBatch(connection, sql, orderId, details);
            return;
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            addOrderDetailsBatch(currentConnection, sql, orderId, details);
        }
    }

    private void addOrderDetailsBatch(Connection currentConnection, String sql, int orderId, List<OrderDetailRecord> details)
            throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            for (OrderDetailRecord detail : details) {
                statement.setInt(1, orderId);
                statement.setInt(2, detail.getProductId());
                statement.setInt(3, detail.getQuantity());
                statement.setDouble(4, detail.getUnitPrice());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }
}
