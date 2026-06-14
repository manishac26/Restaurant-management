package com.restaurant.dao.impl;

import com.restaurant.config.DatabaseConfig;
import com.restaurant.dao.NotificationDAO;
import com.restaurant.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAOImpl implements NotificationDAO {

    @Override
    public boolean save(Notification n) {
        String sql = "INSERT INTO notifications (customer_id, message, notification_type) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (n.getCustomerId() != null) pstmt.setInt(1, n.getCustomerId());
            else pstmt.setNull(1, Types.INTEGER);
            pstmt.setString(2, n.getMessage());
            pstmt.setString(3, n.getNotificationType());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<Notification> findAllUnread() {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT n.*, c.name as customer_name FROM notifications n " +
                     "LEFT JOIN customers c ON n.customer_id = c.id " +
                     "WHERE n.is_read = FALSE ORDER BY n.created_at DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Notification n = new Notification();
                n.setId(rs.getInt("id"));
                n.setCustomerId(rs.getObject("customer_id") != null ? rs.getInt("customer_id") : null);
                n.setMessage(rs.getString("message"));
                n.setNotificationType(rs.getString("notification_type"));
                n.setRead(rs.getBoolean("is_read"));
                n.setCreatedAt(rs.getTimestamp("created_at"));
                n.setCustomerName(rs.getString("customer_name"));
                list.add(n);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public boolean markAsRead(int id) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public void deleteOldNotifications(int days) {
        String sql = "DELETE FROM notifications WHERE created_at < DATE_SUB(NOW(), INTERVAL ? DAY)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, days);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
