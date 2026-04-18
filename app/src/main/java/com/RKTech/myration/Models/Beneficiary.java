package com.RKTech.myration.Models;

public class Beneficiary {
    String RCNumber;
    String Name;
    int Status;


    public Beneficiary(String RCNumber, String name, int status) {
        this.RCNumber = RCNumber;
        this.Name = name;
        this.Status = status;

    }


    public int getStatus(){ return Status; }
    public String getRCNumber() {
        return RCNumber;
    }

    public void setRCNumber(String RCNumber) {
        this.RCNumber = RCNumber;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }


}
