package com.example.converter.generator;

import com.example.converter.parser.DomXmlParser;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomXmlGeneratorTest {

    private final DomXmlGenerator generator = new DomXmlGenerator();
    private final DomXmlParser parser = new DomXmlParser();

    @Test
    void singleKeyBecomesTheRootElement() {
        String xml = generator.generate(Map.of("person", Map.of("name", "Anna")));

        assertTrue(xml.startsWith("<?xml version=\"1.0\" encoding=\"UTF-8\""));
        assertTrue(xml.contains("<person>"));
        assertTrue(xml.contains("<name>Anna</name>"));
    }

    @Test
    void listInsideObjectGivesRepeatedElements() {
        Object data = Map.of("users", List.of(Map.of("name", "A"), Map.of("name", "B")));

        Object result = parser.parse(generator.generate(data));

        assertEquals(Map.of("root", Map.of("users", List.of(Map.of("name", "A"), Map.of("name", "B")))), result);
    }

    @Test
    void topLevelListGivesItemElements() {
        Object result = parser.parse(generator.generate(List.of(Map.of("name", "Anna"))));

        assertEquals(Map.of("root", Map.of("item", Map.of("name", "Anna"))), result);
    }

    @Test
    void attributesRoundTrip() {
        Object data = Map.of("person", Map.of("@id", "7", "name", "Anna"));

        assertEquals(data, parser.parse(generator.generate(data)));
    }

    @Test
    void invalidNamesAreFixed() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("first name", "Anna");
        data.put("age", 30);

        Object result = parser.parse(generator.generate(data));

        assertEquals(Map.of("root", Map.of("first_name", "Anna", "age", "30")), result);
    }

    @Test
    void specialCharactersAreEscaped() {
        Object data = Map.of("text", "a < b & c");

        assertEquals(data, parser.parse(generator.generate(data)));
    }

    @Test
    void nullBecomesAnEmptyElement() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("x", null);
        data.put("y", "1");

        Object result = parser.parse(generator.generate(data));

        assertEquals(Map.of("root", Map.of("x", "", "y", "1")), result);
    }
}
