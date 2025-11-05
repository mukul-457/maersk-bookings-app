package com.maersk.bookings.services.dtos;

import com.maersk.bookings.dtos.ContainerType;

public record CheckExternalRequestDto(
        int containerSize,
        ContainerType containerType,
        String origin,
        String destination,
        int quantity
) {
}
