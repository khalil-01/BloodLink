package com.bloodlink.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "blood_units")
public class BloodUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String unitCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BloodGroup bloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComponentType component;

    @Column(nullable = false)
    private Integer volumeMl;

    @Column(nullable = false)
    private LocalDate collectionDate;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UnitStatus status;

    @Column(length = 60)
    private String storageLocation;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant updatedAt;

    protected BloodUnit() {
        // for JPA
    }

    public BloodUnit(String unitCode, BloodGroup bloodGroup, ComponentType component, Integer volumeMl,
                     LocalDate collectionDate, LocalDate expiryDate, String storageLocation) {
        this.unitCode = unitCode;
        this.bloodGroup = bloodGroup;
        this.component = component;
        this.volumeMl = volumeMl;
        this.collectionDate = collectionDate;
        this.expiryDate = expiryDate;
        this.storageLocation = storageLocation;
        // Every newly registered unit starts in quarantine until screening is recorded.
        this.status = UnitStatus.AWAITING_SCREENING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    /** A unit can be allocated only when screened, available and not expired. */
    public boolean isAllocatable(LocalDate today) {
        return status == UnitStatus.AVAILABLE && !expiryDate.isBefore(today);
    }

    public void recordScreeningResult(boolean passed) {
        if (status != UnitStatus.AWAITING_SCREENING) {
            throw new IllegalStateException(
                    "Screening can only be recorded for a unit awaiting screening; current status is " + status);
        }
        this.status = passed ? UnitStatus.AVAILABLE : UnitStatus.DISCARDED;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getUnitCode() { return unitCode; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public ComponentType getComponent() { return component; }
    public Integer getVolumeMl() { return volumeMl; }
    public LocalDate getCollectionDate() { return collectionDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public UnitStatus getStatus() { return status; }
    public String getStorageLocation() { return storageLocation; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
