package com.maersk.bookings.services.impl;

import com.maersk.bookings.entities.Sequence;
import com.maersk.bookings.exceptions.GenericMongoException;
import com.maersk.bookings.services.SequenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class SequenceServiceImpl implements SequenceService {

    private static final String BOOKING_SEQUENCE_ID="booking_sequence";
    private static final Long STARTING_VALUE = 1L;

    private final ReactiveMongoTemplate reactiveMongoTemplate;

    public SequenceServiceImpl(ReactiveMongoTemplate reactiveMongoTemplate){
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    @Override
    public Mono<Long> getNextSequence(){
        Query query = new Query(Criteria.where("id").is(BOOKING_SEQUENCE_ID));
        Update update = new Update().inc("value", 1);

        FindAndModifyOptions options = FindAndModifyOptions.options()
                .returnNew(true)
                .upsert(true);
        return reactiveMongoTemplate.findAndModify(query, update, options, Sequence.class)
                .cast(Sequence.class)
                .map(Sequence::getValue)
                .switchIfEmpty(
                      Mono.defer(() ->   initializeSequence().then(getNextSequence()))
                )
                .onErrorResume(err -> {
                            log.error("Error generating next sequence: {}",err.getMessage() );
                            return Mono.error(new GenericMongoException("Failed to generate sequence"));
                        }
                );
    }

    public Mono<Sequence>  initializeSequence(){
        Sequence sequence = new Sequence(BOOKING_SEQUENCE_ID, STARTING_VALUE-1);
        return reactiveMongoTemplate.save(sequence);
    }

    public Mono<Long> getCurrentSequence(){
        Query query = new Query(Criteria.where("id").is(BOOKING_SEQUENCE_ID));
        return reactiveMongoTemplate.findOne(query, Sequence.class)
                .map(Sequence::getValue)
                .defaultIfEmpty(0L);
    }


}
