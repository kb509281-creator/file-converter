package com.example.converter.cli;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliArgumentParserTest {

    @Test
    void readsOptionsWithDoubleDash() {
        CliArguments arguments = CliArgumentParser.parse(new String[]{"--input", "a.json", "--output", "b.xml"});

        assertEquals(Path.of("a.json"), arguments.input());
        assertEquals(Path.of("b.xml"), arguments.output());
        assertFalse(arguments.helpRequested());
        assertFalse(arguments.options().hasCsvMapping());
    }

    @Test
    void readsOptionsWithSingleDash() {
        CliArguments arguments = CliArgumentParser.parse(new String[]{"-input", "a.json", "-output", "b.xml"});

        assertEquals(Path.of("a.json"), arguments.input());
        assertEquals(Path.of("b.xml"), arguments.output());
    }

    @Test
    void readsOptionsWithEqualsSign() {
        CliArguments arguments = CliArgumentParser.parse(new String[]{"--input=a.csv", "--output=b.json"});

        assertEquals(Path.of("a.csv"), arguments.input());
        assertEquals(Path.of("b.json"), arguments.output());
    }

    @Test
    void readsCsvMapping() {
        CliArguments arguments = CliArgumentParser.parse(
                new String[]{"--input", "a.csv", "--output", "b.json", "--csv-mapping", "id, name ,age"});

        assertEquals(List.of("id", "name", "age"), arguments.options().csvColumns());
    }

    @Test
    void helpIsRecognised() {
        assertTrue(CliArgumentParser.parse(new String[]{"--help"}).helpRequested());
        assertTrue(CliArgumentParser.parse(new String[]{"-h"}).helpRequested());
    }

    @Test
    void missingOutputIsAnError() {
        CliUsageException error = assertThrows(CliUsageException.class,
                () -> CliArgumentParser.parse(new String[]{"--input", "a.json"}));

        assertTrue(error.getMessage().contains("required"));
    }

    @Test
    void unknownOptionIsAnError() {
        CliUsageException error = assertThrows(CliUsageException.class,
                () -> CliArgumentParser.parse(new String[]{"--input", "a.json", "--output", "b.xml", "--fast"}));

        assertTrue(error.getMessage().contains("Unknown argument"));
    }

    @Test
    void optionWithoutValueIsAnError() {
        CliUsageException error = assertThrows(CliUsageException.class,
                () -> CliArgumentParser.parse(new String[]{"--input"}));

        assertTrue(error.getMessage().contains("needs a value"));
    }

    @Test
    void emptyColumnNameInMappingIsAnError() {
        assertThrows(CliUsageException.class, () -> CliArgumentParser.parse(
                new String[]{"--input", "a.csv", "--output", "b.json", "--csv-mapping", "id,,age"}));
    }

    @Test
    void noArgumentsIsAnError() {
        assertThrows(CliUsageException.class, () -> CliArgumentParser.parse(new String[]{}));
    }
}
