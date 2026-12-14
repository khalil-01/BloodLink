package com.bloodlink.inventory.dto;

import com.bloodlink.inventory.domain.BloodGroup;
import com.bloodlink.inventory.domain.ComponentType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Body of POST /api/inventory/units (registering a collected unit, F05). */
public record CreateBloodUnitRequest(
        @NotBlank @Size(max = 40) String unitCode,
        @NotNull BloodGroup bloodGroup,
        @NotNull ComponentType component,
        @NotNull @Min(50) @Max(600) Integer volumeMl,
        @NotNull @PastOrPresent LocalDate collectionDate,
        @NotNull LocalDate expiryDate,
        @Size(max = 60) String storageLocation
) {
    public CreateBloodUnitRequest {
        // Validate, look up and persist the same bag label.
        if (unitCode != null) {
            unitCode = unitCode.strip();
        }
    }
}
