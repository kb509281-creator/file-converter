package com.example.converter.cli;

import com.example.converter.convert.ConverterFacade;
import com.example.converter.utils.ConversionException;

import java.io.PrintStream;

/** Runs the converter from the command line and turns errors into friendly messages. */
public class CliApplication {

    public static final int EXIT_OK = 0;
    public static final int EXIT_CONVERSION_ERROR = 1;
    public static final int EXIT_USAGE_ERROR = 2;

    private final ConverterFacade facade;

    public CliApplication(ConverterFacade facade) {
        this.facade = facade;
    }

    /** @return the exit code of the program */
    public int run(String[] args, PrintStream out, PrintStream err) {
        CliArguments arguments;
        try {
            arguments = CliArgumentParser.parse(args);
        } catch (CliUsageException e) {
            err.println("Error: " + e.getMessage());
            err.println();
            err.println(CliArgumentParser.USAGE);
            return EXIT_USAGE_ERROR;
        }

        if (arguments.helpRequested()) {
            out.println(CliArgumentParser.USAGE);
            return EXIT_OK;
        }

        try {
            facade.convert(arguments.input(), arguments.output(), arguments.options());
            out.println("Done: " + arguments.input() + " -> " + arguments.output());
            return EXIT_OK;
        } catch (ConversionException e) {
            err.println("Error: " + e.getMessage());
            return EXIT_CONVERSION_ERROR;
        } catch (RuntimeException e) {
            err.println("Unexpected error: " + e);
            return EXIT_CONVERSION_ERROR;
        }
    }
}
