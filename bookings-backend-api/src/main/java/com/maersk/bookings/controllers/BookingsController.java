package com.maersk.bookings.controllers;

import com.maersk.bookings.dtos.BookRequestDto;
import com.maersk.bookings.dtos.BookResponseDto;
import com.maersk.bookings.dtos.CheckRequestDto;
import com.maersk.bookings.dtos.CheckResponseDto;
import com.maersk.bookings.services.BookingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("")
@Tag(name = "Bookings API", description = "Container booking management operations")
public class BookingsController {

    private final BookingsService bookingsService;

    public BookingsController(BookingsService bookingsService){
        this.bookingsService = bookingsService;
    }
    @PostMapping(value = "/check-available", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Check Container Availability",
            description = "Check if containers are available for the specified route and requirements. " +
                         "This endpoint validates container size (20 or 40 feet), container type (DRY or REEFER), " +
                         "origin and destination ports, and required quantity."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Availability check completed successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CheckResponseDto.class),
                            examples = @ExampleObject(
                                    name = "Available",
                                    value = "{\"available\": true}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = {
                                    @ExampleObject(
                                            name = "Validation Error",
                                            value = "{\"message\": \"Invalid fields detected\", \"invalidFields\": {\"containerSize\": \"Container size must be 20 or 40 feet\"}}"
                                    ),
                                    @ExampleObject(
                                            name = "Enum Error",
                                            value = "{\"message\": \"Invalid fields detected\", \"invalidFields\": {\"containerType\": \"Container type must be DRY or REEFER\"}}"
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "External service unavailable",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Service Error",
                                    value = "{\"message\": \"Sorry checking service is currently unavailable\"}"
                            )
                    )
            )
    })
    public Mono<CheckResponseDto> checkAvailability(
            @Parameter(
                    description = "Container availability check request with size, type, route and quantity",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CheckRequestDto.class),
                            examples = @ExampleObject(
                                    name = "Check Request Example",
                                    value = "{\"containerSize\": 20, \"containerType\": \"DRY\", \"origin\": \"SHANGHAI\", \"destination\": \"ROTTERDAM\", \"quantity\": 5}"
                            )
                    )
            )
            @Valid @RequestBody CheckRequestDto requestDto) {
        return bookingsService.checkAvailability(requestDto.containerSize(),
                requestDto.containerType(), requestDto.origin(),requestDto.destination(),
                requestDto.quantity()).map(res -> new CheckResponseDto(res.availableSpace() > 0));
    }

    @PostMapping(value = "/create-booking", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Create New Booking",
            description = "Create a new container booking with the specified requirements. " +
                         "This endpoint validates all input parameters, generates a unique booking reference, " +
                         "and stores the booking in the system. The booking reference follows the format '957XXXXXX'."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking created successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookResponseDto.class),
                            examples = @ExampleObject(
                                    name = "Successful Booking",
                                    value = "{\"bookingRef\": \"957000001\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = {
                                    @ExampleObject(
                                            name = "Validation Error",
                                            value = "{\"message\": \"Invalid fields detected\", \"invalidFields\": {\"containerSize\": \"Container size must be 20 or 40 feet\", \"timestamp\": \"Timestamp must be in ISO-8601 format\"}}"
                                    ),
                                    @ExampleObject(
                                            name = "Custom Validation Error",
                                            value = "{\"message\": \"Invalid fields detected\", \"invalidFields\": {\"request\": \"Origin and destination cannot be the same\"}}"
                                    )
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Database Error",
                                    value = "{\"message\": \"Sorry there was a problem processing your request\"}"
                            )
                    )
            )
    })
    public Mono<BookResponseDto> createBooking(
            @Parameter(
                    description = "Booking request with container details, route, quantity and timestamp",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookRequestDto.class),
                            examples = @ExampleObject(
                                    name = "Booking Request Example",
                                    value = "{\"containerSize\": 40, \"containerType\": \"REEFER\", \"origin\": \"HAMBURG\", \"destination\": \"NEW_YORK\", \"quantity\": 3, \"timestamp\": \"2025-11-05T10:30:00Z\"}"
                            )
                    )
            )
            @Valid @RequestBody BookRequestDto requestDto){
        return bookingsService.createNewBooking(requestDto.containerSize(),
                requestDto.containerType(), requestDto.origin(), requestDto.destination(),
                requestDto.quantity(),requestDto.timestamp())
                .map(res -> new BookResponseDto(res.getBookingRef()));
    }
}
