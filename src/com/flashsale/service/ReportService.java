package com.flashsale.service;

import com.flashsale.entity.BuyerSummary;
import com.flashsale.entity.CategoryRevenue;
import com.flashsale.util.DatabaseConnectionManager;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportService {
    public List<BuyerSummary> getTopBuyers() throws SQLException {
        String sql = "{CALL SP_GetTopBuyers()}";
        List<BuyerSummary> buyers = new ArrayList<>();

        try (Connection connection = DatabaseConnectionManager.getInstance().requireConnection();
             CallableStatement statement = connection.prepareCall(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                buyers.add(new BuyerSummary(
                        resultSet.getString("username"),
                        resultSet.getInt("total_items"),
                        resultSet.getDouble("total_spent")
                ));
            }
        }

        return buyers;
    }

    public List<CategoryRevenue> getCategoryRevenue() throws SQLException {
        String sql = "{CALL SP_GetCategoryRevenue()}";
        List<CategoryRevenue> revenues = new ArrayList<>();

        try (Connection connection = DatabaseConnectionManager.getInstance().requireConnection();
             CallableStatement statement = connection.prepareCall(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                revenues.add(new CategoryRevenue(
                        resultSet.getString("category"),
                        resultSet.getInt("total_units_sold"),
                        resultSet.getDouble("revenue")
                ));
            }
        }

        return revenues;
    }
}
