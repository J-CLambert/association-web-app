package com.guymontag.eventapi;

import com.guymontag.eventapi.dto.response.EventDTO;
import com.guymontag.eventapi.exception.EventDTONullValueException;
import com.guymontag.eventapi.exception.EventNullValueException;
import com.guymontag.eventapi.exception.FuturEventCompletedException;
import com.guymontag.eventapi.exception.PastEventPlannedException;
import com.guymontag.eventapi.dto.response.EventDTOIncoming;
import com.guymontag.eventapi.entity.Event;
import com.guymontag.eventapi.util.EventStatus;
import com.guymontag.eventapi.util.validator.ConstraintsValidEvent;
import com.guymontag.eventapi.util.validator.EventConstraint;
import com.guymontag.eventapi.util.validator.ValidatorImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class ValidatorImplTest {

    Clock fixedClock = Clock.fixed(Instant.parse("2020-01-01T00:10:00.00Z"), ZoneId.of("UTC"));
    ConstraintsValidEvent constraintsValidEvent = new ConstraintsValidEvent(fixedClock);
    ValidatorImpl validator = new ValidatorImpl(fixedClock, constraintsValidEvent);

    @Test
    void shouldReturnFalseWhenEventFieldIsNull() {
        // Arrange
        Event event = new Event(
                "meting",
                Instant.now(fixedClock),
                60,
                null,
                "description of event",
                EventStatus.IN_PROGRESS,
                "lausanne");

        //Action
        boolean result = validator.checkFieldsNotNullEvent(event);

        //Assert
        assertFalse(result);
    }

    static Stream<EventDTO> eventDTOWithNullField() {

        EventDTOIncoming exempleOfEventDTOIncoming = new EventDTOIncoming(
                "meeting",
                Instant.parse("2020-01-01T00:10:00.00Z"),
                60,
                "description of event",
                EventStatus.IN_PROGRESS,
                "Lausanne");

        EventDTO eventDTONullStartOfEventInput = exempleOfEventDTOIncoming.copy();
        eventDTONullStartOfEventInput.setStartOfEvent(null);

        EventDTO eventDTOInputNullDescription = exempleOfEventDTOIncoming.copy();
        eventDTOInputNullDescription.setDescription(null);

        EventDTO eventDTOInputNullStatus = exempleOfEventDTOIncoming.copy();
        eventDTOInputNullStatus.setStatus(null);

        EventDTO eventDTOInputNullLocation = exempleOfEventDTOIncoming.copy();
        eventDTOInputNullLocation.setLocation(null);

        EventDTO eventDTOInputNullName = exempleOfEventDTOIncoming.copy();
        eventDTOInputNullName.setName(null);

        return Stream.of(eventDTOInputNullName, eventDTOInputNullDescription, eventDTOInputNullLocation, eventDTOInputNullStatus, eventDTONullStartOfEventInput);
    }

    @ParameterizedTest
    @MethodSource("eventDTOWithNullField")
    void shouldReturnFalseWhenDTOFieldIsNull(EventDTO eventDTOInput) {
        // Arrange

        //Action
        boolean result = validator.checkFieldsNotNullDTO(eventDTOInput);

        //Assert
        assertFalse(result);
    }

    @Test
    void shouldThrowExceptionWhenEventIsNull() {
        //Arrange
        Event nullEvent = null;

        EventNullValueException eventNullValueExceptionExcepted = new EventNullValueException("Event is null");

        //Action
        EventNullValueException eventNullValueExceptionResult =
                assertThrows(EventNullValueException.class, () -> validator.checkFieldsNotNullEvent(nullEvent));

        //Assert
        assertEquals(eventNullValueExceptionExcepted.getMessage(), eventNullValueExceptionResult.getMessage());
        assertEquals(eventNullValueExceptionExcepted.getClass(), eventNullValueExceptionResult.getClass());
    }

    @Test
    void shouldThrowExceptionWhenDTOIsNull() {
        //Arrange
        EventDTOIncoming nullEventDTOIncoming = null;

        EventDTONullValueException eventDTONullValueExceptionExcepted = new EventDTONullValueException("EventDTO is null");

        //Action
        EventDTONullValueException eventDTONullValueExceptionResult =
                assertThrows(EventDTONullValueException.class, () -> validator.checkFieldsNotNullDTO(nullEventDTOIncoming));

        //Assert
        assertEquals(eventDTONullValueExceptionExcepted.getMessage(), eventDTONullValueExceptionResult.getMessage());
        assertEquals(eventDTONullValueExceptionExcepted.getClass(), eventDTONullValueExceptionResult.getClass());
    }

    @Test
    void shouldThrowExceptionWhenEventIsInThePastAndPlanned() {
        //Arrange
        EventDTOIncoming eventInPast = new EventDTOIncoming(
                "meting",
                Instant.parse("1999-01-01T00:00:00.00Z"),
                60,
                "description of event",
                EventStatus.PLANNED,
                null);


        PastEventPlannedException pastEventPlannedExceptionExpected = new PastEventPlannedException("Event cannot be planned and be in the past");

        //Action
        PastEventPlannedException pastEventPlannedExceptionResult =
                assertThrows(PastEventPlannedException.class, () -> validator.newEventTimeCheck(eventInPast));

        //Assert
        assertEquals(pastEventPlannedExceptionExpected.getMessage(), pastEventPlannedExceptionResult.getMessage());
    }


    @Test
    void shouldThrowExceptionWhenEventIsInNearPastAndPlanned() {
        //Arrange
        EventDTOIncoming eventInPast = new EventDTOIncoming(
                "meting",
                Instant.parse("2020-01-01T00:10:00.00Z").minusNanos(1),
                60,
                "description of event",
                EventStatus.PLANNED,
                null);


        PastEventPlannedException pastEventPlannedExceptionExpected = new PastEventPlannedException("Event cannot be planned and be in the past");

        //Action
        PastEventPlannedException pastEventPlannedExceptionResult =
                assertThrows(PastEventPlannedException.class, () -> validator.newEventTimeCheck(eventInPast));

        //Assert
        assertEquals(pastEventPlannedExceptionExpected.getMessage(), pastEventPlannedExceptionResult.getMessage());
    }


    @Test
    void shouldPastValidationWhenEventIsInThePassAndCompleted() {
        //Arrange
        EventDTOIncoming eventInPast = new EventDTOIncoming(
                "meting",
                Instant.parse("1999-01-01T00:00:00.00Z"),
                60,
                "description of event",
                EventStatus.COMPLETED,
                null);

        //Action
        Optional<EventConstraint> rejectedCondition = validator.newEventTimeCheck(eventInPast);

        //Assert
        assertTrue(rejectedCondition.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenEventIsInFutureAndCompleted() {
        //Arrange
        EventDTOIncoming eventInFuture = new EventDTOIncoming(
                "meting",
                Instant.parse("2050-01-01T00:00:00.00Z"),
                60,
                "description of event",
                EventStatus.COMPLETED,
                null);


        FuturEventCompletedException futurEventCompletedExceptionExpected = new FuturEventCompletedException("Event cannot be completed and be in the future");

        //Action
        FuturEventCompletedException futurEventCompletedExceptionResult =
                assertThrows(FuturEventCompletedException.class, () -> validator.newEventTimeCheck(eventInFuture));

        //Assert
        assertEquals(futurEventCompletedExceptionExpected.getMessage(), futurEventCompletedExceptionResult.getMessage());
        assertEquals(futurEventCompletedExceptionExpected.getClass(), futurEventCompletedExceptionResult.getClass());
    }

    @Test
    void shouldPastValidationWhenEventIsInFuturAndPlanned() {
        //Arrange
        EventDTOIncoming eventInFuture = new EventDTOIncoming(
                "meting",
                Instant.parse("2050-01-01T00:00:00.00Z"),
                60,
                "description of event",
                EventStatus.PLANNED,
                null);

        //Action
        Optional<EventConstraint> rejectedCondition = validator.newEventTimeCheck(eventInFuture);

        //Assert
        assertTrue(rejectedCondition.isEmpty());
    }

    @Test
    void shouldPastValidationWhenEventIsNowAndIsPlanned() {
        //Arrange
        EventDTOIncoming eventInNow = new EventDTOIncoming(
                "meting",
                // the date
                Instant.parse("2020-01-01T00:10:00.00Z"),
                60,
                "description of event",
                EventStatus.PLANNED,
                null);


        //Action
        Optional<EventConstraint> rejectedCondition = validator.newEventTimeCheck(eventInNow);

        //Assert
        assertTrue(rejectedCondition.isEmpty());
    }

}
