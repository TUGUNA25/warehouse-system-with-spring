package com.example.warehouse_system.service;

import com.example.warehouse_system.model.Customer;
import com.example.warehouse_system.model.Product;
import com.example.warehouse_system.model.Reservation;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ReservationService {

    private final InventoryService inventoryService;
    private final Map<Product, List<Reservation>> activeReservations = new ConcurrentHashMap<>();

    public ReservationService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public synchronized Optional<Reservation> reserveProduct(Customer customer, Product product, int quantity) {
        if (quantity <= 0) return Optional.empty();

        if (!hasAvailableStock(product, quantity)) {
            System.out.printf("[RESERVATION] %s tried to reserve %d %s but not enough stock.%n",
                    customer.getName(), quantity, product.getName());
            return Optional.empty();
        }

        boolean ok = inventoryService.tryReserveStock(product, quantity);
        if (!ok) return Optional.empty();

        Reservation reservation = new Reservation(product, customer, quantity);
        activeReservations.computeIfAbsent(product, p -> new ArrayList<>()).add(reservation);
        System.out.printf("[RESERVATION] %s reserved %d of %s%n",
                customer.getName(), quantity, product.getName());
        return Optional.of(reservation);
    }

    public synchronized void cancelReservation(UUID reservationId) {
        for (var entry : activeReservations.entrySet()) {
            var list = entry.getValue();
            var it = list.iterator();
            while (it.hasNext()) {
                Reservation r = it.next();
                if (r.getId().equals(reservationId) && r.isActive()) {
                    r.cancel();
                    inventoryService.releaseReservedStock(r.getProduct(), r.getQuantity());
                    it.remove();
                    System.out.printf("[RESERVATION] %s canceled reservation of %d %s%n",
                            r.getCustomer().getName(), r.getQuantity(), r.getProduct().getName());
                    return;
                }
            }
        }
    }

    private boolean hasAvailableStock(Product product, int requestedQty) {
        int reserved = activeReservations.getOrDefault(product, List.of())
                .stream()
                .filter(Reservation::isActive)
                .mapToInt(Reservation::getQuantity)
                .sum();

        Integer total = inventoryService.getStock(product);
        if (total == null) return false;
        return (total - reserved) >= requestedQty;
    }

    public List<Reservation> getAllReservations() {
        return activeReservations.values()
                .stream()
                .flatMap(List::stream)
                .toList();
    }
}