package com.restaurant.model;

import java.sql.Date;
import java.sql.Timestamp;

public class CustomerSubscription {
    public enum Status { ACTIVE, EXPIRED, CANCELLED }

    private int id;
    private int customer_id;
    private int plan_id;
    private Date startDate;
    private Date expiryDate;
    private Status status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Helper fields
    private String customerName;
    private String planName;

    public CustomerSubscription() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomer_id() { return customer_id; }
    public void setCustomer_id(int customer_id) { this.customer_id = customer_id; }

    public int getPlan_id() { return plan_id; }
    public void setPlan_id(int plan_id) { this.plan_id = plan_id; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
}
