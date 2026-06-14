package com.restaurant.dao.impl;

import com.restaurant.config.DatabaseConfig;
import com.restaurant.dao.LoyaltyDAO;
import com.restaurant.model.LoyaltyTransaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoyaltyDAOImpl implements LoyaltyDAO {

    @Override
    public boolean saveTransaction(LoyaltyTransaction t) {
        String sql = "INSERT INTO loyalty_transactions (customer_id, points_earned, points_redeemed, order_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, t.getCustomerId());
            pstmt.setInt(2, t.getPointsEarned());
            pstmt.setInt(3, t.getPointsRedeemed());
            pstmt.setInt(4, t.getOrderId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<LoyaltyTransaction> findByCustomerId(int customerId) {
        List<LoyaltyTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM loyalty_transactions WHERE customer_id = ? ORDER BY transaction_date DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LoyaltyTransaction t = new LoyaltyTransaction();
                    t.setId(rs.getInt("id"));
                    t.setPointsEarned(rs.getInt("points_earned"));
                    t.setPointsRedeemed(rs.getInt("points_redeemed"));
                    t.setOrderId(rs.getInt("order_id"));
                    t.setTransactionDate(rs.getTimestamp("transaction_date"));
                    list.add(t);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
