package com.bloodlink.request.domain;

/** Request lifecycle visible in the request queue (F08). */
public enum RequestStatus {
    SUBMITTED,
    UNDER_REVIEW,
    NEEDS_CLARIFICATION,
    APPROVED,
    FULFILLED,
    REJECTED,
    CANCELLED
}
