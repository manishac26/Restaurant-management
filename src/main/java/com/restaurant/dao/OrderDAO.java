package com.restaurant.dao;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import java.util.List;

public interface OrderDAO {
    int save(Order order); // Returns generated ID
    boolean saveOrderItem(OrderItem item);
    List<Order> findAll();
    List<Order> findByCustomerId(int customerId);
}
