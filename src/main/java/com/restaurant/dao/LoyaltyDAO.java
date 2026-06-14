package com.restaurant.dao;

import com.restaurant.model.LoyaltyTransaction;
import java.util.List;

public interface LoyaltyDAO {
    boolean saveTransaction(LoyaltyTransaction transaction);
    List<LoyaltyTransaction> findByCustomerId(int customerId);
}
