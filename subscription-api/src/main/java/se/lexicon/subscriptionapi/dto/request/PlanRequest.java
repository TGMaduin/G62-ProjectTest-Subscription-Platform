package se.lexicon.subscriptionapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import se.lexicon.subscriptionapi.domain.constant.ServiceType;

import java.math.BigDecimal;

public record PlanRequest(

        @NotBlank(message = "Plan name is required")
        String name,

        @NotNull(message = "Service type is required")
        ServiceType serviceType,

        @NotNull(message = "Price is required")
        @PositiveOrZero(message = "Price must be zero or greater")
        BigDecimal price,

        @PositiveOrZero(message = "Data limit must be zero or greater")
        Integer dataLimit,

        @NotNull(message = "Operator ID is required")
        Long operatorId,

        @NotNull(message = "Active status is required")
        Boolean active
) {
}