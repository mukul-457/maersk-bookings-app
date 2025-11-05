package com.maersk.bookings.dtos;

import com.maersk.bookings.validations.annotations.ValidRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Range;

@ValidRequest
@Schema(description = "Container availability check request")
public record CheckRequestDto(
        @NotNull(message = "containerSize should not be null")
        @Schema(description = "Size of the container", example = "20", minimum = "1")
        int containerSize,
        @NotNull(message = "containerType should not be null")
        @Schema(description = "Type of container", example = "DRY", allowableValues = {"DRY", "REEFER"})
        ContainerType containerType,
        @NotNull
        @Size(min = 5, max = 20, message = "Origin must be between 5 and 20 characters")
        @Pattern(regexp = "^[A-Z_]+$", message = "Origin must contain only uppercase letters and underscores")
        @NotNull(message = "origin should not be null")
        @Schema(description = "Origin port code (uppercase letters and underscores only)", example = "SHANGHAI", minLength = 5, maxLength = 20)
        String origin,
        @NotNull
        @Size(min = 5, max = 20, message = "Destination must be between 5 and 20 characters")
        @Pattern(regexp = "^[A-Z_]+$", message = "Destination must contain only uppercase letters and underscores")
        @Schema(description = "Destination port code (uppercase letters and underscores only)", example = "ROTTERDAM", minLength = 5, maxLength = 20)
        String destination,
        @Range(min = 1, max = 100, message = "Quantity must be between 1 and 100")
        @NotNull(message = "quantity should not be null")
        @Schema(description = "Number of containers to check availability for", example = "5", minimum = "1", maximum = "100")
        int quantity
) implements CheckAndBookRequestDto
{ }
