package com.maersk.bookings.services.impl;

import com.maersk.bookings.dtos.ContainerType;
import com.maersk.bookings.entities.Booking;
import com.maersk.bookings.exceptions.ExternalServiceException;
import com.maersk.bookings.exceptions.GenericMongoException;
import com.maersk.bookings.repos.BookingsRepo;
import com.maersk.bookings.services.BookingsService;
import com.maersk.bookings.services.dtos.CheckExternalRequestDto;
import com.maersk.bookings.services.dtos.CheckExternalResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import java.time.Duration;
import java.time.Instant;


@Service
@Slf4j
public class BookingServiceImpl implements BookingsService {

    private final BookingsRepo bookingsRepo;
    private final SequenceServiceImpl sequenceServiceImpl;
    private final WebClient.Builder webClientBuilder;

    public BookingServiceImpl(BookingsRepo bookingsRepo,
                              SequenceServiceImpl sequenceServiceImpl,
                              @Qualifier("customWebclientBuilder") WebClient.Builder webclientBuilder){
        this.bookingsRepo = bookingsRepo;
        this.sequenceServiceImpl = sequenceServiceImpl;
        this.webClientBuilder = webclientBuilder;
    }

    @Override
    public Mono<Booking> createNewBooking(int containerSize, ContainerType containerType,
                                          String origin, String destination,
                                          int quantity, String timestamp) {
        log.info("Request recived for new booking creation");
        return sequenceServiceImpl.getNextSequence()
                .flatMap(sn -> {
                    try {
                        String id = "957" + String.format("%06d", sn);
                        Booking b = Booking.builder().bookingRef(id)
                                .containerSize(containerSize)
                                .containerType(containerType)
                                .origin(origin)
                                .destination(destination)
                                .quantity(quantity)
                                .bookingCreationTime(Instant.parse(timestamp))
                                .build();
                        return bookingsRepo.save(b);
                    }catch (Exception e){
                        log.error("error creating the booking: " + e.getMessage());
                        return Mono.error(new GenericMongoException("Failed to create the booking"));
                    }
                });
    }

    @Override
    public Mono<CheckExternalResponseDto> checkAvailability(int containerSize, ContainerType containerType,
                                                            String origin, String destination, int quantity) {
        CheckExternalRequestDto request  = new CheckExternalRequestDto(containerSize, containerType, origin, destination,quantity);
        return webClientBuilder.build()
                .post()
                .uri("/checkAvailable")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(CheckExternalResponseDto.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .maxBackoff(Duration.ofSeconds(10))
                        .jitter(0.5)
                        .filter(throwable -> throwable instanceof WebClientResponseException.ServiceUnavailable ||
                                throwable instanceof WebClientRequestException)
                        .onRetryExhaustedThrow((spec, signal) ->
                                new ExternalServiceException("Service unavailable exception ")));
    }

}
