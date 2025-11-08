package com.example.warehouse_system.runner;

import com.example.warehouse_system.analytics.AnalyticsService;
import com.example.warehouse_system.model.Customer;
import com.example.warehouse_system.model.Order;
import com.example.warehouse_system.model.Product;
import com.example.warehouse_system.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;


@Component
public class ConsoleRunner implements CommandLineRunner {

    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final WorkerService workerService;
    private final OrderHistoryService historyService;
    private final AnalyticsService analyticsService;
    private final ReservationService reservationService; // NEW

    public ConsoleRunner(InventoryService inventoryService,
                         OrderService orderService,
                         WorkerService workerService,
                         OrderHistoryService historyService,
                         AnalyticsService analyticsService,
                         ReservationService reservationService) {
        this.inventoryService = inventoryService;
        this.orderService = orderService;
        this.workerService = workerService;
        this.historyService = historyService;
        this.analyticsService = analyticsService;
        this.reservationService = reservationService;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Simple Online Shop (Console) ===");

        Product p1 = new Product("Keyboard", 49.99);
        Product p2 = new Product("Mouse", 19.99);
        Product p3 = new Product("Monitor", 199.99);

        inventoryService.addProduct(p1, 2);
        inventoryService.addProduct(p2, 4);
        inventoryService.addProduct(p3, 2);

        Customer c1 = new Customer("Alice");
        Customer c2 = new Customer("Bob");
        Customer c3 = new Customer("Charlie");

        // === RESERVATION DEMO ===
        var res1 = reservationService.reserveProduct(c1, p1, 1);
        var res2 = reservationService.reserveProduct(c2, p3, 2);
        Thread.sleep(500);

        System.out.println("\n=== Active Reservations ===");
        reservationService.getAllReservations().forEach(System.out::println);

        // cancel one reservation
        res1.ifPresent(r -> reservationService.cancelReservation(r.getId()));

        System.out.println("\n=== After Cancel Reservation ===");
        reservationService.getAllReservations().forEach(System.out::println);

        // === NORMAL SHOP FLOW ===
        workerService.startWorkers(2);

        List<CompletableFuture<Order>> futures = List.of(
                orderService.placeOrder(c1, p1, 1), // should succeed (reservation released)
                orderService.placeOrder(c2, p3, 2), // should fail (still reserved)
                orderService.placeOrder(c3, p2, 2)
        );
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        Thread.sleep(1500);

        System.out.println("\n=== Order Results ===");
        historyService.findAll().forEach(System.out::println);

        System.out.println("\n=== Final Stock Snapshot ===");
        inventoryService.snapshot().forEach((prod, qty) ->
                System.out.printf("%s => %d%n", prod.getName(), qty)
        );

        System.out.println("\n=== Analytics ===");
        System.out.printf("Total successful orders: %d%n", analyticsService.getSuccessfulOrderCount());
        System.out.printf("Total profit: %.2f%n", analyticsService.getTotalProfit());
        analyticsService.topSelling(3)
                .forEach(e -> System.out.printf("%s - %d units%n", e.getKey().getName(), e.getValue()));

        workerService.stopAll();
        System.out.println("\n=== Done ===");
    }
}