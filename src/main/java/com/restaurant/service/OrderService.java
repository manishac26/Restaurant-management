package com.restaurant.service;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import java.util.List;

public interface OrderService {
    Order processOrder(Order order, int pointsToRedeem);
    List<Order> getAllOrders();
}
