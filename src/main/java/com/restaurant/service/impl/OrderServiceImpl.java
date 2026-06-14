package com.restaurant.service.impl;

import com.restaurant.dao.CustomerDAO;
import com.restaurant.dao.LoyaltyDAO;
import com.restaurant.dao.OrderDAO;
import com.restaurant.dao.SubscriptionDAO;
import com.restaurant.dao.impl.CustomerDAOImpl;
import com.restaurant.dao.impl.LoyaltyDAOImpl;
import com.restaurant.dao.impl.OrderDAOImpl;
import com.restaurant.dao.impl.SubscriptionDAOImpl;
import com.restaurant.model.*;
import com.restaurant.service.OrderService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

public class OrderServiceImpl implements OrderService {
    private final OrderDAO orderDAO;
    private final CustomerDAO customerDAO;
    private final SubscriptionDAO subscriptionDAO;
    private final LoyaltyDAO loyaltyDAO;

    public OrderServiceImpl() {
        this.orderDAO = new OrderDAOImpl();
        this.customerDAO = new CustomerDAOImpl();
        this.subscriptionDAO = new SubscriptionDAOImpl();
        this.loyaltyDAO = new LoyaltyDAOImpl();
    }

    @Override
    public Order processOrder(Order order, int pointsToRedeem) {
        BigDecimal subtotal = order.getSubtotal();
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal multiplier = BigDecimal.ONE;

        // 1. Apply Subscription Discount
        if (order.getCustomerId() != null) {
            Optional<CustomerSubscription> subOpt = subscriptionDAO.findActiveSubscriptionByCustomerId(order.getCustomerId());
            if (subOpt.isPresent()) {
                Optional<SubscriptionPlan> planOpt = subscriptionDAO.findPlanById(subOpt.get().getPlan_id());
                if (planOpt.isPresent()) {
                    BigDecimal discPercent = planOpt.get().getDiscountPercentage();
                    discount = subtotal.multiply(discPercent).divide(new BigDecimal("100"), RoundMode.HALF_UP);
                    multiplier = planOpt.get().getRewardMultiplier();
                }
            }
        }

        // 2. Loyalty Point Redemption (1 point = 1 Rupee for simplicity)
        if (pointsToRedeem > 0 && order.getCustomerId() != null) {
            discount = discount.add(new BigDecimal(pointsToRedeem));
        }

        order.setDiscountAmount(discount);
        BigDecimal taxableAmount = subtotal.subtract(discount);
        if (taxableAmount.compareTo(BigDecimal.ZERO) < 0) taxableAmount = BigDecimal.ZERO;

        // 3. GST Calculation (5%)
        BigDecimal gst = taxableAmount.multiply(new BigDecimal("0.05")).setScale(2, RoundMode.HALF_UP);
        order.setGstAmount(gst);
        order.setGrandTotal(taxableAmount.add(gst));
        order.setOrderStatus(Order.OrderStatus.COMPLETED);

        // 4. Save Order
        int orderId = orderDAO.save(order);
        if (orderId != -1) {
            order.setId(orderId);
            for (OrderItem item : order.getOrderItems()) {
                item.setOrderId(orderId);
                orderDAO.saveOrderItem(item);
            }

            // 5. Update Loyalty Points
            if (order.getCustomerId() != null) {
                // Earn 1 point per 10 rupees of grand total * multiplier
                int pointsEarned = order.getGrandTotal().divide(new BigDecimal("10"), RoundMode.FLOOR).multiply(multiplier).intValue();
                
                customerDAO.updateLoyaltyPoints(order.getCustomerId(), pointsEarned - pointsToRedeem);
                
                LoyaltyTransaction lt = new LoyaltyTransaction();
                lt.setCustomerId(order.getCustomerId());
                lt.setOrderId(orderId);
                lt.setPointsEarned(pointsEarned);
                lt.setPointsRedeemed(pointsToRedeem);
                loyaltyDAO.saveTransaction(lt);
            }
        }

        return order;
    }

    @Override
    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }
}
