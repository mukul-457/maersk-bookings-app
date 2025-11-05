package com.maersk.bookings.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Booking creation response containing the booking reference")
public record BookResponseDto(
        @Schema(description = "Unique booking reference number", example = "957000001", pattern = "957\\d{6}")
        String bookingRef
) {}
