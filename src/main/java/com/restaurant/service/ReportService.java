package com.restaurant.service;

import java.math.BigDecimal;
import java.util.Map;

public interface ReportService {
    BigDecimal getDailyRevenue();
    BigDecimal getWeeklyRevenue();
    BigDecimal getMonthlyRevenue();
    int getTodayOrdersCount();
    Map<String, Integer> getTopSellingItems(int limit);
    Map<String, BigDecimal> getRevenueByCategory();
    int getActiveSubscriptionsCount();
}
