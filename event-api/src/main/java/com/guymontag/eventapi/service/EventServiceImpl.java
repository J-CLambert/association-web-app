package com.guymontag.eventapi.service;

import com.guymontag.eventapi.dao.EventDAO;
import com.guymontag.eventapi.dto.response.EventDTO;
import com.guymontag.eventapi.dto.response.EventDTOOutgoing;
import com.guymontag.eventapi.exception.*;
import com.guymontag.eventapi.dto.response.EventDTOIncoming;
import com.guymontag.eventapi.entity.Event;
import com.guymontag.eventapi.util.Convertor;
import com.guymontag.eventapi.util.DTOType;
import com.guymontag.eventapi.util.Page;
import com.guymontag.eventapi.util.validator.EventConstraint;
import com.guymontag.eventapi.util.validator.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EventServiceImpl implements EventService {


    private final EventDAO eventDAO;

    private final Convertor convertor;

    private final Validator validator;

    private static final Logger log = LoggerFactory.getLogger(EventServiceImpl.class);

    @Autowired
    public EventServiceImpl(EventDAO eventDAO, Convertor convertor, Validator validator) {
        this.eventDAO = eventDAO;
        this.convertor = convertor;
        this.validator = validator;
    }

    @Override
    public EventDTO getEvent(Long eventId) {

        if (eventId == null) {
            throw new IdValueNullException("EventId has null value");
        }

        if (eventId < 0) {
            throw new IdOutOfBoundException("EventId out of bound");
        }
        Event evntFound = eventDAO.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found"));
        return convertor.convertEventToDTO(evntFound, DTOType.INPUT);

        log.info("get event: {}", eventFound);

        return convertor.convertEventToDTO(eventFound);
    }

    @Transactional
    @Override
    public Page<EventDTO> getEventPage(int pageNumber, int maxSize) {

        if (pageNumber < 0) {
            throw new NegativePageNumberException("PageNumber is negative");
        }

        if (maxSize > 100) {
            throw new MaxSizeException("MaxSize is bigger than limit 100");
        }

        Long totalEvent = eventDAO.getNumberOfEvent();

        List<EventDTO> eventDTOInputs = convertor.convertEventsToDTOs(
                eventDAO.getEventPage(pageNumber, maxSize), DTOType.INPUT);

        Page<EventDTO> eventDTOPage = new Page<>(eventDTOInputs, pageNumber, maxSize, totalEvent);

        log.info("get page with : pageNumber: {}, maxSize: {}, totalEvent: {}", pageNumber, maxSize, totalEvent);

        return eventDTOPage;
    }

    @Transactional
    @Override
    public EventDTOOutgoing addEvent(EventDTOIncoming eventDTOIncoming) {
        validator.newEventTimeCheck(eventDTOIncoming);

        if (eventDAO.eventExistsByBusinessKey(eventDTOIncoming.getName(), eventDTOIncoming.getStartOfEvent())) {
            throw new AlreadyExistEventException("Event already exist");
        }

        Event eventIngoing = convertor.convertDTOToEvent(eventDTOIncoming);

        Event eventOutgoing = eventDAO.addEvent(eventIngoing);

        EventDTO eventDTO = convertor.convertEventToDTO(eventOutgoing, DTOType.OUTPUT);

        if (!(eventDTO instanceof EventDTOOutgoing)) {
            throw new IllegalStateException("Type of eventDOT must be : EventOutgoing");
        }

        return (EventDTOOutgoing) eventDTO;
    }
}
