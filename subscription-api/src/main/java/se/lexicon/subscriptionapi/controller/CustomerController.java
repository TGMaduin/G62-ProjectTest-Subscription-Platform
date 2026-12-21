package se.lexicon.subscriptionapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import se.lexicon.subscriptionapi.dto.request.CustomerDetailRequest;
import se.lexicon.subscriptionapi.dto.request.CustomerRequest;
import se.lexicon.subscriptionapi.dto.response.CustomerResponse;
import se.lexicon.subscriptionapi.exception.ForbiddenOperationException;
import se.lexicon.subscriptionapi.service.CustomerService;

import java.util.List;

@Tag(name = "Customers", description = "Customer account management.")
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Register a new customer")
    public ResponseEntity<CustomerResponse> register(
            @Valid @RequestBody CustomerRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.register(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get own customer account or any account as admin")
    public ResponseEntity<CustomerResponse> findById(
            @PathVariable Long id,
            Authentication authentication) {

        CustomerResponse customer = customerService.findById(id);
        requireOwnerOrAdmin(customer, authentication);

        return ResponseEntity.ok(customer);
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Find own account by email or any account as admin")
    public ResponseEntity<CustomerResponse> findByEmail(
            @PathVariable String email,
            Authentication authentication) {

        CustomerResponse customer = customerService.findByEmail(email);
        requireOwnerOrAdmin(customer, authentication);

        return ResponseEntity.ok(customer);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all customers (admin only)")
    public ResponseEntity<List<CustomerResponse>> findAll() {

        return ResponseEntity.ok(customerService.findAll());
    }

    @PutMapping("/{id}/profile")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Update own profile or any profile as admin")
    public ResponseEntity<CustomerResponse> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody CustomerDetailRequest detailRequest,
            Authentication authentication) {

        CustomerResponse customer = customerService.findById(id);
        requireOwnerOrAdmin(customer, authentication);

        return ResponseEntity.ok(
                customerService.updateProfile(id, detailRequest)
        );
    }

    private void requireOwnerOrAdmin(
            CustomerResponse customer,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = customer.email().equals(authentication.getName());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenOperationException(
                    "Access to this customer account is forbidden"
            );
        }
    }
}