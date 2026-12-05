package com.example.converter.utils;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TreeUtilsTest {

    @Test
    void listOfObjectsGivesOneRecordPerItem() {
        Object tree = List.of(Map.of("id", "1"), Map.of("id", "2"));

        List<Map<String, Object>> records = TreeUtils.extractRecords(tree);

        assertEquals(2, records.size());
        assertEquals("2", records.get(1).get("id"));
    }

    @Test
    void wrapperObjectsAreUnwrapped() {
        Object tree = Map.of("people", Map.of("person", List.of(Map.of("name", "Anna"), Map.of("name", "Ola"))));

        List<Map<String, Object>> records = TreeUtils.extractRecords(tree);

        assertEquals(2, records.size());
        assertEquals("Anna", records.get(0).get("name"));
    }

    @Test
    void plainObjectIsOneRecord() {
        Object tree = Map.of("name", "Anna", "age", 30);

        List<Map<String, Object>> records = TreeUtils.extractRecords(tree);

        assertEquals(1, records.size());
        assertEquals("Anna", records.get(0).get("name"));
    }

    @Test
    void scalarItemsGetTheValueColumn() {
        List<Map<String, Object>> records = TreeUtils.extractRecords(List.of("a", "b"));

        assertEquals(2, records.size());
        assertEquals("a", records.get(0).get("value"));
    }

    @Test
    void flattenNestedValues() {
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("id", 1);
        record.put("address", Map.of("city", "Kyiv"));
        record.put("tags", List.of("a", "b"));
        record.put("note", null);

        Map<String, String> flat = TreeUtils.flatten(record);

        assertEquals(List.of("id", "address.city", "tags[0]", "tags[1]", "note"), new ArrayList<>(flat.keySet()));
        assertEquals("1", flat.get("id"));
        assertEquals("Kyiv", flat.get("address.city"));
        assertEquals("", flat.get("note"));
    }
}
