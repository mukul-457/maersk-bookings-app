package com.maersk.bookings.services;

import reactor.core.publisher.Mono;

public interface SequenceService {
    Mono<Long> getNextSequence();
}
