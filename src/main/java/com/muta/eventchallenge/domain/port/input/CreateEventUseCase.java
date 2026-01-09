package com.muta.eventchallenge.domain.port.input;

import com.muta.eventchallenge.domain.model.OperationalEvent;
import reactor.core.publisher.Mono;

public interface CreateEventUseCase {
    Mono<OperationalEvent> createEvent(OperationalEvent event);
}
