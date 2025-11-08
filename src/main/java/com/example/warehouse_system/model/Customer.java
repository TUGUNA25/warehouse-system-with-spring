package com.example.warehouse_system.model;

import java.util.UUID;

public class Customer {
    private final UUID ID;
    private String name;
    private double balance;


    public Customer(String name){
        this.ID = UUID.randomUUID();
        this.name = name;
    }

    public UUID getID() {
        return ID;
    }
    public String getName(){
        return name;
    }
    public double getBalance(){
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setName(String name){
        this.name = name;
    }
}
