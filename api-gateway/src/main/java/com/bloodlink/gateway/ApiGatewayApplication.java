package com.bloodlink.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Single entry point for BloodLink clients. Routes (from the Config Server):
 *   /api/inventory/**  -> lb://inventory-service
 *   /api/requests/**   -> lb://request-service
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
