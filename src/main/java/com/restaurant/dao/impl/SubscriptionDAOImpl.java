package com.restaurant.dao.impl;

import com.restaurant.config.DatabaseConfig;
import com.restaurant.dao.SubscriptionDAO;
import com.restaurant.model.SubscriptionPlan;
import com.restaurant.model.CustomerSubscription;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SubscriptionDAOImpl implements SubscriptionDAO {

    @Override
    public Optional<SubscriptionPlan> findPlanById(int id) {
        String sql = "SELECT * FROM subscription_plans WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return Optional.of(mapResultSetToPlan(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    @Override
    public List<SubscriptionPlan> findAllPlans() {
        List<SubscriptionPlan> plans = new ArrayList<>();
        String sql = "SELECT * FROM subscription_plans";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) plans.add(mapResultSetToPlan(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return plans;
    }

    @Override
    public boolean savePlan(SubscriptionPlan plan) {
        String sql = "INSERT INTO subscription_plans (name, monthly_price, discount_percentage, reward_multiplier, validity_days, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, plan.getName());
            pstmt.setBigDecimal(2, plan.getMonthlyPrice());
            pstmt.setBigDecimal(3, plan.getDiscountPercentage());
            pstmt.setBigDecimal(4, plan.getRewardMultiplier());
            pstmt.setInt(5, plan.getValidityDays());
            pstmt.setString(6, plan.getStatus().name());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean updatePlan(SubscriptionPlan plan) {
        String sql = "UPDATE subscription_plans SET name=?, monthly_price=?, discount_percentage=?, reward_multiplier=?, validity_days=?, status=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, plan.getName());
            pstmt.setBigDecimal(2, plan.getMonthlyPrice());
            pstmt.setBigDecimal(3, plan.getDiscountPercentage());
            pstmt.setBigDecimal(4, plan.getRewardMultiplier());
            pstmt.setInt(5, plan.getValidityDays());
            pstmt.setString(6, plan.getStatus().name());
            pstmt.setInt(7, plan.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public Optional<CustomerSubscription> findActiveSubscriptionByCustomerId(int customerId) {
        String sql = "SELECT cs.*, p.name as plan_name, c.name as customer_name FROM customer_subscriptions cs " +
                     "JOIN subscription_plans p ON cs.plan_id = p.id " +
                     "JOIN customers c ON cs.customer_id = c.id " +
                     "WHERE cs.customer_id = ? AND cs.status = 'ACTIVE' AND cs.expiry_date >= CURDATE()";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return Optional.of(mapResultSetToCustomerSubscription(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    @Override
    public List<CustomerSubscription> findAllCustomerSubscriptions() {
        List<CustomerSubscription> subs = new ArrayList<>();
        String sql = "SELECT cs.*, p.name as plan_name, c.name as customer_name FROM customer_subscriptions cs " +
                     "JOIN subscription_plans p ON cs.plan_id = p.id " +
                     "JOIN customers c ON cs.customer_id = c.id ORDER BY cs.created_at DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) subs.add(mapResultSetToCustomerSubscription(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return subs;
    }

    @Override
    public boolean saveCustomerSubscription(CustomerSubscription sub) {
        String sql = "INSERT INTO customer_subscriptions (customer_id, plan_id, start_date, expiry_date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sub.getCustomer_id());
            pstmt.setInt(2, sub.getPlan_id());
            pstmt.setDate(3, sub.getStartDate());
            pstmt.setDate(4, sub.getExpiryDate());
            pstmt.setString(5, sub.getStatus().name());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean updateSubscriptionStatus(int id, CustomerSubscription.Status status) {
        String sql = "UPDATE customer_subscriptions SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private SubscriptionPlan mapResultSetToPlan(ResultSet rs) throws SQLException {
        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setId(rs.getInt("id"));
        plan.setName(rs.getString("name"));
        plan.setMonthlyPrice(rs.getBigDecimal("monthly_price"));
        plan.setDiscountPercentage(rs.getBigDecimal("discount_percentage"));
        plan.setRewardMultiplier(rs.getBigDecimal("reward_multiplier"));
        plan.setValidityDays(rs.getInt("validity_days"));
        plan.setStatus(SubscriptionPlan.Status.valueOf(rs.getString("status")));
        return plan;
    }

    private CustomerSubscription mapResultSetToCustomerSubscription(ResultSet rs) throws SQLException {
        CustomerSubscription sub = new CustomerSubscription();
        sub.setId(rs.getInt("id"));
        sub.setCustomer_id(rs.getInt("customer_id"));
        sub.setPlan_id(rs.getInt("plan_id"));
        sub.setStartDate(rs.getDate("start_date"));
        sub.setExpiryDate(rs.getDate("expiry_date"));
        sub.setStatus(CustomerSubscription.Status.valueOf(rs.getString("status")));
        sub.setCustomerName(rs.getString("customer_name"));
        sub.setPlanName(rs.getString("plan_name"));
        return sub;
    }
}
