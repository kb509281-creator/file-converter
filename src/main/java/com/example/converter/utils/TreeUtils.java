package com.example.converter.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Helpers for the neutral data tree that every parser produces and every generator consumes.
 * The tree consists of {@code Map<String, Object>} (objects), {@code List<Object>} (arrays)
 * and scalar values (String, Number, Boolean or null).
 */
public final class TreeUtils {

    private TreeUtils() {
    }

    /**
     * Finds the table rows inside a tree (used when writing CSV).
     * <ul>
     *   <li>a list becomes one row per item;</li>
     *   <li>an object with a single key that holds an object or a list is "unwrapped" first,
     *       so {@code {"users": [ ... ]}} and {@code <root><item>...</item></root>} both give rows;</li>
     *   <li>any other object becomes a single row.</li>
     * </ul>
     */
    public static List<Map<String, Object>> extractRecords(Object tree) {
        Object current = tree;
        while (current instanceof Map<?, ?> map && map.size() == 1) {
            Object onlyValue = map.values().iterator().next();
            if (onlyValue instanceof Map || onlyValue instanceof List) {
                current = onlyValue;
            } else {
                break;
            }
        }

        List<Map<String, Object>> records = new ArrayList<>();
        if (current instanceof List<?> list) {
            for (Object item : list) {
                records.add(toRecord(item));
            }
        } else {
            records.add(toRecord(current));
        }
        return records;
    }

    /**
     * Flattens nested values into one level: {@code address.city} for objects
     * and {@code tags[0]} for lists. All values become strings.
     */
    public static Map<String, String> flatten(Map<String, Object> record) {
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : record.entrySet()) {
            flattenValue(entry.getKey(), entry.getValue(), result);
        }
        return result;
    }

    public static String scalarToString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static void flattenValue(String path, Object value, Map<String, String> target) {
        if (value instanceof Map<?, ?> map) {
            if (map.isEmpty()) {
                target.put(path, "");
                return;
            }
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                flattenValue(path + "." + entry.getKey(), entry.getValue(), target);
            }
        } else if (value instanceof List<?> list) {
            if (list.isEmpty()) {
                target.put(path, "");
                return;
            }
            for (int i = 0; i < list.size(); i++) {
                flattenValue(path + "[" + i + "]", list.get(i), target);
            }
        } else {
            target.put(path, scalarToString(value));
        }
    }

    private static Map<String, Object> toRecord(Object item) {
        Map<String, Object> record = new LinkedHashMap<>();
        if (item instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                record.put(String.valueOf(entry.getKey()), entry.getValue());
            }
        } else {
            record.put("value", item);
        }
        return record;
    }
}
