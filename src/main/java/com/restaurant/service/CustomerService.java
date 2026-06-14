package com.restaurant.service;

import com.restaurant.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerService {
    List<Customer> getAllCustomers();
    List<Customer> searchCustomers(String query);
    Optional<Customer> getCustomerByPhone(String phone);
    boolean addCustomer(Customer customer);
    boolean updateCustomer(Customer customer);
    boolean deleteCustomer(int id);
}
