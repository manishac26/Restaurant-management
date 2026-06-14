package com.restaurant.service.impl;

import com.restaurant.dao.CustomerDAO;
import com.restaurant.dao.impl.CustomerDAOImpl;
import com.restaurant.model.Customer;
import com.restaurant.service.CustomerService;

import java.util.List;
import java.util.Optional;

public class CustomerServiceImpl implements CustomerService {
    private final CustomerDAO customerDAO;

    public CustomerServiceImpl() {
        this.customerDAO = new CustomerDAOImpl();
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    @Override
    public List<Customer> searchCustomers(String query) {
        return customerDAO.searchByNameOrPhone(query);
    }

    @Override
    public Optional<Customer> getCustomerByPhone(String phone) {
        return customerDAO.findByPhone(phone);
    }

    @Override
    public boolean addCustomer(Customer customer) {
        return customerDAO.save(customer);
    }

    @Override
    public boolean updateCustomer(Customer customer) {
        return customerDAO.update(customer);
    }

    @Override
    public boolean deleteCustomer(int id) {
        return customerDAO.delete(id);
    }
}
