package com.restaurant.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class SubscriptionPlan {
    public enum Status { ACTIVE, INACTIVE }

    private int id;
    private String name;
    private BigDecimal monthlyPrice;
    private BigDecimal discountPercentage;
    private BigDecimal rewardMultiplier;
    private int validityDays;
    private Status status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public SubscriptionPlan() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(BigDecimal monthlyPrice) { this.monthlyPrice = monthlyPrice; }

    public BigDecimal getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }

    public BigDecimal getRewardMultiplier() { return rewardMultiplier; }
    public void setRewardMultiplier(BigDecimal rewardMultiplier) { this.rewardMultiplier = rewardMultiplier; }

    public int getValidityDays() { return validityDays; }
    public void setValidityDays(int validityDays) { this.validityDays = validityDays; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return name;
    }
}
