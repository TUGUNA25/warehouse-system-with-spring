package com.example.warehouse_system.service;

import com.example.warehouse_system.model.Order;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class OrderHistoryService {
    private final CopyOnWriteArrayList<Order> processed = new CopyOnWriteArrayList<>();

    public void add(Order order) {
        processed.add(order);
    }

    public List<Order> findAll() {
        return List.copyOf(processed);
    }
}