package se.lexicon.subscriptionapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import se.lexicon.subscriptionapi.dto.request.ChangePlanRequest;
import se.lexicon.subscriptionapi.dto.request.SubscriptionRequest;
import se.lexicon.subscriptionapi.dto.response.SubscriptionResponse;
import se.lexicon.subscriptionapi.service.SubscriptionService;

import java.util.List;

@Tag(name = "Subscriptions", description = "Subscription management endpoints.")
@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @Operation(
            summary = "Create subscription",
            description = "Creates a subscription for the authenticated customer."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionResponse> create(
            @Valid @RequestBody SubscriptionRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.create(
                        authentication.getName(),
                        request
                ));
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get my subscriptions",
            description = "Returns subscriptions belonging to the authenticated customer."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<SubscriptionResponse>> findMine(
            Authentication authentication) {

        return ResponseEntity.ok(
                subscriptionService.findByCustomerEmail(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/me/active")
    @Operation(
            summary = "Get my active subscriptions",
            description = "Returns active subscriptions belonging to the authenticated customer."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<SubscriptionResponse>> findMyActive(
            Authentication authentication) {

        return ResponseEntity.ok(
                subscriptionService.findActiveByCustomerEmail(
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel subscription",
            description = "Cancels a subscription belonging to the authenticated customer."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionResponse> cancel(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                subscriptionService.cancel(
                        id,
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/{id}/plan")
    @Operation(
            summary = "Change subscription plan",
            description = "Changes the plan for a subscription belonging to the authenticated customer."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SubscriptionResponse> changePlan(
            @PathVariable Long id,
            @Valid @RequestBody ChangePlanRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                subscriptionService.changePlan(
                        id,
                        request.planId(),
                        authentication.getName()
                )
        );
    }
}