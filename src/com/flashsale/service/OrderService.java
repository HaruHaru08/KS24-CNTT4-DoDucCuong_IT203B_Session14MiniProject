package com.flashsale.service;

import com.flashsale.dao.OrderDAO;
import com.flashsale.dao.OrderDetailDAO;
import com.flashsale.dao.ProductDAO;
import com.flashsale.entity.LockedProduct;
import com.flashsale.entity.OrderDetailRecord;
import com.flashsale.entity.OrderItem;
import com.flashsale.entity.OrderRequest;
import com.flashsale.entity.OrderResult;
import com.flashsale.util.DatabaseConnectionManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrderService {

    public OrderResult placeOrder(int userId, int productId, int quantity) {
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(productId, quantity));
        return placeOrder(new OrderRequest(userId, items));
    }

    public OrderResult placeOrder(OrderRequest request) {
        Connection connection = null;
        try {
            validateRequest(request);

            connection = DatabaseConnectionManager.getInstance().requireConnection();
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            ProductDAO productDAO = new ProductDAO(connection);
            OrderDAO orderDAO = new OrderDAO(connection);
            OrderDetailDAO orderDetailDAO = new OrderDetailDAO(connection);

            List<OrderItem> sortedItems = new ArrayList<>(request.getItems());
            sortedItems.sort(Comparator.comparingInt(OrderItem::getProductId));

            double totalAmount = 0;
            List<OrderDetailRecord> details = new ArrayList<>();

            for (OrderItem item : sortedItems) {
                LockedProduct product = productDAO.lockProductById(item.getProductId());
                if (product == null) {
                    throw new SQLException("Khong tim thay san pham ID: " + item.getProductId());
                }
                if (product.getQuantity() < item.getQuantity()) {
                    throw new SQLException("Het hang: " + product.getName());
                }
                if (!productDAO.decreaseStock(product.getId(), item.getQuantity())) {
                    throw new SQLException("Khong the cap nhat ton kho cho san pham ID: " + item.getProductId());
                }

                totalAmount += product.getPrice() * item.getQuantity();
                details.add(new OrderDetailRecord(product.getId(), item.getQuantity(), product.getPrice()));
            }

            int orderId = orderDAO.createOrder(request.getUserId(), totalAmount);
            orderDetailDAO.addOrderDetailsBatch(orderId, details);

            connection.commit();
            return new OrderResult(true, "Dat hang thanh cong.", orderId);
        } catch (Exception exception) {
            rollbackQuietly(connection);
            return new OrderResult(false, exception.getMessage(), null);
        } finally {
            resetConnection(connection);
        }
    }

    private void validateRequest(OrderRequest request) throws SQLException {
        if (request == null) {
            throw new SQLException("Yeu cau dat hang khong hop le.");
        }
        if (request.getItems().isEmpty()) {
            throw new SQLException("Don hang phai co it nhat 1 san pham.");
        }
        for (OrderItem item : request.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new SQLException("So luong mua phai lon hon 0.");
            }
        }
    }

    private void rollbackQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void resetConnection(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
        try {
            connection.close();
        } catch (SQLException ignored) {
        }
    }
}
