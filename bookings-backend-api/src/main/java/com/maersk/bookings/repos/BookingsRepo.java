package com.maersk.bookings.repos;

import com.maersk.bookings.entities.Booking;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface  BookingsRepo  extends ReactiveMongoRepository<Booking, String> {

}
