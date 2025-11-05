package com.maersk.bookings.entities;

import com.maersk.bookings.dtos.ContainerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;


@Document(collection = "bookings")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class Booking{
    @Id
    @Field("booking_reference")
    private String bookingRef;

    @Field("container_size")
    private int containerSize;

    @Field("container_type")
    private ContainerType containerType;

    private String origin;

    private String destination;

    private int quantity;

    @Field("booking_creation_time")
    private Instant bookingCreationTime;

}