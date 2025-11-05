package com.maersk.bookings.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type of container for shipping", allowableValues = {"DRY", "REEFER"})
public enum ContainerType {
    @Schema(description = "Dry container for general cargo")
    DRY,
    @Schema(description = "Refrigerated container for temperature-controlled cargo")
    REEFER
}
