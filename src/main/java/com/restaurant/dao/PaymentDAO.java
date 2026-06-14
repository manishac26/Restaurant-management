package com.restaurant.dao;

import com.restaurant.model.Payment;
import java.util.List;
import java.util.Optional;

public interface PaymentDAO {
    boolean save(Payment payment);
    Optional<Payment> findByOrderId(int orderId);
    List<Payment> findAll();
}
