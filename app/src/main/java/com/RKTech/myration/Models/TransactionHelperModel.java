package com.RKTech.myration.Models;

public class TransactionHelperModel {

    public int rationId;
    public double quantity;
    public double price;
    public double total;

    public TransactionHelperModel(int rationId, double quantity, double price, double total) {
        this.rationId = rationId;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
    }
}
