package com.maersk.bookings.entities;

import com.maersk.bookings.dtos.ContainerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Booking Entity Unit Tests")
class BookingTest {

    private Booking validBooking;
    private final Instant testInstant = Instant.parse("2025-11-05T10:30:00Z");

    @BeforeEach
    void setUp() {
        validBooking = Booking.builder()
                .bookingRef("957000001")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(testInstant)
                .build();
    }

    @Test
    @DisplayName("Should create booking with all fields")
    void shouldCreateBookingWithAllFields() {
        // Then
        assertEquals("957000001", validBooking.getBookingRef());
        assertEquals(20, validBooking.getContainerSize());
        assertEquals(ContainerType.DRY, validBooking.getContainerType());
        assertEquals("SHANGHAI", validBooking.getOrigin());
        assertEquals("ROTTERDAM", validBooking.getDestination());
        assertEquals(5, validBooking.getQuantity());
        assertEquals(testInstant, validBooking.getBookingCreationTime());
    }

    // Validation tests removed - validation is now handled in DTOs

    @Test
    @DisplayName("Should create booking with different container types")
    void shouldCreateBookingWithDifferentContainerTypes() {
        // Given
        Booking reeferBooking = Booking.builder()
                .bookingRef("957000002")
                .containerSize(40)
                .containerType(ContainerType.REEFER)
                .origin("HAMBURG")
                .destination("NEW_YORK")
                .quantity(3)
                .bookingCreationTime(testInstant)
                .build();

        // Then
        assertEquals(ContainerType.REEFER, reeferBooking.getContainerType());
        assertEquals(40, reeferBooking.getContainerSize());
        assertEquals("HAMBURG", reeferBooking.getOrigin());
        assertEquals("NEW_YORK", reeferBooking.getDestination());
    }

    @Test
    @DisplayName("Should handle different container sizes")
    void shouldHandleDifferentContainerSizes() {
        // Given
        Booking booking40ft = Booking.builder()
                .bookingRef("957000003")
                .containerSize(40)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(2)
                .bookingCreationTime(testInstant)
                .build();

        // Then
        assertEquals(40, booking40ft.getContainerSize());
        assertEquals("957000003", booking40ft.getBookingRef());
        assertEquals(2, booking40ft.getQuantity());
    }

    @Test
    @DisplayName("Should handle different quantities")
    void shouldHandleDifferentQuantities() {
        // Given
        Booking singleContainerBooking = Booking.builder()
                .bookingRef("957000004")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(1)
                .bookingCreationTime(testInstant)
                .build();

        Booking multipleContainerBooking = Booking.builder()
                .bookingRef("957000005")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(100)
                .bookingCreationTime(testInstant)
                .build();

        // Then
        assertEquals(1, singleContainerBooking.getQuantity());
        assertEquals(100, multipleContainerBooking.getQuantity());
        assertEquals("957000004", singleContainerBooking.getBookingRef());
        assertEquals("957000005", multipleContainerBooking.getBookingRef());
    }

    @Test
    @DisplayName("Should test builder pattern functionality")
    void shouldTestBuilderPatternFunctionality() {
        // When
        Booking booking = Booking.builder()
                .bookingRef("957000006")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(testInstant)
                .build();

        // Then
        assertNotNull(booking);
        assertEquals("957000006", booking.getBookingRef());
        assertEquals(20, booking.getContainerSize());
        assertEquals(ContainerType.DRY, booking.getContainerType());
        assertEquals("SHANGHAI", booking.getOrigin());
        assertEquals("ROTTERDAM", booking.getDestination());
        assertEquals(5, booking.getQuantity());
        assertEquals(testInstant, booking.getBookingCreationTime());
    }

    @Test
    @DisplayName("Should test no-args constructor")
    void shouldTestNoArgsConstructor() {
        // When
        Booking booking = new Booking();

        // Then
        assertNotNull(booking);
        assertNull(booking.getBookingRef());
        assertEquals(0, booking.getContainerSize());
        assertNull(booking.getContainerType());
        assertNull(booking.getOrigin());
        assertNull(booking.getDestination());
        assertEquals(0, booking.getQuantity());
        assertNull(booking.getBookingCreationTime());
    }

    @Test
    @DisplayName("Should test all-args constructor")
    void shouldTestAllArgsConstructor() {
        // When
        Booking booking = new Booking(
                "957000007",
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                testInstant
        );

        // Then
        assertNotNull(booking);
        assertEquals("957000007", booking.getBookingRef());
        assertEquals(20, booking.getContainerSize());
        assertEquals(ContainerType.DRY, booking.getContainerType());
        assertEquals("SHANGHAI", booking.getOrigin());
        assertEquals("ROTTERDAM", booking.getDestination());
        assertEquals(5, booking.getQuantity());
        assertEquals(testInstant, booking.getBookingCreationTime());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void shouldTestEqualsAndHashCode() {
        // Given
        Booking booking1 = Booking.builder()
                .bookingRef("957000008")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(testInstant)
                .build();

        Booking booking2 = Booking.builder()
                .bookingRef("957000008")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(testInstant)
                .build();

        Booking booking3 = Booking.builder()
                .bookingRef("957000009")
                .containerSize(20)
                .containerType(ContainerType.DRY)
                .origin("SHANGHAI")
                .destination("ROTTERDAM")
                .quantity(5)
                .bookingCreationTime(testInstant)
                .build();

        // Then
        assertEquals(booking1, booking2);
        assertNotEquals(booking1, booking3);
        assertEquals(booking1.hashCode(), booking2.hashCode());
        assertNotEquals(booking1.hashCode(), booking3.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void shouldTestToStringMethod() {
        // When
        String bookingString = validBooking.toString();

        // Then
        assertNotNull(bookingString);
        assertTrue(bookingString.contains("957000001"));
        assertTrue(bookingString.contains("SHANGHAI"));
        assertTrue(bookingString.contains("ROTTERDAM"));
        assertTrue(bookingString.contains("DRY"));
    }
}
