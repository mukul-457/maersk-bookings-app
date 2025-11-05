package com.maersk.bookings.services.impl;

import com.maersk.bookings.entities.Sequence;
import com.mongodb.MongoTimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SequenceService Unit Tests")
class SequenceServiceImplTest {

    @Mock
    private ReactiveMongoTemplate reactiveMongoTemplate;

    @InjectMocks
    private SequenceServiceImpl sequenceServiceImpl;

    private Sequence mockSequence;

    @BeforeEach
    void setUp() {
        mockSequence = new Sequence("booking_sequence", 1L);
    }

    @Test
    @DisplayName("Should get next sequence successfully when sequence exists")
    void shouldGetNextSequenceSuccessfullyWhenSequenceExists() {
        // Given
        Sequence updatedSequence = new Sequence("booking_sequence", 2L);
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.just(updatedSequence));

        // When
        Mono<Long> result = sequenceServiceImpl.getNextSequence();

        // Then
        StepVerifier.create(result)
                .assertNext(sequenceNumber -> {
                    assertNotNull(sequenceNumber);
                    assertEquals(2L, sequenceNumber);
                })
                .verifyComplete();

        verify(reactiveMongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        );
    }

    @Test
    @DisplayName("Should create sequence when it doesn't exist (upsert)")
    void shouldCreateSequenceWhenItDoesntExistUpsert() {
        // Given
        Sequence newSequence = new Sequence("booking_sequence", 1L);
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.just(newSequence));

        // When
        Mono<Long> result = sequenceServiceImpl.getNextSequence();

        // Then
        StepVerifier.create(result)
                .assertNext(sequenceNumber -> {
                    assertNotNull(sequenceNumber);
                    assertEquals(1L, sequenceNumber);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle database error during sequence generation")
    void shouldHandleDatabaseErrorDuringSequenceGeneration() {
        // Given
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.error(new RuntimeException("Database connection failed")));

        // When
        Mono<Long> result = sequenceServiceImpl.getNextSequence();

        // Then
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    @DisplayName("Should initialize sequence successfully")
    void shouldInitializeSequenceSuccessfully() {
        // Given
        Sequence initializedSequence = new Sequence("booking_sequence", 0L);
        when(reactiveMongoTemplate.save(any(Sequence.class)))
                .thenReturn(Mono.just(initializedSequence));

        // When
        Mono<Sequence> result = sequenceServiceImpl.initializeSequence();

        // Then
        StepVerifier.create(result)
                .assertNext(sequence -> {
                    assertNotNull(sequence);
                    assertEquals("booking_sequence", sequence.getId());
                    assertEquals(0L, sequence.getValue());
                })
                .verifyComplete();

        verify(reactiveMongoTemplate).save(any(Sequence.class));
    }

    @Test
    @DisplayName("Should handle error during sequence initialization")
    void shouldHandleErrorDuringSequenceInitialization() {
        // Given
        when(reactiveMongoTemplate.save(any(Sequence.class)))
                .thenReturn(Mono.error(new RuntimeException("Save failed")));

        // When
        Mono<Sequence> result = sequenceServiceImpl.initializeSequence();

        // Then
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    @DisplayName("Should get current sequence successfully when sequence exists")
    void shouldGetCurrentSequenceSuccessfullyWhenSequenceExists() {
        // Given
        when(reactiveMongoTemplate.findOne(any(Query.class), eq(Sequence.class)))
                .thenReturn(Mono.just(mockSequence));

        // When
        Mono<Long> result = sequenceServiceImpl.getCurrentSequence();

        // Then
        StepVerifier.create(result)
                .assertNext(currentValue -> {
                    assertNotNull(currentValue);
                    assertEquals(1L, currentValue);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return default value when sequence doesn't exist")
    void shouldReturnDefaultValueWhenSequenceDoesntExist() {
        // Given
        when(reactiveMongoTemplate.findOne(any(Query.class), eq(Sequence.class)))
                .thenReturn(Mono.empty());

        // When
        Mono<Long> result = sequenceServiceImpl.getCurrentSequence();

        // Then
        StepVerifier.create(result)
                .assertNext(currentValue -> {
                    assertNotNull(currentValue);
                    assertEquals(0L, currentValue);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle error when getting current sequence")
    void shouldHandleErrorWhenGettingCurrentSequence() {
        // Given
        when(reactiveMongoTemplate.findOne(any(Query.class), eq(Sequence.class)))
                .thenReturn(Mono.error(new RuntimeException("Query failed")));

        // When
        Mono<Long> result = sequenceServiceImpl.getCurrentSequence();

        // Then
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    @DisplayName("Should use correct query parameters for sequence generation")
    void shouldUseCorrectQueryParametersForSequenceGeneration() {
        // Given
        Sequence updatedSequence = new Sequence("booking_sequence", 5L);
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.just(updatedSequence));

        // When
        Mono<Long> result = sequenceServiceImpl.getNextSequence();

        // Then
        StepVerifier.create(result)
                .assertNext(sequenceNumber -> assertEquals(5L, sequenceNumber))
                .verifyComplete();

        // Verify that the correct parameters were used
        verify(reactiveMongoTemplate).findAndModify(
                argThat(query -> query.toString().contains("booking_sequence")),
                argThat(update -> update.toString().contains("$inc")),
                argThat(options -> options.isUpsert() && options.isReturnNew()),
                eq(Sequence.class)
        );
    }

    @Test
    @DisplayName("Should handle large sequence numbers")
    void shouldHandleLargeSequenceNumbers() {
        // Given
        Long largeSequenceNumber = 999999L;
        Sequence largeSequence = new Sequence("booking_sequence", largeSequenceNumber);
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.just(largeSequence));

        // When
        Mono<Long> result = sequenceServiceImpl.getNextSequence();

        // Then
        StepVerifier.create(result)
                .assertNext(sequenceNumber -> {
                    assertNotNull(sequenceNumber);
                    assertEquals(999999L, sequenceNumber);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should verify sequence ID constant is used correctly")
    void shouldVerifySequenceIdConstantIsUsedCorrectly() {
        // Given
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.just(mockSequence));

        // When
        sequenceServiceImpl.getNextSequence().subscribe();

        // Then
        verify(reactiveMongoTemplate).findAndModify(
                argThat(query -> query.toString().contains("booking_sequence")),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        );
    }

    @Test
    @DisplayName("Should verify increment operation is used")
    void shouldVerifyIncrementOperationIsUsed() {
        // Given
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.just(mockSequence));

        // When
        sequenceServiceImpl.getNextSequence().subscribe();

        // Then
        verify(reactiveMongoTemplate).findAndModify(
                any(Query.class),
                argThat(update -> update.toString().contains("$inc") && update.toString().contains("value")),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        );
    }

    @Test
    @DisplayName("Should verify correct options are set for findAndModify")
    void shouldVerifyCorrectOptionsAreSetForFindAndModify() {
        // Given
        when(reactiveMongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Sequence.class)
        )).thenReturn(Mono.just(mockSequence));

        // When
        sequenceServiceImpl.getNextSequence().subscribe();

        // Then
        verify(reactiveMongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                argThat(options -> options.isUpsert() && options.isReturnNew()),
                eq(Sequence.class)
        );
    }
}
