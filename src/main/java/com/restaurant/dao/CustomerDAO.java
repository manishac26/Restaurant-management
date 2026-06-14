package com.restaurant.dao;

import com.restaurant.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerDAO {
    Optional<Customer> findById(int id);
    Optional<Customer> findByPhone(String phone);
    List<Customer> findAll();
    List<Customer> searchByNameOrPhone(String query);
    boolean save(Customer customer);
    boolean update(Customer customer);
    boolean delete(int id);
    boolean updateLoyaltyPoints(int id, int points);
}
