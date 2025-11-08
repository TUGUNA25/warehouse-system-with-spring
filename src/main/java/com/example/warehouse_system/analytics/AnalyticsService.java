package com.example.warehouse_system.analytics;

import com.example.warehouse_system.model.Product;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final AtomicInteger successfulOrderCount = new AtomicInteger(0);
    private final DoubleAdder totalProfit = new DoubleAdder();
    private final ConcurrentHashMap<Product, AtomicInteger> unitsSold = new ConcurrentHashMap<>();


    public void recordSuccessfulOrder(Product product, int quantity, double unitPrice) {
        successfulOrderCount.incrementAndGet();
        totalProfit.add(unitPrice * quantity);
        unitsSold.computeIfAbsent(product, p -> new AtomicInteger(0)).addAndGet(quantity);
    }

    public int getSuccessfulOrderCount() {
        return successfulOrderCount.get();
    }

    public double getTotalProfit() {
        return totalProfit.sum();
    }

    public List<Map.Entry<Product, Integer>> topSelling(int n) {
        return unitsSold.entrySet()
                .stream()
                .map(e -> Map.entry(e.getKey(), e.getValue().get()))
                .sorted(Comparator.comparingInt(Map.Entry<Product, Integer>::getValue).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }
}