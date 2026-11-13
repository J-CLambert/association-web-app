package com.guymontag.eventapi.util.validator;

import com.guymontag.eventapi.dto.response.EventDTO;
import com.guymontag.eventapi.dto.response.EventDTOIncoming;
import com.guymontag.eventapi.entity.Event;

import java.util.Optional;

public interface Validator {
    boolean checkFieldsNotNullEvent(Event event);

    boolean checkFieldsNotNullDTO(EventDTO eventDTOInput);

    Optional<EventConstraint> newEventTimeCheck(EventDTOIncoming eventInNow);
}
