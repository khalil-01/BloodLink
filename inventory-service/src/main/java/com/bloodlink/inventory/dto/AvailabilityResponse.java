package com.bloodlink.inventory.dto;

import com.bloodlink.inventory.domain.BloodGroup;
import com.bloodlink.inventory.domain.ComponentType;

import java.time.Instant;

/**
 * Stock summary read by other services (e.g. Request Service).
 * availableUnits counts only allocatable units: AVAILABLE and not expired.
 * awaitingScreeningUnits are reported separately and are NOT allocatable.
 */
public record AvailabilityResponse(
        BloodGroup bloodGroup,
        ComponentType component,
        long availableUnits,
        long awaitingScreeningUnits,
        Instant checkedAt
) {
}
