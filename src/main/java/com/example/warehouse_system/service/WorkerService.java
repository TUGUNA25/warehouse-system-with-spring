package com.example.warehouse_system.service;

import com.example.warehouse_system.model.WarehouseWorker;
import com.example.warehouse_system.queue.OrderQueue;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WorkerService {

    private final TaskExecutor workerExecutor;
    private final OrderQueue orderQueue;
    private final InventoryService inventoryService;
    private final OrderHistoryService historyService;

    private final List<WarehouseWorker> workers = new ArrayList<>();

    public WorkerService(TaskExecutor workerExecutor,
                         OrderQueue orderQueue,
                         InventoryService inventoryService,
                         OrderHistoryService historyService) {
        this.workerExecutor = workerExecutor;
        this.orderQueue = orderQueue;
        this.inventoryService = inventoryService;
        this.historyService = historyService;
    }

    public void startWorkers(int count) {
        for (int i = 1; i <= count; i++) {
            WarehouseWorker w = new WarehouseWorker("Worker-" + i, orderQueue, inventoryService, historyService);
            workers.add(w);
            workerExecutor.execute(w);
        }
    }

    public void stopAll() {
        workers.forEach(WarehouseWorker::stop);
    }
}