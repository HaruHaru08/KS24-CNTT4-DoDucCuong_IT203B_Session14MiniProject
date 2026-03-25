package com.flashsale.dao;

import com.flashsale.entity.User;
import com.flashsale.util.DatabaseConnectionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private final Connection connection;

    public UserDAO() {
        this.connection = null;
    }

    public UserDAO(Connection connection) {
        this.connection = connection;
    }

    public int createUser(String username, String email) throws SQLException {
        String sql = "INSERT INTO Users (username, email) VALUES (?, ?)";
        if (connection != null) {
            return createUser(connection, sql, username, email);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return createUser(currentConnection, sql, username, email);
        }
    }

    public Integer findUserIdByUsername(String username) throws SQLException {
        String sql = "SELECT id FROM Users WHERE username = ?";
        if (connection != null) {
            return findUserIdByUsername(connection, sql, username);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return findUserIdByUsername(currentConnection, sql, username);
        }
    }

    public User getUserById(int id) throws SQLException {
        String sql = "SELECT id, username, email FROM Users WHERE id = ?";
        if (connection != null) {
            return getUserById(connection, sql, id);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return getUserById(currentConnection, sql, id);
        }
    }

    public int createUserIfAbsent(String username, String email) throws SQLException {
        Integer existingId = findUserIdByUsername(username);
        if (existingId != null) {
            return existingId;
        }
        return createUser(username, email);
    }

    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT id, username, email FROM Users ORDER BY id";
        if (connection != null) {
            return getAllUsers(connection, sql);
        }

        try (Connection currentConnection = DatabaseConnectionManager.getInstance().requireConnection()) {
            return getAllUsers(currentConnection, sql);
        }
    }

    private int createUser(Connection currentConnection, String sql, String username, String email) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, email);
            statement.executeUpdate();
            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        throw new SQLException("Khong tao duoc user.");
    }

    private Integer findUserIdByUsername(Connection currentConnection, String sql, String username) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
            }
        }
        return null;
    }

    private User getUserById(Connection currentConnection, String sql, int id) throws SQLException {
        try (PreparedStatement statement = currentConnection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(
                            resultSet.getInt("id"),
                            resultSet.getString("username"),
                            resultSet.getString("email")
                    );
                }
            }
        }
        return null;
    }

    private List<User> getAllUsers(Connection currentConnection, String sql) throws SQLException {
        List<User> users = new ArrayList<>();
        try (PreparedStatement statement = currentConnection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(new User(
                        resultSet.getInt("id"),
                        resultSet.getString("username"),
                        resultSet.getString("email")
                ));
            }
        }
        return users;
    }
}
