package com.bloodlink.inventory.domain;

/**
 * Lifecycle of a blood unit (F05, F06).
 * Key rule: only AVAILABLE units that have not expired can be allocated.
 * A unit AWAITING_SCREENING is never allocatable.
 */
public enum UnitStatus {
    AWAITING_SCREENING,
    AVAILABLE,
    RESERVED,
    ISSUED,
    DISCARDED
}
