package com.example.warehouse_system.model;

import com.example.warehouse_system.service.InventoryService;
import com.example.warehouse_system.service.OrderHistoryService;

public class WarehouseWorker implements Runnable {

    private final String name;
    private final com.example.warehouse_system.queue.OrderQueue orderQueue;
    private final InventoryService inventoryService;
    private final OrderHistoryService historyService;
    private volatile boolean running = true;

    public WarehouseWorker(
            String name,
            com.example.warehouse_system.queue.OrderQueue orderQueue,
            InventoryService inventoryService,
            OrderHistoryService historyService
    ) {
        this.name = name;
        this.orderQueue = orderQueue;
        this.inventoryService = inventoryService;
        this.historyService = historyService;
    }

    public String getName() {
        return name;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        System.out.printf("[%s] started.%n", name);
        while (running) {
            try {
                Order order = orderQueue.take();          // blocks until an order arrives
                process(order);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Throwable t) {
                System.err.printf("[%s] Unexpected error: %s%n", name, t.getMessage());
            }
        }
        System.out.printf("[%s] stopped.%n", name);
    }

    private void process(Order order) {
        System.out.printf("[%s] processing %s%n", name, order);
        boolean ok = inventoryService.tryFulfill(order.getProduct(), order.getQuantity());
        order.setSuccess(ok);
        order.setProcessed(true);
        historyService.add(order);
        System.out.printf("[%s] completed %s -> %s%n", name, order, ok ? "SUCCESS" : "FAILED");
    }
}