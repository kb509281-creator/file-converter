package com.example.converter.utils;

/**
 * Thrown when a file cannot be converted. The message is written for the end user,
 * so it is shown in the console as is.
 */
public class ConversionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConversionException(String message) {
        super(message);
    }

    public ConversionException(String message, Throwable cause) {
        super(message, cause);
    }
}
