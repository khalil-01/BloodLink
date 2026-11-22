package com.bloodlink.request.domain;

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
@Table(name = "blood_requests")
public class BloodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String requestCode;

    @Column(nullable = false, length = 120)
    private String hospitalName;

    @Column(nullable = false, length = 80)
    private String requestedBy;

    @Column(length = 60)
    private String patientReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BloodGroup bloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComponentType component;

    @Column(nullable = false)
    private Integer unitsRequested;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Urgency urgency;

    private LocalDate requiredBy;

    @Column(length = 500)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private RequestStatus status;

    /** Allocatable units reported by Inventory Service at submission; null if it was unreachable. */
    private Long availableUnitsAtSubmission;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected BloodRequest() {
        // for JPA
    }

    public BloodRequest(String requestCode, String hospitalName, String requestedBy, String patientReference,
                        BloodGroup bloodGroup, ComponentType component, Integer unitsRequested, Urgency urgency,
                        LocalDate requiredBy, String notes, Long availableUnitsAtSubmission) {
        this.requestCode = requestCode;
        this.hospitalName = hospitalName;
        this.requestedBy = requestedBy;
        this.patientReference = patientReference;
        this.bloodGroup = bloodGroup;
        this.component = component;
        this.unitsRequested = unitsRequested;
        this.urgency = urgency;
        this.requiredBy = requiredBy;
        this.notes = notes;
        this.availableUnitsAtSubmission = availableUnitsAtSubmission;
        // Allocation is staff-approved (F09), so every new request starts in the queue.
        this.status = RequestStatus.SUBMITTED;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getRequestCode() { return requestCode; }
    public String getHospitalName() { return hospitalName; }
    public String getRequestedBy() { return requestedBy; }
    public String getPatientReference() { return patientReference; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public ComponentType getComponent() { return component; }
    public Integer getUnitsRequested() { return unitsRequested; }
    public Urgency getUrgency() { return urgency; }
    public LocalDate getRequiredBy() { return requiredBy; }
    public String getNotes() { return notes; }
    public RequestStatus getStatus() { return status; }
    public Long getAvailableUnitsAtSubmission() { return availableUnitsAtSubmission; }
    public Instant getCreatedAt() { return createdAt; }
}
