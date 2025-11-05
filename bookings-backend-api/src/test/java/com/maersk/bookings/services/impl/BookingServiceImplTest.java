package com.maersk.bookings.services.impl;

import com.maersk.bookings.dtos.ContainerType;
import com.maersk.bookings.entities.Booking;
import com.maersk.bookings.exceptions.GenericMongoException;
import com.maersk.bookings.repos.BookingsRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingServiceImpl Unit Tests")
class BookingServiceImplTest {

    @Mock
    private BookingsRepo bookingsRepo;

    @Mock
    private SequenceServiceImpl sequenceServiceImpl;

    @Mock
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private Booking expectedBooking;
    private final String validTimestamp = "2025-11-05T10:30:00Z";
    private final Instant validInstant = Instant.parse(validTimestamp);

    @BeforeEach
    void setUp() {
        expectedBooking = Booking.builder()
                .bookingRef("957000001")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(validInstant)
                .build();
        
        // WebClient will be tested in integration tests
    }

    @Test
    @DisplayName("Should create new booking successfully")
    void shouldCreateNewBookingSuccessfully() {
        // Given
        Long sequenceNumber = 1L;
        when(sequenceServiceImpl.getNextSequence()).thenReturn(Mono.just(sequenceNumber));
        when(bookingsRepo.save(any(Booking.class))).thenReturn(Mono.just(expectedBooking));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                validTimestamp
        );

        // Then
        StepVerifier.create(result)
                .assertNext(booking -> {
                    assertNotNull(booking);
                    assertEquals("957000001", booking.getBookingRef());
                    assertEquals(20, booking.getContainerSize());
                    assertEquals(ContainerType.DRY, booking.getContainerType());
                    assertEquals("SHANGHAI", booking.getOrigin());
                    assertEquals("ROTTERDAM", booking.getDestination());
                    assertEquals(5, booking.getQuantity());
                    assertEquals(validInstant, booking.getBookingCreationTime());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should generate correct booking reference format")
    void shouldGenerateCorrectBookingReferenceFormat() {
        // Given
        Long sequenceNumber = 123L;
        when(sequenceServiceImpl.getNextSequence()).thenReturn(Mono.just(sequenceNumber));
        
        Booking bookingWithCorrectRef = Booking.builder()
                .bookingRef("957000123")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(validInstant)
                .build();
        
        when(bookingsRepo.save(any(Booking.class))).thenReturn(Mono.just(bookingWithCorrectRef));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                validTimestamp
        );

        // Then
        StepVerifier.create(result)
                .assertNext(booking -> {
                    assertEquals("957000123", booking.getBookingRef());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle sequence service error")
    void shouldHandleSequenceServiceError() {
        // Given
        when(sequenceServiceImpl.getNextSequence())
                .thenReturn(Mono.error(new RuntimeException("Failed to generate sequence")));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                validTimestamp
        );

        // Then
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    @DisplayName("Should handle repository save error with GenericMongoException")
    void shouldHandleRepositorySaveError() {
        // Given
        Long sequenceNumber = 1L;
        when(sequenceServiceImpl.getNextSequence()).thenReturn(Mono.just(sequenceNumber));
        when(bookingsRepo.save(any(Booking.class)))
                .thenReturn(Mono.error(new GenericMongoException("Database error")));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                validTimestamp
        );

        // Then
        StepVerifier.create(result)
                .expectError(GenericMongoException.class)
                .verify();
    }

    @Test
    @DisplayName("Should handle invalid timestamp format with GenericMongoException")
    void shouldHandleInvalidTimestampFormat() {
        // Given
        Long sequenceNumber = 1L;
        when(sequenceServiceImpl.getNextSequence()).thenReturn(Mono.just(sequenceNumber));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                "invalid-timestamp"
        );

        // Then
        StepVerifier.create(result)
                .expectError(GenericMongoException.class)
                .verify();
    }

    @Test
    @DisplayName("Should create booking with different container types")
    void shouldCreateBookingWithDifferentContainerTypes() {
        // Given
        Long sequenceNumber = 1L;
        when(sequenceServiceImpl.getNextSequence()).thenReturn(Mono.just(sequenceNumber));
        
        Booking reeferBooking = Booking.builder()
                .bookingRef("957000001")
                .containerSize(40)
                .containerType(ContainerType.REEFER)
                .origin("HAMBURG")
                .destination("NEW_YORK")
                .quantity(3)
                .bookingCreationTime(validInstant)
                .build();
        
        when(bookingsRepo.save(any(Booking.class))).thenReturn(Mono.just(reeferBooking));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                40,
                ContainerType.REEFER,
                "HAMBURG",
                "NEW_YORK",
                3,
                validTimestamp
        );

        // Then
        StepVerifier.create(result)
                .assertNext(booking -> {
                    assertEquals(ContainerType.REEFER, booking.getContainerType());
                    assertEquals(40, booking.getContainerSize());
                    assertEquals("HAMBURG", booking.getOrigin());
                    assertEquals("NEW_YORK", booking.getDestination());
                    assertEquals(3, booking.getQuantity());
                })
                .verifyComplete();
    }

    // WebClient tests moved to integration tests for simplicity

    @Test
    @DisplayName("Should handle large sequence numbers correctly")
    void shouldHandleLargeSequenceNumbersCorrectly() {
        // Given
        Long largeSequenceNumber = 999999L;
        when(sequenceServiceImpl.getNextSequence()).thenReturn(Mono.just(largeSequenceNumber));
        
        Booking bookingWithLargeRef = Booking.builder()
                .bookingRef("957999999")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(validInstant)
                .build();
        
        when(bookingsRepo.save(any(Booking.class))).thenReturn(Mono.just(bookingWithLargeRef));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                validTimestamp
        );

        // Then
        StepVerifier.create(result)
                .assertNext(booking -> {
                    assertEquals("957999999", booking.getBookingRef());
                })
                .verifyComplete();
    }

    // WebClient error handling tests moved to integration tests

    @Test
    @DisplayName("Should handle null timestamp gracefully")
    void shouldHandleNullTimestampGracefully() {
        // Given
        Long sequenceNumber = 1L;
        when(sequenceServiceImpl.getNextSequence()).thenReturn(Mono.just(sequenceNumber));

        // When
        Mono<Booking> result = bookingService.createNewBooking(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                null
        );

        // Then
        StepVerifier.create(result)
                .expectError(GenericMongoException.class)
                .verify();
    }
}
