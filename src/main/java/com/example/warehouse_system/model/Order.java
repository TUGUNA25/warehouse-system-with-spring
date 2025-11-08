package com.example.warehouse_system.model;

import java.util.concurrent.atomic.AtomicInteger;

public class Order {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    private final int orderId;
    private final Product product;
    private final Customer customer;
    private int quantity;
    private volatile boolean processed;
    private volatile boolean success;


    public Order(Product product,int quantity, Customer customer){
        this.orderId = ID_GENERATOR.getAndIncrement();
        this.product = product;
        this.customer = customer;
        if (quantity < 0) throw new IllegalArgumentException("quantity must be more than 0");
        this.quantity = quantity;
        this.processed = false;
        this.success = false;
    }

    public int getOrderId() {return orderId;}
    public Product getProduct() {return product;}
    public int getQuantity() {return quantity;}
    public Customer getCustomer() {return customer;}
    public boolean isProcessed() { return processed; }
    public boolean isSuccess() { return success; }

    public void setQuantity(int quantity) {this.quantity = quantity;}
    public void setProcessed(boolean processed) {this.processed = processed;}
    public void setSuccess(boolean success) {this.success = success;}

    @Override
    public String toString() {
        return "Order#" + orderId + "{" +
                "customer=" + customer.getName() +
                "product=" + product.getName() +
                ", quantity=" + quantity +
                ", processed=" + processed +
                ", success=" + success +
                '}';
    }


}
