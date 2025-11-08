package com.example.warehouse_system.queue;

import com.example.warehouse_system.model.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class OrderQueue {

    private final BlockingQueue<Order> queue = new LinkedBlockingQueue<>();

    public void submit(Order order) {
        try {
            queue.put(order);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while enqueuing order " + order.getOrderId(), e);
        }
    }

    public Order take() throws InterruptedException {
        return queue.take();
    }
}