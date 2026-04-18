package com.RKTech.myration.Models;

public class DashboardInventory {
    String ItemName;
    String Quantity;

    public DashboardInventory(String itemName, String quantity) {
        this.ItemName = itemName;
        this.Quantity = quantity;
    }

    public String getItemName() {
        return ItemName;
    }

    public void setItemName(String itemName) {
        ItemName = itemName;
    }

    public String getQuantity() {
        return Quantity;
    }

    public void setQuantity(String quantity) {
        Quantity = quantity;
    }
}
