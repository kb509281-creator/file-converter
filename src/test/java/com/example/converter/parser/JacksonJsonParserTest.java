package com.example.converter.parser;

import com.example.converter.utils.ConversionException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JacksonJsonParserTest {

    private final JacksonJsonParser parser = new JacksonJsonParser();

    @Test
    void readsObject() {
        Object result = parser.parse("{\"name\":\"Anna\",\"age\":30}");

        assertEquals(Map.of("name", "Anna", "age", 30), result);
    }

    @Test
    void readsArray() {
        assertEquals(List.of(1, 2), parser.parse("[1, 2]"));
    }

    @Test
    void keepsKeyOrder() {
        Object result = parser.parse("{\"b\":1,\"a\":2}");

        assertEquals(List.of("b", "a"), new ArrayList<>(((Map<?, ?>) result).keySet()));
    }

    @Test
    void invalidJsonGivesFriendlyMessage() {
        ConversionException error = assertThrows(ConversionException.class, () -> parser.parse("{\"name\": }"));

        assertTrue(error.getMessage().contains("not valid"));
    }

    @Test
    void textAfterTheJsonIsRejected() {
        assertThrows(ConversionException.class, () -> parser.parse("{\"a\":1} xyz"));
    }

    @Test
    void emptyFileIsRejected() {
        ConversionException error = assertThrows(ConversionException.class, () -> parser.parse("   "));

        assertTrue(error.getMessage().contains("empty"));
    }
}
