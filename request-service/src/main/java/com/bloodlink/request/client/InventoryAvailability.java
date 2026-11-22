package com.bloodlink.request.client;

import com.bloodlink.request.domain.BloodGroup;
import com.bloodlink.request.domain.ComponentType;

import java.time.Instant;

/** Local copy of the Inventory Service availability response (the REST contract). */
public record InventoryAvailability(
        BloodGroup bloodGroup,
        ComponentType component,
        long availableUnits,
        long awaitingScreeningUnits,
        Instant checkedAt
) {
}
