package com.example.warehouse_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class WarehouseSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(WarehouseSystemApplication.class, args);
	}

}
