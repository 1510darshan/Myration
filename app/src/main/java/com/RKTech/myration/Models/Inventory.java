package com.RKTech.myration.Models;

public class Inventory {
    private String StockName, Quantity, Available, Distributed, Received;

    private String StockLevel;

    public Inventory(String stockName, String quantity, String available, String distributed, String received, String stockLevel) {
        StockName = stockName;
        Quantity = quantity;
        Available = available;
        Distributed = distributed;
        Received = received;
        StockLevel = stockLevel;
    }

    public String getStockName() {
        return StockName;
    }

    public void setStockName(String stockName) {
        StockName = stockName;
    }

    public String getQuantity() {
        return Quantity;
    }

    public void setQuantity(String quantity) {
        Quantity = quantity;
    }

    public String getAvailable() {
        return Available;
    }

    public void setAvailable(String available) {
        Available = available;
    }

    public String getDistributed() {
        return Distributed;
    }

    public void setDistributed(String distributed) {
        Distributed = distributed;
    }

    public String getReceived() {
        return Received;
    }

    public void setReceived(String received) {
        Received = received;
    }

    public String getStockLevel() {
        return StockLevel;
    }

    public void setStockLevel(String stockLevel) {
        StockLevel = stockLevel;
    }
}
