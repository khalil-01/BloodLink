package com.bloodlink.request.web;

import com.bloodlink.request.domain.RequestStatus;
import com.bloodlink.request.dto.BloodRequestResponse;
import com.bloodlink.request.dto.CreateBloodRequestRequest;
import com.bloodlink.request.dto.RequestAvailabilityResponse;
import com.bloodlink.request.service.BloodRequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class BloodRequestController {

    private final BloodRequestService service;

    public BloodRequestController(BloodRequestService service) {
        this.service = service;
    }

    /** Read: request queue, newest first, optional status filter (F08). */
    @GetMapping
    public List<BloodRequestResponse> list(@RequestParam(required = false) RequestStatus status) {
        return service.findAll(status);
    }

    /** Read: one request by id. */
    @GetMapping("/{id}")
    public BloodRequestResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    /** Create: submit a hospital blood request (F07); stock is read from Inventory Service. */
    @PostMapping
    public ResponseEntity<BloodRequestResponse> create(@Valid @RequestBody CreateBloodRequestRequest request) {
        BloodRequestResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Read across services: live stock for this request, fetched from Inventory Service. */
    @GetMapping("/{id}/availability")
    public RequestAvailabilityResponse availability(@PathVariable Long id) {
        return service.checkAvailability(id);
    }
}
