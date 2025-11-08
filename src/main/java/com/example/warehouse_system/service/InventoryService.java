package com.example.warehouse_system.service;

import com.example.warehouse_system.model.Product;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InventoryService {

    private final Map<Product, Integer> stock = new ConcurrentHashMap<>();

    public void addProduct(Product product, int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Quantity must be >= 0");
        stock.merge(product, quantity, Integer::sum);
    }

    public Map<Product, Integer> snapshot() {
        return Map.copyOf(stock);
    }

    public boolean tryFulfill(Product product, int quantity) {
        if (quantity <= 0) return false;
        synchronized (product) { // per-product lock
            Integer current = stock.get(product);
            if (current == null || current < quantity) {
                return false;
            }
            stock.put(product, current - quantity);
            return true;
        }
    }

    public boolean tryReserveStock(Product product, int quantity) {
        synchronized (product) {
            Integer current = stock.get(product);
            if (current == null || current < quantity) return false;
            stock.put(product, current - quantity);
            return true;
        }
    }

    public void releaseReservedStock(Product product, int quantity) {
        synchronized (product) {
            stock.merge(product, quantity, Integer::sum);
        }
    }

    public Integer getStock(Product product) {
        return stock.get(product);
    }
}
