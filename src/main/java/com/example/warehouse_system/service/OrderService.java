package com.example.warehouse_system.service;

import com.example.warehouse_system.model.Customer;
import com.example.warehouse_system.model.Order;
import com.example.warehouse_system.model.Product;
import com.example.warehouse_system.queue.OrderQueue;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class OrderService {

    private final OrderQueue orderQueue;

    public OrderService(OrderQueue orderQueue) {
        this.orderQueue = orderQueue;
    }

    @Async("orderIntakeExecutor")
    public CompletableFuture<Order> placeOrder(Customer customer, Product product, int quantity) {
        Order order = new Order(product, quantity, customer);
        orderQueue.submit(order);
        System.out.printf("[INTAKE] %s created %s%n", customer.getName(), order);
        return CompletableFuture.completedFuture(order);
    }
}