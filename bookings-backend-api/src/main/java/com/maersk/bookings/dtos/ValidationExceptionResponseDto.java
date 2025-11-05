package com.maersk.bookings.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public record ValidationExceptionResponseDto(
        String message,
        @JsonProperty("Invalid fields")
        Map<String, String> fieldErrors
) {
    public static ValidationExceptionResponseDto of(String message, Map<String,String> fieldErrors){
        return  new ValidationExceptionResponseDto(message, fieldErrors);
    }
}
