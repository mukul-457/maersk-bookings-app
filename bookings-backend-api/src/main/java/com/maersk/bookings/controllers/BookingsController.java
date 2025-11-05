package com.maersk.bookings.controllers;

import com.maersk.bookings.dtos.BookRequestDto;
import com.maersk.bookings.dtos.BookResponseDto;
import com.maersk.bookings.dtos.CheckRequestDto;
import com.maersk.bookings.dtos.CheckResponseDto;
import com.maersk.bookings.services.BookingsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("")
public class BookingsController {

    private final BookingsService bookingsService;

    public BookingsController(BookingsService bookingsService){
        this.bookingsService = bookingsService;
    }
    @PostMapping("/check-available")
    public Mono<CheckResponseDto> checkAvailability(@Valid @RequestBody CheckRequestDto requestDto) {
        return bookingsService.checkAvailability(requestDto.containerSize(),
                requestDto.containerType(), requestDto.origin(),requestDto.destination(),
                requestDto.quantity()).map(res -> new CheckResponseDto(res.availableSpace() > 0));
    }

    @PostMapping("/create-booking")
    public Mono<BookResponseDto> createBooking(@Valid @RequestBody BookRequestDto requestDto){
        return bookingsService.createNewBooking(requestDto.containerSize(),
                requestDto.containerType(), requestDto.origin(), requestDto.destination(),
                requestDto.quantity(),requestDto.timestamp())
                .map(res -> new BookResponseDto(res.getBookingRef()));
    }
}
