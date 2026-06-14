package com.restaurant.dao;

import com.restaurant.model.SubscriptionPlan;
import com.restaurant.model.CustomerSubscription;
import java.util.List;
import java.util.Optional;

public interface SubscriptionDAO {
    // Plan Methods
    Optional<SubscriptionPlan> findPlanById(int id);
    List<SubscriptionPlan> findAllPlans();
    boolean savePlan(SubscriptionPlan plan);
    boolean updatePlan(SubscriptionPlan plan);

    // Customer Subscription Methods
    Optional<CustomerSubscription> findActiveSubscriptionByCustomerId(int customerId);
    List<CustomerSubscription> findAllCustomerSubscriptions();
    boolean saveCustomerSubscription(CustomerSubscription subscription);
    boolean updateSubscriptionStatus(int id, CustomerSubscription.Status status);
}
