package com.example.warehouse_system.model;

import java.util.UUID;

public class Reservation {
    private final UUID id;
    private final Product product;
    private final Customer customer;
    private final int quantity;
    private boolean active;

    public Reservation(Product product, Customer customer, int quantity) {
        this.id = UUID.randomUUID();
        this.product = product;
        this.customer = customer;
        this.quantity = quantity;
        this.active = true;
    }

    public UUID getId() { return id; }
    public Product getProduct() { return product; }
    public Customer getCustomer() { return customer; }
    public int getQuantity() { return quantity; }
    public boolean isActive() { return active; }

    public void cancel() { this.active = false; }

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", product=" + product.getName() +
                ", customer=" + customer.getName() +
                ", quantity=" + quantity +
                ", active=" + active +
                '}';
    }
}