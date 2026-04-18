package com.RKTech.myration.Models;

public class TopDistributedItem {
    private String itemName;
    private double quantity;
    private String unit;
    private double percentage;
    private int rank;

    public TopDistributedItem(String itemName, double quantity, String unit, double percentage, int rank) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.unit = unit;
        this.percentage = percentage;
        this.rank = rank;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }
}