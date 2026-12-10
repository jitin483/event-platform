package com.addon.eventplatform.exception;

/** Expected rule violation (sold out, invalid input ...). Message is shown to the user. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
