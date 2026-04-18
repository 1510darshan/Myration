package com.RKTech.myration.Models;

import com.RKTech.myration.Adapter.DistributionHistoryAdapter;

import java.util.List;

public class DistributionHistoryItem {
    private String monthYear;
    private String totalQuantity;
    private String operator;
    private String distributionTime;
    private List<DistributionHistoryAdapter.DistributedRationItem> distributedItems;

    public DistributionHistoryItem(String monthYear, String totalQuantity, String operator,
                                   String distributionTime,
                                   List<DistributionHistoryAdapter.DistributedRationItem> distributedItems) {
        this.monthYear = monthYear;
        this.totalQuantity = totalQuantity;
        this.operator = operator;
        this.distributionTime = distributionTime;
        this.distributedItems = distributedItems;
    }

    // Getters
    public String getMonthYear() { return monthYear; }
    public String getTotalQuantity() { return totalQuantity; }
    public String getOperator() { return operator; }
    public String getDistributionTime() { return distributionTime; }
    public List<DistributionHistoryAdapter.DistributedRationItem> getDistributedItems() { return distributedItems; }

    // Setters
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }
    public void setTotalQuantity(String totalQuantity) { this.totalQuantity = totalQuantity; }
    public void setOperator(String operator) { this.operator = operator; }
    public void setDistributionTime(String distributionTime) { this.distributionTime = distributionTime; }
    public void setDistributedItems(List<DistributionHistoryAdapter.DistributedRationItem> distributedItems) {
        this.distributedItems = distributedItems;
    }
}