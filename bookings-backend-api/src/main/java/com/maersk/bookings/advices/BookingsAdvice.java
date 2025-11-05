package com.maersk.bookings.advices;

import com.maersk.bookings.dtos.CommonErrorResponseDto;
import com.maersk.bookings.dtos.ValidationExceptionResponseDto;
import com.maersk.bookings.exceptions.ExternalServiceException;
import com.maersk.bookings.exceptions.GenericMongoException;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class BookingsAdvice {

    @ExceptionHandler(WebExchangeBindException.class )
    public Mono<ResponseEntity<ValidationExceptionResponseDto>> handleValidationException(WebExchangeBindException ex){
        Map<String, String> fieldErrors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        });

        ex.getBindingResult().getGlobalErrors().forEach(error -> {
            fieldErrors.put("request", error.getDefaultMessage());
        });

        return Mono.just(ResponseEntity.badRequest()
                .body(ValidationExceptionResponseDto.of("Invalid fields detected", fieldErrors)));
    }

    @ExceptionHandler(DecodingException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleEnumError(DecodingException ex) {

        Map<String, Object> response = new HashMap<>();
        Map<String, String> fieldErrors = new HashMap<>();

        // Check if it's a ContainerType enum error
        if (ex.getMessage() != null && ex.getMessage().contains("ContainerType")) {
            fieldErrors.put("containerType", "Container type must be DRY or REEFER");
        } else {
            fieldErrors.put("request", "Invalid value in request");
        }

        response.put("message", "Invalid fields detected");
        response.put("invalidFields", fieldErrors);

        return Mono.just(ResponseEntity.badRequest().body(response));
    }

    @ExceptionHandler(GenericMongoException.class)
    public Mono<ResponseEntity<CommonErrorResponseDto>> handleMongoError(GenericMongoException ex){
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CommonErrorResponseDto("Sorry there was a problem processing your request")));
    }

    @ExceptionHandler(ExternalServiceException.class)
    public Mono<ResponseEntity<CommonErrorResponseDto>> handleExternalServiceError(ExternalServiceException ex){
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new CommonErrorResponseDto("Sorry checking service is currently unavailable")));
    }
}
