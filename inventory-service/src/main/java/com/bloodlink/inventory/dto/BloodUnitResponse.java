package com.bloodlink.inventory.dto;

import com.bloodlink.inventory.domain.BloodGroup;
import com.bloodlink.inventory.domain.BloodUnit;
import com.bloodlink.inventory.domain.ComponentType;
import com.bloodlink.inventory.domain.UnitStatus;

import java.time.Instant;
import java.time.LocalDate;

public record BloodUnitResponse(
        Long id,
        String unitCode,
        BloodGroup bloodGroup,
        ComponentType component,
        Integer volumeMl,
        LocalDate collectionDate,
        LocalDate expiryDate,
        UnitStatus status,
        boolean allocatable,
        String storageLocation,
        Instant createdAt,
        Instant updatedAt
) {
    public static BloodUnitResponse from(BloodUnit unit, LocalDate today) {
        return new BloodUnitResponse(
                unit.getId(), unit.getUnitCode(), unit.getBloodGroup(), unit.getComponent(),
                unit.getVolumeMl(), unit.getCollectionDate(), unit.getExpiryDate(), unit.getStatus(),
                unit.isAllocatable(today), unit.getStorageLocation(), unit.getCreatedAt(), unit.getUpdatedAt());
    }
}
