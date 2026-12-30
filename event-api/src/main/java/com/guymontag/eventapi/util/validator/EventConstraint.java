package com.guymontag.eventapi.util.validator;

import com.guymontag.eventapi.exception.ApiException;
import com.guymontag.eventapi.dto.response.EventDTOIncoming;

import java.util.function.Predicate;
import java.util.function.Supplier;

public record EventConstraint(Predicate<EventDTOIncoming> rule, Supplier<ApiException> exception) {
}
