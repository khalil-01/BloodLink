package com.bloodlink.request.service;

import com.bloodlink.request.client.InventoryAvailability;
import com.bloodlink.request.client.InventoryClient;
import com.bloodlink.request.client.InventoryUnavailableException;
import com.bloodlink.request.domain.BloodRequest;
import com.bloodlink.request.domain.RequestStatus;
import com.bloodlink.request.dto.BloodRequestResponse;
import com.bloodlink.request.dto.CreateBloodRequestRequest;
import com.bloodlink.request.dto.RequestAvailabilityResponse;
import com.bloodlink.request.exception.NotFoundException;
import com.bloodlink.request.repository.BloodRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class BloodRequestService {

    private static final Logger log = LoggerFactory.getLogger(BloodRequestService.class);

    private final BloodRequestRepository repository;
    private final InventoryClient inventoryClient;

    public BloodRequestService(BloodRequestRepository repository, InventoryClient inventoryClient) {
        this.repository = repository;
        this.inventoryClient = inventoryClient;
    }

    @Transactional(readOnly = true)
    public List<BloodRequestResponse> findAll(RequestStatus status) {
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> status == null || r.getStatus() == status)
                .map(BloodRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BloodRequestResponse findById(Long id) {
        return BloodRequestResponse.from(get(id));
    }

    /**
     * Creates a request and records a stock snapshot read from Inventory Service.
     * If Inventory is down the request is still accepted (stockCheck = UNKNOWN),
     * because a hospital must never be blocked from submitting a request.
     */
    @Transactional
    public BloodRequestResponse create(CreateBloodRequestRequest in) {
        Long availableUnits = null;
        try {
            availableUnits = inventoryClient.getAvailability(in.bloodGroup(), in.component()).availableUnits();
        } catch (InventoryUnavailableException e) {
            log.warn("Saving request without stock snapshot: {}", e.getMessage());
        }
        BloodRequest request = new BloodRequest(newRequestCode(), in.hospitalName().trim(), in.requestedBy().trim(),
                in.patientReference(), in.bloodGroup(), in.component(), in.unitsRequested(), in.urgency(),
                in.requiredBy(), in.notes(), availableUnits);
        return BloodRequestResponse.from(repository.save(request));
    }

    /** Live stock check for an existing request (Request Service -> Inventory Service). */
    @Transactional(readOnly = true)
    public RequestAvailabilityResponse checkAvailability(Long id) {
        BloodRequest request = get(id);
        InventoryAvailability inv = inventoryClient.getAvailability(request.getBloodGroup(), request.getComponent());
        return new RequestAvailabilityResponse(request.getId(), request.getRequestCode(),
                request.getUnitsRequested(), inv.availableUnits(), inv.awaitingScreeningUnits(),
                inv.availableUnits() >= request.getUnitsRequested(), inv);
    }

    private BloodRequest get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Blood request " + id + " not found"));
    }

    private static String newRequestCode() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        return "REQ-" + date + "-" + suffix;
    }
}
