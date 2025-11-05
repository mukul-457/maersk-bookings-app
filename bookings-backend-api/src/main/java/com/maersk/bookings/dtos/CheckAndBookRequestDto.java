package com.maersk.bookings.dtos;

public interface CheckAndBookRequestDto {
    int containerSize();
    ContainerType containerType();
    String origin();
    String destination();
}
