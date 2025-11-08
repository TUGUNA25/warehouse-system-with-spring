package com.example.warehouse_system.analytics;

import com.example.warehouse_system.model.Product;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class OrderAnalyticsAspect {

    private final AnalyticsService analyticsService;

    public OrderAnalyticsAspect(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }


    @AfterReturning(
            pointcut = "execution(* com.example.warehouse_system.service.InventoryService.tryFulfill(..)) && args(product, quantity)",
            returning = "result"
    )
    public void afterSuccessfulFulfill(Product product, int quantity, boolean result) {
        if (!result) return; // only count successful orders

        analyticsService.recordSuccessfulOrder(product, quantity, product.getPrice());
    }
}