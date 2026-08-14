package com.hth4438.restaurant_management_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RestaurantManagementBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestaurantManagementBackendApplication.class, args);
	}
}
