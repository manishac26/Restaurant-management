package com.restaurant.service;

import com.restaurant.model.SubscriptionPlan;
import com.restaurant.model.CustomerSubscription;
import java.util.List;
import java.util.Optional;

public interface SubscriptionService {
    List<SubscriptionPlan> getAllPlans();
    boolean addPlan(SubscriptionPlan plan);
    boolean updatePlan(SubscriptionPlan plan);

    List<CustomerSubscription> getAllCustomerSubscriptions();
    Optional<CustomerSubscription> getActiveSubscription(int customerId);
    boolean subscribeCustomer(int customerId, int planId);
    boolean cancelSubscription(int subscriptionId);
}
