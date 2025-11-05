package com.maersk.bookings.dtos;

import com.maersk.bookings.validations.annotations.ValidRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Range;

@ValidRequest
@Schema(description = "Container booking request with all required details")
public record BookRequestDto(
        @NotNull(message = "containerSize should not be null")
        @Range(min = 20, max = 40, message = "Container size must be 20 or 40 feet")
        @Schema(description = "Container size in feet", example = "20", allowableValues = {"20", "40"})
        int containerSize,
        @NotNull(message = "containerType should not be null")
        @Schema(description = "Type of container", example = "DRY", allowableValues = {"DRY", "REEFER"})
        ContainerType containerType,
        @NotNull(message = "origin should not be null")
        @Size(min = 5, max = 20, message = "Origin must be between 5 and 20 characters")
        @Pattern(regexp = "^[A-Z_]+$", message = "Origin must contain only uppercase letters and underscores")
        @Schema(description = "Origin port code (uppercase letters and underscores only)", example = "SHANGHAI", minLength = 5, maxLength = 20)
        String origin,
        @NotNull(message = "destination should not be null")
        @Size(min = 5, max = 20, message = "Destination must be 5-20 characters long")
        @Schema(description = "Destination port code", example = "ROTTERDAM", minLength = 5, maxLength = 20)
        String destination,
        @NotNull(message = "quantity should not be null")
        @Range(min = 1, max = 100, message = "Quantity must be between 1 and 100")
        @Schema(description = "Number of containers to book", example = "5", minimum = "1")
        int quantity,
        @NotNull(message = "timestamp should not be null")
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z",
                message = "Timestamp must be in ISO-8601 format (yyyy-MM-ddTHH:mm:ssZ)")
        @Schema(description = "Booking timestamp in ISO-8601 format", example = "2025-11-05T10:30:00Z", pattern = "yyyy-MM-ddTHH:mm:ssZ")
        String timestamp
) implements CheckAndBookRequestDto{
}
