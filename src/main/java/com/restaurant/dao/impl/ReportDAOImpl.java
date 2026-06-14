package com.restaurant.dao.impl;

import com.restaurant.config.DatabaseConfig;
import com.restaurant.dao.ReportDAO;

import java.math.BigDecimal;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportDAOImpl implements ReportDAO {

    @Override
    public BigDecimal getTotalRevenue(String startDate, String endDate) {
        String sql = "SELECT SUM(grand_total) FROM orders WHERE order_status = 'COMPLETED' AND created_at BETWEEN ? AND ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, startDate + " 00:00:00");
            pstmt.setString(2, endDate + " 23:59:59");
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal res = rs.getBigDecimal(1);
                    return res != null ? res : BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return BigDecimal.ZERO;
    }

    @Override
    public int getTotalOrders(String startDate, String endDate) {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'COMPLETED' AND created_at BETWEEN ? AND ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, startDate + " 00:00:00");
            pstmt.setString(2, endDate + " 23:59:59");
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    @Override
    public Map<String, Integer> getTopSellingItems(int limit) {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT mi.name, SUM(oi.quantity) as total_qty FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "GROUP BY mi.id ORDER BY total_qty DESC LIMIT ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("name"), rs.getInt("total_qty"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    @Override
    public Map<String, BigDecimal> getRevenueByCategory() {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        String sql = "SELECT c.name, SUM(oi.subtotal) as total_revenue FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "JOIN categories c ON mi.category_id = c.id " +
                     "GROUP BY c.id";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("name"), rs.getBigDecimal("total_revenue"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    @Override
    public int getActiveSubscriptionsCount() {
        String sql = "SELECT COUNT(*) FROM customer_subscriptions WHERE status = 'ACTIVE' AND expiry_date >= CURDATE()";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
