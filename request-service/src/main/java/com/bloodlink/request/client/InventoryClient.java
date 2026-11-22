package com.bloodlink.request.client;

import com.bloodlink.request.domain.BloodGroup;
import com.bloodlink.request.domain.ComponentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Calls Inventory Service over REST. The base URL is the logical service name
 * (http://inventory-service); the @LoadBalanced RestTemplate resolves it
 * through the Eureka registry, so no host or port is hard-coded.
 */
@Component
public class InventoryClient {

    private final RestTemplate restTemplate;
    private final String inventoryBaseUrl;

    public InventoryClient(RestTemplate restTemplate,
                           @Value("${bloodlink.inventory.base-url}") String inventoryBaseUrl) {
        this.restTemplate = restTemplate;
        this.inventoryBaseUrl = inventoryBaseUrl;
    }

    public InventoryAvailability getAvailability(BloodGroup bloodGroup, ComponentType component) {
        try {
            return restTemplate.getForObject(
                    inventoryBaseUrl + "/api/inventory/availability?bloodGroup={bg}&component={c}",
                    InventoryAvailability.class, bloodGroup, component);
        } catch (RestClientException | IllegalStateException e) {
            throw new InventoryUnavailableException("Inventory Service is unavailable: " + e.getMessage(), e);
        }
    }
}
