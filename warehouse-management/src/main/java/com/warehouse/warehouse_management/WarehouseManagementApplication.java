package com.warehouse.warehouse_management;

import com.warehouse.warehouse_management.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class WarehouseManagementApplication {

	private static final Logger log = LogManager.getLogger(WarehouseManagementApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(WarehouseManagementApplication.class, args);
		log.info("Warehouse Management application started successfully");
	}
}
