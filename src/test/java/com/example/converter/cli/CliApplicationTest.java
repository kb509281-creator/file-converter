package com.example.converter.cli;

import com.example.converter.convert.ConverterFacade;
import com.example.converter.utils.ConversionException;
import com.example.converter.utils.ConversionOptions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class CliApplicationTest {

    private final ConverterFacade facade = mock(ConverterFacade.class);
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String... args) {
        return new CliApplication(facade).run(args,
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String errors() {
        return err.toString(StandardCharsets.UTF_8);
    }

    @Test
    void successfulConversionReturnsZero() {
        int exitCode = run("--input", "a.json", "--output", "b.xml");

        assertEquals(CliApplication.EXIT_OK, exitCode);
        verify(facade).convert(Path.of("a.json"), Path.of("b.xml"), ConversionOptions.defaults());
        assertTrue(output().contains("Done"));
    }

    @Test
    void conversionErrorIsShownInSimpleWords() {
        doThrow(new ConversionException("The JSON file is not valid."))
                .when(facade).convert(Path.of("a.json"), Path.of("b.xml"), ConversionOptions.defaults());

        int exitCode = run("--input", "a.json", "--output", "b.xml");

        assertEquals(CliApplication.EXIT_CONVERSION_ERROR, exitCode);
        assertTrue(errors().contains("Error: The JSON file is not valid."));
    }

    @Test
    void wrongArgumentsShowTheUsage() {
        int exitCode = run("--input", "a.json");

        assertEquals(CliApplication.EXIT_USAGE_ERROR, exitCode);
        assertTrue(errors().contains("Error:"));
        assertTrue(errors().contains("Usage:"));
        verifyNoInteractions(facade);
    }

    @Test
    void helpPrintsTheUsage() {
        int exitCode = run("--help");

        assertEquals(CliApplication.EXIT_OK, exitCode);
        assertTrue(output().contains("Usage:"));
        verifyNoInteractions(facade);
    }

    @Test
    void unexpectedErrorsDoNotCrashTheProgram() {
        doThrow(new IllegalStateException("boom"))
                .when(facade).convert(Path.of("a.json"), Path.of("b.xml"), ConversionOptions.defaults());

        int exitCode = run("--input", "a.json", "--output", "b.xml");

        assertEquals(CliApplication.EXIT_CONVERSION_ERROR, exitCode);
        assertTrue(errors().contains("Unexpected error"));
    }
}
