package com.maersk.bookings.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Container availability check response")
public record CheckResponseDto(
        @Schema(description = "Whether containers are available for the requested route and quantity", example = "true")
        boolean available
) {}
