package com.maersk.bookings.dtos;

import com.maersk.bookings.validations.annotations.ValidRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Range;

@ValidRequest
public record CheckRequestDto(
        @NotNull(message = "containerSize should not be null")
        int containerSize,
        @NotNull(message = "containerType should not be null")
        ContainerType containerType,
        @NotNull
        @Size(min = 5, max = 20, message = "origin length should be in range 5 to 20")
        String origin,
        @Size(min = 5, max = 20, message = "destination range should be in range 5 to 20")
        String destination,
        @Range(min = 1, max = 100, message = "quantity should be in range 1 to 100")
        int quantity
        ) implements CheckAndBookRequestDto
{ }
