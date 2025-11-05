package com.maersk.bookings.dtos;

import com.maersk.bookings.validations.annotations.ValidRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Range;

@ValidRequest
public record BookRequestDto(
        @NotNull(message = "containerSize should not be null")
        int containerSize,
        @NotNull(message = "containerType should not be null")
        ContainerType containerType,
        @NotNull(message = "origin should not be null")
        @Size(min = 5, max = 20, message = "Origin must be 5-20 characters long")
        String origin,
        @NotNull(message = "destination should not be null")
        @Size(min = 5, max = 20, message = "Destination must be 5-20 characters long")
        String destination,
        @NotNull(message = "quantity should not be null")
        @Range(min = 1, max = 100, message = "Quantity must be between 1 and 100")
        int quantity,
        @NotNull(message = "timestamp should not be null")
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z",
                message = "Timestamp must be in ISO-8601 format (yyyy-MM-ddTHH:mm:ssZ)")
        String timestamp
) implements CheckAndBookRequestDto{
}
