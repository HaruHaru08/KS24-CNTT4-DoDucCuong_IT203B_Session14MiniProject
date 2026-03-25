package com.flashsale.dao;

import com.flashsale.entity.LockedProduct;
import com.flashsale.entity.Product;
import com.flashsale.util.DatabaseConnectionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private final Connection connection;

    public ProductDAO() {
        this.connection = null;
    }

    public ProductDAO(Connection connection) {
        this.connection = connection;
    }

    public int createProduct(String name, String category, double price, int quantity, String description) throws SQLException {
        String sql = "INSERT INTO Products (name, category, price, quantity, description) VALUES (?, ?, ?, ?, ?)";
        if (connection != null) {
            return createProduct(connection, sql, name, category, price, quantity, description);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return createProduct(currentConnection, sql, name, category, price, quantity, description);
        }
    }

    public Integer findProductIdByName(String name) throws SQLException {
        String sql = "SELECT id FROM Products WHERE name = ?";
        if (connection != null) {
            return findProductIdByName(connection, sql, name);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return findProductIdByName(currentConnection, sql, name);
        }
    }

    public Product getProductById(int productId) throws SQLException {
        String sql = "SELECT id, name, category, price, quantity, description FROM Products WHERE id = ?";
        if (connection != null) {
            return getProductById(connection, sql, productId);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return getProductById(currentConnection, sql, productId);
        }
    }

    public LockedProduct lockProductById(int productId) throws SQLException {
        String sql = "SELECT id, name, category, price, quantity FROM Products WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new LockedProduct(
                            resultSet.getInt("id"),
                            resultSet.getString("name"),
                            resultSet.getString("category"),
                            resultSet.getDouble("price"),
                            resultSet.getInt("quantity")
                    );
                }
            }
        }
        return null;
    }

    public boolean decreaseStock(int productId, int quantity) throws SQLException {
        String sql = "UPDATE Products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            return statement.executeUpdate() == 1;
        }
    }

    public void updateProduct(Product product) throws SQLException {
        String sql = """
                UPDATE Products
                SET name = ?, category = ?, price = ?, quantity = ?, description = ?
                WHERE id = ?
                """;
        if (connection != null) {
            updateProduct(connection, sql, product);
            return;
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            updateProduct(currentConnection, sql, product);
        }
    }

    public void deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM Products WHERE id = ?";
        if (connection != null) {
            deleteProduct(connection, sql, productId);
            return;
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            deleteProduct(currentConnection, sql, productId);
        }
    }

    public int resetProductStock(int productId, int quantity) throws SQLException {
        String sql = "UPDATE Products SET quantity = ? WHERE id = ?";
        if (connection != null) {
            return resetProductStock(connection, sql, productId, quantity);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return resetProductStock(currentConnection, sql, productId, quantity);
        }
    }

    public int createProductIfAbsent(String name, String category, double price, int quantity, String description)
            throws SQLException {
        Integer productId = findProductIdByName(name);
        if (productId != null) {
            return productId;
        }
        return createProduct(name, category, price, quantity, description);
    }

    public List<Product> getAllProducts() throws SQLException {
        String sql = "SELECT id, name, category, price, quantity, description FROM Products ORDER BY id";
        if (connection != null) {
            return getAllProducts(connection, sql);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return getAllProducts(currentConnection, sql);
        }
    }

    private int createProduct(Connection currentConnection, String sql, String name, String category,
                              double price, int quantity, String description) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, category);
            statement.setDouble(3, price);
            statement.setInt(4, quantity);
            statement.setString(5, description);
            statement.executeUpdate();
            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        throw new SQLException("Khong tao duoc product.");
    }

    private Integer findProductIdByName(Connection currentConnection, String sql, String name) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
            }
        }
        return null;
    }

    private Product getProductById(Connection currentConnection, String sql, int productId) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Product(
                            resultSet.getInt("id"),
                            resultSet.getString("name"),
                            resultSet.getString("category"),
                            resultSet.getDouble("price"),
                            resultSet.getInt("quantity"),
                            resultSet.getString("description")
                    );
                }
            }
        }
        return null;
    }

    private void updateProduct(Connection currentConnection, String sql, Product product) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getCategory());
            statement.setDouble(3, product.getPrice());
            statement.setInt(4, product.getQuantity());
            statement.setString(5, product.getDescription());
            statement.setInt(6, product.getId());
            statement.executeUpdate();
        }
    }

    private void deleteProduct(Connection currentConnection, String sql, int productId) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.executeUpdate();
        }
    }

    private int resetProductStock(Connection currentConnection, String sql, int productId, int quantity)
            throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            return statement.executeUpdate();
        }
    }

    private List<Product> getAllProducts(Connection currentConnection, String sql) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (PreparedStatement statement = currentConnection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(new Product(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getString("category"),
                        resultSet.getDouble("price"),
                        resultSet.getInt("quantity"),
                        resultSet.getString("description")
                ));
            }
        }
        return products;
    }
}
