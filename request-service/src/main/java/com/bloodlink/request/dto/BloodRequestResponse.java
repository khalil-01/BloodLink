package com.bloodlink.request.dto;

import com.bloodlink.request.domain.BloodGroup;
import com.bloodlink.request.domain.BloodRequest;
import com.bloodlink.request.domain.ComponentType;
import com.bloodlink.request.domain.RequestStatus;
import com.bloodlink.request.domain.Urgency;

import java.time.Instant;
import java.time.LocalDate;

/**
 * stockCheck: SUFFICIENT / INSUFFICIENT based on Inventory at submission,
 * or UNKNOWN if Inventory Service could not be reached.
 */
public record BloodRequestResponse(
        Long id,
        String requestCode,
        String hospitalName,
        String requestedBy,
        String patientReference,
        BloodGroup bloodGroup,
        ComponentType component,
        Integer unitsRequested,
        Urgency urgency,
        LocalDate requiredBy,
        String notes,
        RequestStatus status,
        Long availableUnitsAtSubmission,
        String stockCheck,
        Instant createdAt
) {
    public static BloodRequestResponse from(BloodRequest r) {
        String stockCheck;
        if (r.getAvailableUnitsAtSubmission() == null) {
            stockCheck = "UNKNOWN";
        } else if (r.getAvailableUnitsAtSubmission() >= r.getUnitsRequested()) {
            stockCheck = "SUFFICIENT";
        } else {
            stockCheck = "INSUFFICIENT";
        }
        return new BloodRequestResponse(r.getId(), r.getRequestCode(), r.getHospitalName(), r.getRequestedBy(),
                r.getPatientReference(), r.getBloodGroup(), r.getComponent(), r.getUnitsRequested(),
                r.getUrgency(), r.getRequiredBy(), r.getNotes(), r.getStatus(),
                r.getAvailableUnitsAtSubmission(), stockCheck, r.getCreatedAt());
    }
}
