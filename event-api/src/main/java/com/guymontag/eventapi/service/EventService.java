package com.guymontag.eventapi.service;

import com.guymontag.eventapi.dto.response.EventDTO;
import com.guymontag.eventapi.dto.response.EventDTOIncoming;
import com.guymontag.eventapi.dto.response.EventDTOOutgoing;
import com.guymontag.eventapi.util.Page;

public interface EventService {

    EventDTO getEvent(Long eventId);

    Page<EventDTO> getEventPage(int pageNumber, int maxSize);

    EventDTOOutgoing addEvent(EventDTOIncoming inputEventDTOIncoming);
}
