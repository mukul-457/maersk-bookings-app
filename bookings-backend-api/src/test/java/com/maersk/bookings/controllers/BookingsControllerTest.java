package com.maersk.bookings.controllers;

import com.maersk.bookings.dtos.*;
import com.maersk.bookings.entities.Booking;
import com.maersk.bookings.services.BookingsService;
import com.maersk.bookings.services.dtos.CheckExternalResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingsController Unit Tests")
class BookingsControllerTest {

    @Mock
    private BookingsService bookingsService;

    @InjectMocks
    private BookingsController bookingsController;

    private CheckRequestDto checkRequestDto;
    private BookRequestDto bookRequestDto;
    private Booking mockBooking;
    private CheckExternalResponseDto mockCheckResponse;

    @BeforeEach
    void setUp() {
        checkRequestDto = new CheckRequestDto(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5
        );

        bookRequestDto = new BookRequestDto(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                "2025-11-05T10:30:00Z"
        );

        mockBooking = Booking.builder()
                .bookingRef("957000001")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(Instant.parse("2025-11-05T10:30:00Z"))
                .build();

        mockCheckResponse = new CheckExternalResponseDto(10);
    }

    @Test
    @DisplayName("Should check availability successfully")
    void shouldCheckAvailabilitySuccessfully() {
        // Given
        when(bookingsService.checkAvailability(
                eq(20),
                eq(ContainerType.DRY),
                eq("SHANGHAI"),
                eq("ROTTERDAM"),
                eq(5)
        )).thenReturn(Mono.just(mockCheckResponse));

        // When
        Mono<CheckResponseDto> result = bookingsController.checkAvailability(checkRequestDto);

        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertNotNull(response);
                    assertTrue(response.available());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle availability check error")
    void shouldHandleAvailabilityCheckError() {
        // Given
        when(bookingsService.checkAvailability(
                anyInt(),
                any(ContainerType.class),
                anyString(),
                anyString(),
                anyInt()
        )).thenReturn(Mono.error(new RuntimeException("Service unavailable")));

        // When
        Mono<CheckResponseDto> result = bookingsController.checkAvailability(checkRequestDto);

        // Then
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    @DisplayName("Should create booking successfully")
    void shouldCreateBookingSuccessfully() {
        // Given
        when(bookingsService.createNewBooking(
                eq(20),
                eq(ContainerType.DRY),
                eq("SHANGHAI"),
                eq("ROTTERDAM"),
                eq(5),
                eq("2025-11-05T10:30:00Z")
        )).thenReturn(Mono.just(mockBooking));

        // When
        Mono<BookResponseDto> result = bookingsController.createBooking(bookRequestDto);

        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals("957000001", response.bookingRef());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle booking creation error")
    void shouldHandleBookingCreationError() {
        // Given
        when(bookingsService.createNewBooking(
                anyInt(),
                any(ContainerType.class),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        )).thenReturn(Mono.error(new RuntimeException("Failed to create booking")));

        // When
        Mono<BookResponseDto> result = bookingsController.createBooking(bookRequestDto);

        // Then
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    @DisplayName("Should handle null request for availability check")
    void shouldHandleNullRequestForAvailabilityCheck() {
        // Given
        CheckRequestDto nullRequest = null;

        // When & Then
        assertThrows(NullPointerException.class, () -> {
            bookingsController.checkAvailability(nullRequest);
        });
    }

    @Test
    @DisplayName("Should handle null request for booking creation")
    void shouldHandleNullRequestForBookingCreation() {
        // Given
        BookRequestDto nullRequest = null;

        // When & Then
        assertThrows(NullPointerException.class, () -> {
            bookingsController.createBooking(nullRequest);
        });
    }

    @Test
    @DisplayName("Should map check request parameters correctly")
    void shouldMapCheckRequestParametersCorrectly() {
        // Given
        CheckRequestDto customRequest = new CheckRequestDto(
                40,
                ContainerType.REEFER,
                "HAMBURG",
                "NEW_YORK",
                10
        );

        when(bookingsService.checkAvailability(40, ContainerType.REEFER, "HAMBURG", "NEW_YORK", 10))
                .thenReturn(Mono.just(mockCheckResponse));

        // When
        Mono<CheckResponseDto> result = bookingsController.checkAvailability(customRequest);

        // Then
        StepVerifier.create(result)
                .assertNext(response -> assertNotNull(response))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should map booking request parameters correctly")
    void shouldMapBookingRequestParametersCorrectly() {
        // Given
        BookRequestDto customRequest = new BookRequestDto(
                40,
                ContainerType.REEFER,
                "HAMBURG",
                "NEW_YORK",
                10,
                "2025-12-01T15:45:00Z"
        );

        Booking customBooking = Booking.builder()
                .bookingRef("957000002")
                .containerSize(40)
                .containerType(ContainerType.REEFER)
                .origin("HAMBURG")
                .destination("NEW_YORK")
                .quantity(10)
                .bookingCreationTime(Instant.parse("2025-12-01T15:45:00Z"))
                .build();

        when(bookingsService.createNewBooking(40, ContainerType.REEFER, "HAMBURG", "NEW_YORK", 10, "2025-12-01T15:45:00Z"))
                .thenReturn(Mono.just(customBooking));

        // When
        Mono<BookResponseDto> result = bookingsController.createBooking(customRequest);

        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals("957000002", response.bookingRef());
                })
                .verifyComplete();
    }
}
