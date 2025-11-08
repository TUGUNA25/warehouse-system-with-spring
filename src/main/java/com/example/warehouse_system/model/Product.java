package com.example.warehouse_system.model;

import java.util.UUID;

public class Product {
    private final UUID ID;
    private final String name;
    private double price;

    public Product(String name,double price){
        this.ID = UUID.randomUUID();
        this.name = name;
        this.price = price;
    }

    public UUID getID(){ return ID;}
    public String getName(){return name;}
    public double getPrice(){return price;}

    public void setPrice(double price){this.price = price;}

    @Override
    public boolean equals(Object x){
        if(this == x)return true;
        if (!(x instanceof Product)) return false;
        return ID.equals(((Product) x).ID);
    }

    @Override
    public int hashCode() {
        return ID.hashCode();
    }

    @Override
    public String toString() {
        return "Product{" + "id=" + ID + ", name='" + name + '\'' + ", price=" + price + '}';
    }

}
