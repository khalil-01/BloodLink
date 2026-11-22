package com.bloodlink.request.domain;

/**
 * Same values as the Inventory Service enum. Each service keeps its own copy,
 * so the shared vocabulary is a contract between services, not a shared library.
 */
public enum BloodGroup {
    A_POS, A_NEG, B_POS, B_NEG, AB_POS, AB_NEG, O_POS, O_NEG
}
