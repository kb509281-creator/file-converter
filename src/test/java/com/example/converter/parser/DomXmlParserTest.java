package com.example.converter.parser;

import com.example.converter.utils.ConversionException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomXmlParserTest {

    private final DomXmlParser parser = new DomXmlParser();

    @Test
    void readsNestedElements() {
        Object result = parser.parse("<person><name>Anna</name><age>30</age></person>");

        assertEquals(Map.of("person", Map.of("name", "Anna", "age", "30")), result);
    }

    @Test
    void repeatedElementsBecomeAList() {
        Object result = parser.parse(
                "<people><person><name>Anna</name></person><person><name>Ola</name></person></people>");

        assertEquals(Map.of("people", Map.of("person",
                List.of(Map.of("name", "Anna"), Map.of("name", "Ola")))), result);
    }

    @Test
    void attributesGetAnAtSign() {
        Object result = parser.parse("<person id=\"7\"><name>Anna</name></person>");

        assertEquals(Map.of("person", Map.of("@id", "7", "name", "Anna")), result);
    }

    @Test
    void emptyElementBecomesEmptyString() {
        Object result = parser.parse("<a><b/></a>");

        assertEquals(Map.of("a", Map.of("b", "")), result);
    }

    @Test
    void brokenXmlGivesFriendlyMessage() {
        ConversionException error = assertThrows(ConversionException.class, () -> parser.parse("<a><b></a>"));

        assertTrue(error.getMessage().contains("not valid"));
    }

    @Test
    void doctypeIsNotAllowed() {
        String xml = "<!DOCTYPE foo [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><foo>&x;</foo>";

        assertThrows(ConversionException.class, () -> parser.parse(xml));
    }

    @Test
    void emptyFileIsRejected() {
        ConversionException error = assertThrows(ConversionException.class, () -> parser.parse(""));

        assertTrue(error.getMessage().contains("empty"));
    }
}
