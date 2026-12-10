package com.addon.eventplatform.exception;

import lombok.Getter;

import java.util.Map;

/** Thrown when the public registration form has invalid answers. Carries data to re-render the form. */
@Getter
public class FormValidationException extends RuntimeException {
    private final transient Map<Long, String> fieldErrors;
    private final String ticketError;
    private final transient Map<Long, String> values;
    private final Long ticketId;

    public FormValidationException(Map<Long, String> fieldErrors, String ticketError,
                                   Map<Long, String> values, Long ticketId) {
        super("Please correct the highlighted fields.");
        this.fieldErrors = fieldErrors;
        this.ticketError = ticketError;
        this.values = values;
        this.ticketId = ticketId;
    }
}
