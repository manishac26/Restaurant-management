package com.restaurant.dao;

import java.math.BigDecimal;
import java.util.Map;

public interface ReportDAO {
    BigDecimal getTotalRevenue(String startDate, String endDate);
    int getTotalOrders(String startDate, String endDate);
    Map<String, Integer> getTopSellingItems(int limit);
    Map<String, BigDecimal> getRevenueByCategory();
    int getActiveSubscriptionsCount();
}
