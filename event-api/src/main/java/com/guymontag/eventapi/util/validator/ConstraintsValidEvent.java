package com.guymontag.eventapi.util.validator;

import com.guymontag.eventapi.exception.FuturEventCompletedException;
import com.guymontag.eventapi.exception.PastEventPlannedException;
import com.guymontag.eventapi.util.EventStatus;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Configuration
public class ConstraintsValidEvent {

    private Clock clock;

    public ConstraintsValidEvent(Clock clock) {
        this.clock = clock;
    }

    public List<EventConstraint> constraints = List.of(
            // if the rule fail (Predicate return true) then we can throw the exception associate with

            new EventConstraint(
                    eventDTO -> eventDTO.getStartOfEvent().isBefore(Instant.now(clock)) && (eventDTO.getStatus() == EventStatus.PLANNED),
                    () -> trhow new PastEventPlannedException("Event cannot be planned and be in the past")),
            new EventConstraint(
                    eventDTO -> eventDTO.getStartOfEvent().isAfter(Instant.now(clock)) && (eventDTO.getStatus() == EventStatus.COMPLETED),
                    () -> new FuturEventCompletedException("Event cannot be completed and be in the future"))
    );


}
