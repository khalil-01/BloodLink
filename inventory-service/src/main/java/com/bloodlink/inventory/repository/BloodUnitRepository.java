package com.bloodlink.inventory.repository;

import com.bloodlink.inventory.domain.BloodGroup;
import com.bloodlink.inventory.domain.BloodUnit;
import com.bloodlink.inventory.domain.ComponentType;
import com.bloodlink.inventory.domain.UnitStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BloodUnitRepository extends JpaRepository<BloodUnit, Long> {

    boolean existsByUnitCode(String unitCode);

    /** All units, soonest-expiring first (first-expiry-first-out). */
    List<BloodUnit> findAllByOrderByExpiryDateAsc();

    long countByBloodGroupAndComponentAndStatusAndExpiryDateGreaterThanEqual(
            BloodGroup bloodGroup, ComponentType component, UnitStatus status, LocalDate date);

    long countByBloodGroupAndComponentAndStatus(BloodGroup bloodGroup, ComponentType component, UnitStatus status);
}
