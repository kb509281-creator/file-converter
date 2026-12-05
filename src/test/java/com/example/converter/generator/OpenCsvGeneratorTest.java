package com.example.converter.generator;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpenCsvGeneratorTest {

    private final OpenCsvGenerator generator = new OpenCsvGenerator();

    private static Map<String, Object> row(Object... keysAndValues) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            row.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return row;
    }

    @Test
    void nestedValuesAreFlattened() {
        List<Object> data = List.of(
                row("id", 1, "name", "Anna", "address", row("city", "Kyiv")),
                row("id", 2, "name", "Ola", "address", row("city", "Lviv")));

        assertEquals("id,name,address.city\n1,Anna,Kyiv\n2,Ola,Lviv\n", generator.generate(data));
    }

    @Test
    void headerContainsAllColumns() {
        List<Object> data = List.of(row("a", 1), row("b", 2));

        assertEquals("a,b\n1,\n,2\n", generator.generate(data));
    }

    @Test
    void valuesWithSpecialCharactersAreQuoted() {
        List<Object> data = List.of(row("text", "Hello, \"world\""));

        assertEquals("text\n\"Hello, \"\"world\"\"\"\n", generator.generate(data));
    }

    @Test
    void singleObjectGivesOneRow() {
        assertEquals("name,age\nAnna,30\n", generator.generate(row("name", "Anna", "age", 30)));
    }

    @Test
    void emptyListGivesEmptyFile() {
        assertEquals("", generator.generate(List.of()));
    }
}
