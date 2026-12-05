package com.example.converter.generator;

import com.example.converter.parser.JacksonJsonParser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JacksonJsonGeneratorTest {

    private final JacksonJsonGenerator generator = new JacksonJsonGenerator();

    @Test
    void writesValidJsonThatReadsBackTheSame() {
        Object data = List.of(Map.of("id", "1"), Map.of("id", "2"));

        String json = generator.generate(data);

        assertEquals(data, new JacksonJsonParser().parse(json));
    }

    @Test
    void outputIsIndented() {
        String json = generator.generate(Map.of("name", "Anna"));

        assertTrue(json.lines().count() > 2);
        assertTrue(json.contains("\"name\""));
    }
}
