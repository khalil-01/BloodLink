package com.bloodlink.inventory.service;

import com.bloodlink.inventory.domain.BloodGroup;
import com.bloodlink.inventory.domain.BloodUnit;
import com.bloodlink.inventory.domain.ComponentType;
import com.bloodlink.inventory.domain.UnitStatus;
import com.bloodlink.inventory.dto.AvailabilityResponse;
import com.bloodlink.inventory.dto.BloodUnitResponse;
import com.bloodlink.inventory.dto.CreateBloodUnitRequest;
import com.bloodlink.inventory.exception.BusinessRuleException;
import com.bloodlink.inventory.exception.NotFoundException;
import com.bloodlink.inventory.repository.BloodUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class InventoryService {

    private final BloodUnitRepository repository;
    private final Clock clock;

    public InventoryService(BloodUnitRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<BloodUnitResponse> findUnits(BloodGroup bloodGroup, ComponentType component, UnitStatus status) {
        LocalDate today = LocalDate.now(clock);
        return repository.findAllByOrderByExpiryDateAsc().stream()
                .filter(u -> bloodGroup == null || u.getBloodGroup() == bloodGroup)
                .filter(u -> component == null || u.getComponent() == component)
                .filter(u -> status == null || u.getStatus() == status)
                .map(u -> BloodUnitResponse.from(u, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public BloodUnitResponse findUnit(Long id) {
        return BloodUnitResponse.from(getUnit(id), LocalDate.now(clock));
    }

    @Transactional
    public BloodUnitResponse createUnit(CreateBloodUnitRequest request) {
        if (repository.existsByUnitCode(request.unitCode())) {
            throw new BusinessRuleException("A unit with code " + request.unitCode() + " already exists");
        }
        if (!request.expiryDate().isAfter(request.collectionDate())) {
            throw new BusinessRuleException("expiryDate must be after collectionDate");
        }
        BloodUnit unit = new BloodUnit(request.unitCode().trim(), request.bloodGroup(), request.component(),
                request.volumeMl(), request.collectionDate(), request.expiryDate(), request.storageLocation());
        return BloodUnitResponse.from(repository.save(unit), LocalDate.now(clock));
    }

    @Transactional
    public BloodUnitResponse recordScreening(Long id, boolean passed) {
        BloodUnit unit = getUnit(id);
        try {
            unit.recordScreeningResult(passed);
        } catch (IllegalStateException e) {
            throw new BusinessRuleException(e.getMessage());
        }
        return BloodUnitResponse.from(unit, LocalDate.now(clock));
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse availability(BloodGroup bloodGroup, ComponentType component) {
        LocalDate today = LocalDate.now(clock);
        long available = repository.countByBloodGroupAndComponentAndStatusAndExpiryDateGreaterThanEqual(
                bloodGroup, component, UnitStatus.AVAILABLE, today);
        long awaiting = repository.countByBloodGroupAndComponentAndStatus(
                bloodGroup, component, UnitStatus.AWAITING_SCREENING);
        return new AvailabilityResponse(bloodGroup, component, available, awaiting, Instant.now(clock));
    }

    private BloodUnit getUnit(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Blood unit " + id + " not found"));
    }
}
