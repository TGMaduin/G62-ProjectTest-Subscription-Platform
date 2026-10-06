package se.lexicon.subscriptionapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.lexicon.subscriptionapi.domain.constant.ServiceType;
import se.lexicon.subscriptionapi.dto.request.PlanRequest;
import se.lexicon.subscriptionapi.dto.response.PlanResponse;
import se.lexicon.subscriptionapi.service.PlanService;

import java.util.List;

@Tag(name = "Plans", description = "Subscription plan endpoints.")
@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PlanController {

    private final PlanService planService;

    @PostMapping
    @Operation(
            summary = "Create plan",
            description = "Requires JWT.\n\nRoles: ADMIN"
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> create(
            @Valid @RequestBody PlanRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(planService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get plan by ID",
            description = "Requires JWT.\n\nRoles: USER, ADMIN"
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<PlanResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(planService.findById(id));
    }

    @GetMapping
    @Operation(
            summary = "Get all plans",
            description = "Returns all plans, including inactive plans. Requires ADMIN."
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PlanResponse>> findAll() {
        return ResponseEntity.ok(planService.findAll());
    }

    @GetMapping("/active")
    @Operation(
            summary = "Get active plans",
            description = "Requires JWT.\n\nRoles: USER, ADMIN"
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<PlanResponse>> findActive() {
        return ResponseEntity.ok(planService.findActive());
    }

    @GetMapping("/active/service-type/{serviceType}")
    @Operation(
            summary = "Get active plans by service type",
            description = "Requires JWT.\n\nRoles: USER, ADMIN"
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<PlanResponse>> findActiveByServiceType(
            @PathVariable ServiceType serviceType) {

        return ResponseEntity.ok(
                planService.findActiveByServiceType(serviceType)
        );
    }

    @GetMapping("/operator/{operatorId}")
    @Operation(
            summary = "Get active plans by operator",
            description = "Returns active plans belonging to a specific operator."
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<PlanResponse>> findActiveByOperatorId(
            @PathVariable Long operatorId) {

        return ResponseEntity.ok(
                planService.findActiveByOperatorId(operatorId)
        );
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update plan",
            description = "Requires JWT.\n\nRoles: ADMIN"
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PlanRequest request) {

        return ResponseEntity.ok(
                planService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete plan",
            description = "Requires JWT.\n\nRoles: ADMIN"
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        planService.delete(id);
        return ResponseEntity.noContent().build();
    }
}