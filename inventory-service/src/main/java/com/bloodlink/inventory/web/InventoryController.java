package com.bloodlink.inventory.web;

import com.bloodlink.inventory.domain.BloodGroup;
import com.bloodlink.inventory.domain.ComponentType;
import com.bloodlink.inventory.domain.UnitStatus;
import com.bloodlink.inventory.dto.AvailabilityResponse;
import com.bloodlink.inventory.dto.BloodUnitResponse;
import com.bloodlink.inventory.dto.CreateBloodUnitRequest;
import com.bloodlink.inventory.dto.ScreeningResultRequest;
import com.bloodlink.inventory.service.InventoryService;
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
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    /** Read: list units, optionally filtered (F06 inventory search). */
    @GetMapping("/units")
    public List<BloodUnitResponse> listUnits(@RequestParam(required = false) BloodGroup bloodGroup,
                                             @RequestParam(required = false) ComponentType component,
                                             @RequestParam(required = false) UnitStatus status) {
        return service.findUnits(bloodGroup, component, status);
    }

    /** Read: one unit by id. */
    @GetMapping("/units/{id}")
    public BloodUnitResponse getUnit(@PathVariable Long id) {
        return service.findUnit(id);
    }

    /** Create: register a collected unit; it starts as AWAITING_SCREENING (F05). */
    @PostMapping("/units")
    public ResponseEntity<BloodUnitResponse> createUnit(@Valid @RequestBody CreateBloodUnitRequest request) {
        BloodUnitResponse created = service.createUnit(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Record the screening result: passed -> AVAILABLE, failed -> DISCARDED. */
    @PostMapping("/units/{id}/screening")
    public BloodUnitResponse recordScreening(@PathVariable Long id,
                                             @Valid @RequestBody ScreeningResultRequest request) {
        return service.recordScreening(id, request.passed());
    }

    /** Read: allocatable stock for one blood group + component. Called by Request Service. */
    @GetMapping("/availability")
    public AvailabilityResponse availability(@RequestParam BloodGroup bloodGroup,
                                             @RequestParam ComponentType component) {
        return service.availability(bloodGroup, component);
    }
}
