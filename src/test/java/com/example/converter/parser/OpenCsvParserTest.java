package com.example.converter.parser;

import com.example.converter.utils.ConversionException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenCsvParserTest {

    private final OpenCsvParser parser = new OpenCsvParser();

    @Test
    void firstRowIsTheHeader() {
        Object result = parser.parse("id,name\n1,Anna\n2,Ola\n");

        assertEquals(List.of(Map.of("id", "1", "name", "Anna"), Map.of("id", "2", "name", "Ola")), result);
    }

    @Test
    void quotedValuesMayContainCommas() {
        Object result = parser.parse("name,comment\nAnna,\"Hello, world\"\n");

        assertEquals(List.of(Map.of("name", "Anna", "comment", "Hello, world")), result);
    }

    @Test
    void columnMappingIsUsedWhenThereIsNoHeader() {
        OpenCsvParser withMapping = new OpenCsvParser(List.of("id", "name"));

        Object result = withMapping.parse("1,Anna\n2,Ola\n");

        assertEquals(List.of(Map.of("id", "1", "name", "Anna"), Map.of("id", "2", "name", "Ola")), result);
    }

    @Test
    void shortRowIsFilledWithEmptyValues() {
        Object result = parser.parse("a,b,c\n1,2\n");

        assertEquals(List.of(Map.of("a", "1", "b", "2", "c", "")), result);
    }

    @Test
    void rowWithTooManyValuesIsRejected() {
        ConversionException error = assertThrows(ConversionException.class, () -> parser.parse("a,b\n1,2,3\n"));

        assertTrue(error.getMessage().contains("Row 2"));
    }

    @Test
    void duplicateColumnNamesAreRejected() {
        ConversionException error = assertThrows(ConversionException.class, () -> parser.parse("a,a\n1,2\n"));

        assertTrue(error.getMessage().contains("more than once"));
    }

    @Test
    void emptyLinesAreSkipped() {
        Object result = parser.parse("a,b\n\n1,2\n");

        assertEquals(List.of(Map.of("a", "1", "b", "2")), result);
    }

    @Test
    void fileWithOnlyAHeaderGivesNoRows() {
        assertEquals(List.of(), parser.parse("a,b\n"));
    }

    @Test
    void emptyFileIsRejected() {
        ConversionException error = assertThrows(ConversionException.class, () -> parser.parse(""));

        assertTrue(error.getMessage().contains("empty"));
    }
}
