package com.maersk.bookings.integration;

import com.maersk.bookings.dtos.*;
import com.maersk.bookings.entities.Booking;
import com.maersk.bookings.repos.BookingsRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Testcontainers
@DisplayName("Booking Integration Tests")
class BookingIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0")
            .withExposedPorts(27017);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private BookingsRepo bookingsRepo;

    @BeforeEach
    void setUp() {
        // Clean up database before each test
        bookingsRepo.deleteAll().block();
    }

    @Test
    @DisplayName("Should check availability successfully")
    void shouldCheckAvailabilitySuccessfully() {
        // Given
        CheckRequestDto checkRequest = new CheckRequestDto(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5
        );

        // When & Then
        webTestClient.post()
                .uri("/check-available")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(checkRequest)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(CheckResponseDto.class)
                .value(response -> {
                    assert response != null;
                    assert response.available();
                });
    }

    @Test
    @DisplayName("Should create booking successfully")
    void shouldCreateBookingSuccessfully() {
        // Given
        BookRequestDto bookRequest = new BookRequestDto(
                20,
                ContainerType.DRY,
                "SHANGHAI",
                "ROTTERDAM",
                5,
                "2025-11-05T10:30:00Z"
        );

        // When & Then
        webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(bookRequest)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(BookResponseDto.class)
                .value(response -> {
                    assert response != null;
                    assert response.bookingRef() != null;
                    assert response.bookingRef().startsWith("957");
                });
    }

    @Test
    @DisplayName("Should persist booking to database")
    void shouldPersistBookingToDatabase() {
        // Given
        BookRequestDto bookRequest = new BookRequestDto(
                40,
                ContainerType.REEFER,
                "HAMBURG",
                "NEW_YORK",
                3,
                "2025-11-05T15:45:00Z"
        );

        // When
        BookResponseDto response = webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(bookRequest)
                .exchange()
                .expectStatus().isOk()
                .returnResult(BookResponseDto.class)
                .getResponseBody()
                .blockFirst();

        // Then
        assert response != null;
        String bookingRef = response.bookingRef();

        StepVerifier.create(bookingsRepo.findById(bookingRef))
                .assertNext(booking -> {
                    assert booking.getBookingRef().equals(bookingRef);
                    assert booking.getContainerSize() == 40;
                    assert booking.getContainerType() == ContainerType.REEFER;
                    assert booking.getOrigin().equals("HAMBURG");
                    assert booking.getDestination().equals("NEW_YORK");
                    assert booking.getQuantity() == 3;
                    assert booking.getBookingCreationTime().equals(Instant.parse("2025-11-05T15:45:00Z"));
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle multiple booking requests")
    void shouldHandleMultipleBookingRequests() {
        // Given
        BookRequestDto request1 = new BookRequestDto(
                20, ContainerType.DRY, "SHANGHAI", "ROTTERDAM", 5, "2025-11-05T10:30:00Z"
        );
        BookRequestDto request2 = new BookRequestDto(
                40, ContainerType.REEFER, "HAMBURG", "NEW_YORK", 3, "2025-11-05T15:45:00Z"
        );

        // When - Create first booking
        BookResponseDto response1 = webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request1)
                .exchange()
                .expectStatus().isOk()
                .returnResult(BookResponseDto.class)
                .getResponseBody()
                .blockFirst();

        // When - Create second booking
        BookResponseDto response2 = webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request2)
                .exchange()
                .expectStatus().isOk()
                .returnResult(BookResponseDto.class)
                .getResponseBody()
                .blockFirst();

        // Then
        assert response1 != null;
        assert response2 != null;
        assert !response1.bookingRef().equals(response2.bookingRef());

        // Verify both bookings exist in database
        StepVerifier.create(bookingsRepo.count())
                .expectNext(2L)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should generate sequential booking references")
    void shouldGenerateSequentialBookingReferences() {
        // Given
        BookRequestDto request = new BookRequestDto(
                20, ContainerType.DRY, "SHANGHAI", "ROTTERDAM", 5, "2025-11-05T10:30:00Z"
        );

        // When - Create multiple bookings
        BookResponseDto response1 = webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .returnResult(BookResponseDto.class)
                .getResponseBody()
                .blockFirst();

        BookResponseDto response2 = webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .returnResult(BookResponseDto.class)
                .getResponseBody()
                .blockFirst();

        // Then
        assert response1 != null;
        assert response2 != null;

        String ref1 = response1.bookingRef();
        String ref2 = response2.bookingRef();

        assert ref1.startsWith("957");
        assert ref2.startsWith("957");

        // Extract sequence numbers and verify they are sequential
        int seq1 = Integer.parseInt(ref1.substring(3));
        int seq2 = Integer.parseInt(ref2.substring(3));
        assert seq2 == seq1 + 1;
    }

    @Test
    @DisplayName("Should handle invalid request data")
    void shouldHandleInvalidRequestData() {
        // Given - Invalid request with missing required fields
        String invalidJson = "{}";

        // When & Then
        webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidJson)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    @DisplayName("Should handle malformed JSON")
    void shouldHandleMalformedJson() {
        // Given
        String malformedJson = "{ invalid json }";

        // When & Then
        webTestClient.post()
                .uri("/create-booking")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(malformedJson)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    @DisplayName("Should handle different container types in availability check")
    void shouldHandleDifferentContainerTypesInAvailabilityCheck() {
        // Given
        CheckRequestDto dryRequest = new CheckRequestDto(
                20, ContainerType.DRY, "SHANGHAI", "ROTTERDAM", 5
        );
        CheckRequestDto reeferRequest = new CheckRequestDto(
                40, ContainerType.REEFER, "HAMBURG", "NEW_YORK", 3
        );

        // When & Then - Check DRY container availability
        webTestClient.post()
                .uri("/check-available")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dryRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CheckResponseDto.class)
                .value(response -> assertTrue(response.available()));

        // When & Then - Check REEFER container availability
        webTestClient.post()
                .uri("/check-available")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(reeferRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CheckResponseDto.class)
                .value(response -> assertTrue(response.available()));
    }

    @Test
    @DisplayName("Should handle concurrent booking requests")
    void shouldHandleConcurrentBookingRequests() {
        // Given
        BookRequestDto request = new BookRequestDto(
                20, ContainerType.DRY, "SHANGHAI", "ROTTERDAM", 5, "2025-11-05T10:30:00Z"
        );

        // When - Send multiple concurrent requests
        WebTestClient.ResponseSpec[] responses = new WebTestClient.ResponseSpec[5];
        for (int i = 0; i < 5; i++) {
            responses[i] = webTestClient.post()
                    .uri("/create-booking")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk();
        }

        // Then - Verify all requests succeeded and created unique bookings
        StepVerifier.create(bookingsRepo.count())
                .expectNext(5L)
                .verifyComplete();

        // Verify all booking references are unique
        StepVerifier.create(bookingsRepo.findAll().map(Booking::getBookingRef).distinct())
                .expectNextCount(5)
                .verifyComplete();
    }
}
