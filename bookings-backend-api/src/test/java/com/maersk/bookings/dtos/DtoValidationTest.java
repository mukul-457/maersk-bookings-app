package com.maersk.bookings.dtos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DTO Validation Tests")
class DtoValidationTest {

    @Test
    @DisplayName("Should create BookRequestDto with valid data")
    void shouldCreateBookRequestDtoWithValidData() {
        // Given & When
        BookRequestDto dto = new BookRequestDto(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                "2025-11-05T10:30:00Z"
        );

        // Then
        assertNotNull(dto);
        assertEquals(20, dto.containerSize());
        assertEquals(ContainerType.DRY, dto.containerType());
        assertEquals("SHANGHAI", dto.origin());
        assertEquals("ROTTERDAM", dto.destination());
        assertEquals(5, dto.quantity());
        assertEquals("2025-11-05T10:30:00Z", dto.timestamp());
    }

    @Test
    @DisplayName("Should create CheckRequestDto with valid data")
    void shouldCreateCheckRequestDtoWithValidData() {
        // Given & When
        CheckRequestDto dto = new CheckRequestDto(
                40,
                ContainerType.REEFER,
                "HAMBURG",
                "NEW_YORK",
                3
        );

        // Then
        assertNotNull(dto);
        assertEquals(40, dto.containerSize());
        assertEquals(ContainerType.REEFER, dto.containerType());
        assertEquals("HAMBURG", dto.origin());
        assertEquals("NEW_YORK", dto.destination());
        assertEquals(3, dto.quantity());
    }

    @Test
    @DisplayName("Should create BookResponseDto with booking reference")
    void shouldCreateBookResponseDtoWithBookingReference() {
        // Given & When
        BookResponseDto dto = new BookResponseDto("957000001");

        // Then
        assertNotNull(dto);
        assertEquals("957000001", dto.bookingRef());
    }

    @Test
    @DisplayName("Should create CheckResponseDto with availability status")
    void shouldCreateCheckResponseDtoWithAvailabilityStatus() {
        // Given & When
        CheckResponseDto availableDto = new CheckResponseDto(true);
        CheckResponseDto unavailableDto = new CheckResponseDto(false);

        // Then
        assertNotNull(availableDto);
        assertTrue(availableDto.available());
        
        assertNotNull(unavailableDto);
        assertFalse(unavailableDto.available());
    }

    @Test
    @DisplayName("Should test ContainerType enum values")
    void shouldTestContainerTypeEnumValues() {
        // When & Then
        assertEquals("DRY", ContainerType.DRY.name());
        assertEquals("REEFER", ContainerType.REEFER.name());
        
        ContainerType[] values = ContainerType.values();
        assertEquals(2, values.length);
        assertTrue(java.util.Arrays.asList(values).contains(ContainerType.DRY));
        assertTrue(java.util.Arrays.asList(values).contains(ContainerType.REEFER));
    }

    @Test
    @DisplayName("Should test record equality for BookRequestDto")
    void shouldTestRecordEqualityForBookRequestDto() {
        // Given
        BookRequestDto dto1 = new BookRequestDto(
                20, ContainerType.DRY, "SHANGHAI", "ROTTERDAM", 5, "2025-11-05T10:30:00Z"
        );
        BookRequestDto dto2 = new BookRequestDto(
                20, ContainerType.DRY, "SHANGHAI", "ROTTERDAM", 5, "2025-11-05T10:30:00Z"
        );
        BookRequestDto dto3 = new BookRequestDto(
                40, ContainerType.REEFER, "HAMBURG", "NEW_YORK", 3, "2025-11-05T15:45:00Z"
        );

        // Then
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    @DisplayName("Should test record toString for CheckRequestDto")
    void shouldTestRecordToStringForCheckRequestDto() {
        // Given
        CheckRequestDto dto = new CheckRequestDto(
                20, ContainerType.DRY, "SHANGHAI", "ROTTERDAM", 5
        );

        // When
        String toString = dto.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("20"));
        assertTrue(toString.contains("DRY"));
        assertTrue(toString.contains("SHANGHAI"));
        assertTrue(toString.contains("ROTTERDAM"));
        assertTrue(toString.contains("5"));
    }
}
