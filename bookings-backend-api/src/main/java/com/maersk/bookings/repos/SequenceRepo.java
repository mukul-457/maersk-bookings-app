package com.maersk.bookings.repos;

import com.maersk.bookings.entities.Sequence;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SequenceRepo extends ReactiveMongoRepository<Sequence, String> {
}
