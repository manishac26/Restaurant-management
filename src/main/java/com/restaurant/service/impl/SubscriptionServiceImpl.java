package com.restaurant.service.impl;

import com.restaurant.dao.SubscriptionDAO;
import com.restaurant.dao.impl.SubscriptionDAOImpl;
import com.restaurant.model.SubscriptionPlan;
import com.restaurant.model.CustomerSubscription;
import com.restaurant.service.SubscriptionService;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class SubscriptionServiceImpl implements SubscriptionService {
    private final SubscriptionDAO subscriptionDAO;

    public SubscriptionServiceImpl() {
        this.subscriptionDAO = new SubscriptionDAOImpl();
    }

    @Override
    public List<SubscriptionPlan> getAllPlans() {
        return subscriptionDAO.findAllPlans();
    }

    @Override
    public boolean addPlan(SubscriptionPlan plan) {
        return subscriptionDAO.savePlan(plan);
    }

    @Override
    public boolean updatePlan(SubscriptionPlan plan) {
        return subscriptionDAO.updatePlan(plan);
    }

    @Override
    public List<CustomerSubscription> getAllCustomerSubscriptions() {
        return subscriptionDAO.findAllCustomerSubscriptions();
    }

    @Override
    public Optional<CustomerSubscription> getActiveSubscription(int customerId) {
        return subscriptionDAO.findActiveSubscriptionByCustomerId(customerId);
    }

    @Override
    public boolean subscribeCustomer(int customerId, int planId) {
        Optional<SubscriptionPlan> planOpt = subscriptionDAO.findPlanById(planId);
        if (planOpt.isPresent()) {
            SubscriptionPlan plan = planOpt.get();
            
            // Deactivate any existing active subscription
            Optional<CustomerSubscription> active = subscriptionDAO.findActiveSubscriptionByCustomerId(customerId);
            active.ifPresent(as -> subscriptionDAO.updateSubscriptionStatus(as.getId(), CustomerSubscription.Status.CANCELLED));

            CustomerSubscription sub = new CustomerSubscription();
            sub.setCustomer_id(customerId);
            sub.setPlan_id(planId);
            sub.setStartDate(Date.valueOf(LocalDate.now()));
            sub.setExpiryDate(Date.valueOf(LocalDate.now().plusDays(plan.getValidityDays())));
            sub.setStatus(CustomerSubscription.Status.ACTIVE);
            
            return subscriptionDAO.saveCustomerSubscription(sub);
        }
        return false;
    }

    @Override
    public boolean cancelSubscription(int subscriptionId) {
        return subscriptionDAO.updateSubscriptionStatus(subscriptionId, CustomerSubscription.Status.CANCELLED);
    }
}
