package com.bloodlink.inventory.dto;

import jakarta.validation.constraints.NotNull;

/** Body of POST /api/inventory/units/{id}/screening. */
public record ScreeningResultRequest(@NotNull Boolean passed) {
}
