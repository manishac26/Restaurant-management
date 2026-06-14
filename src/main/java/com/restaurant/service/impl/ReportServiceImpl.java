package com.restaurant.service.impl;

import com.restaurant.dao.ReportDAO;
import com.restaurant.dao.impl.ReportDAOImpl;
import com.restaurant.service.ReportService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class ReportServiceImpl implements ReportService {
    private final ReportDAO reportDAO;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ReportServiceImpl() {
        this.reportDAO = new ReportDAOImpl();
    }

    @Override
    public BigDecimal getDailyRevenue() {
        String today = LocalDate.now().format(formatter);
        return reportDAO.getTotalRevenue(today, today);
    }

    @Override
    public BigDecimal getWeeklyRevenue() {
        String start = LocalDate.now().minusWeeks(1).format(formatter);
        String end = LocalDate.now().format(formatter);
        return reportDAO.getTotalRevenue(start, end);
    }

    @Override
    public BigDecimal getMonthlyRevenue() {
        String start = LocalDate.now().withDayOfMonth(1).format(formatter);
        String end = LocalDate.now().format(formatter);
        return reportDAO.getTotalRevenue(start, end);
    }

    @Override
    public int getTodayOrdersCount() {
        String today = LocalDate.now().format(formatter);
        return reportDAO.getTotalOrders(today, today);
    }

    @Override
    public Map<String, Integer> getTopSellingItems(int limit) {
        return reportDAO.getTopSellingItems(limit);
    }

    @Override
    public Map<String, BigDecimal> getRevenueByCategory() {
        return reportDAO.getRevenueByCategory();
    }

    @Override
    public int getActiveSubscriptionsCount() {
        return reportDAO.getActiveSubscriptionsCount();
    }
}
