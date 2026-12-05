package com.example.converter.cli;

/** The command line arguments are wrong (a missing option, an unknown option, ...). */
public class CliUsageException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CliUsageException(String message) {
        super(message);
    }
}
