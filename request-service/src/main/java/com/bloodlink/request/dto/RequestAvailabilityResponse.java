package com.bloodlink.request.dto;

import com.bloodlink.request.client.InventoryAvailability;

/** A request combined with a live stock reading from Inventory Service. */
public record RequestAvailabilityResponse(
        Long requestId,
        String requestCode,
        Integer unitsRequested,
        long availableUnits,
        long awaitingScreeningUnits,
        boolean canBeFulfilled,
        InventoryAvailability inventory
) {
}
