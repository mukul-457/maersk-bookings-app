package com.maersk.bookings.services;


import com.maersk.bookings.dtos.ContainerType;
import com.maersk.bookings.entities.Booking;
import com.maersk.bookings.services.dtos.CheckExternalResponseDto;
import reactor.core.publisher.Mono;

public interface BookingsService {
    Mono<Booking> createNewBooking(int containerSize, ContainerType containerType,
                                   String origin, String destination,
                                   int quantity, String timestamp );
    Mono<CheckExternalResponseDto> checkAvailability(int containerSize, ContainerType containerType,
                                                     String origin, String destination,
                                                     int quantity);
}
