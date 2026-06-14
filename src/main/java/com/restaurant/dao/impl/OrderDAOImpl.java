package com.restaurant.dao.impl;

import com.restaurant.config.DatabaseConfig;
import com.restaurant.dao.OrderDAO;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAOImpl implements OrderDAO {

    @Override
    public int save(Order order) {
        String sql = "INSERT INTO orders (customer_id, subtotal, discount_amount, gst_amount, grand_total, order_status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (order.getCustomerId() != null) pstmt.setInt(1, order.getCustomerId());
            else pstmt.setNull(1, Types.INTEGER);
            
            pstmt.setBigDecimal(2, order.getSubtotal());
            pstmt.setBigDecimal(3, order.getDiscountAmount());
            pstmt.setBigDecimal(4, order.getGstAmount());
            pstmt.setBigDecimal(5, order.getGrandTotal());
            pstmt.setString(6, order.getOrderStatus().name());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    @Override
    public boolean saveOrderItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, item.getOrderId());
            pstmt.setInt(2, item.getMenuItemId());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setBigDecimal(4, item.getUnitPrice());
            pstmt.setBigDecimal(5, item.getSubtotal());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.name as customer_name FROM orders o LEFT JOIN customers c ON o.customer_id = c.id ORDER BY o.created_at DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setCustomerId(rs.getObject("customer_id") != null ? rs.getInt("customer_id") : null);
                o.setSubtotal(rs.getBigDecimal("subtotal"));
                o.setDiscountAmount(rs.getBigDecimal("discount_amount"));
                o.setGstAmount(rs.getBigDecimal("gst_amount"));
                o.setGrandTotal(rs.getBigDecimal("grand_total"));
                o.setOrderStatus(Order.OrderStatus.valueOf(rs.getString("order_status")));
                o.setCreatedAt(rs.getTimestamp("created_at"));
                o.setCustomerName(rs.getString("customer_name"));
                orders.add(o);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    @Override
    public List<Order> findByCustomerId(int customerId) {
        // Implementation for customer history
        return new ArrayList<>();
    }
}
