package com.bloodlink.request.dto;

import com.bloodlink.request.domain.BloodGroup;
import com.bloodlink.request.domain.ComponentType;
import com.bloodlink.request.domain.Urgency;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Body of POST /api/requests (hospital request form, F07). */
public record CreateBloodRequestRequest(
        @NotBlank @Size(max = 120) String hospitalName,
        @NotBlank @Size(max = 80) String requestedBy,
        @Size(max = 60) String patientReference,
        @NotNull BloodGroup bloodGroup,
        @NotNull ComponentType component,
        @NotNull @Min(1) @Max(20) Integer unitsRequested,
        @NotNull Urgency urgency,
        @FutureOrPresent LocalDate requiredBy,
        @Size(max = 500) String notes
) {
}
