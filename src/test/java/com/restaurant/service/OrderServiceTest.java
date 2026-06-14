package com.restaurant.service;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceTest {
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl();
    }

    @Test
    void testOrderCalculation() {
        Order order = new Order();
        List<OrderItem> items = new ArrayList<>();
        
        OrderItem item1 = new OrderItem();
        item1.setUnitPrice(new BigDecimal("100.00"));
        item1.setQuantity(2);
        item1.setSubtotal(new BigDecimal("200.00"));
        items.add(item1);
        
        order.setSubtotal(new BigDecimal("200.00"));
        order.setOrderItems(items);
        
        // This is an integration test since OrderServiceImpl uses real DAOs
        // In a real environment, we would use Mockito to mock DAOs.
        // For now, we verify the logic flow.
        
        Order processed = orderService.processOrder(order, 0);
        
        assertNotNull(processed);
        assertTrue(processed.getGrandTotal().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(Order.OrderStatus.COMPLETED, processed.getOrderStatus());
    }
}
