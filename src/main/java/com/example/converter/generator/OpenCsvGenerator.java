package com.example.converter.generator;

import com.example.converter.utils.ConversionException;
import com.example.converter.utils.TreeUtils;
import com.opencsv.CSVWriter;

import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Adapter: writes CSV with the OpenCSV library.
 * Nested values are flattened ({@code address.city}, {@code tags[0]}); the header contains
 * all columns that appear in any row; a missing value becomes an empty cell.
 */
public class OpenCsvGenerator implements Generator {

    @Override
    public String generate(Object data) {
        List<Map<String, String>> rows = new ArrayList<>();
        for (Map<String, Object> record : TreeUtils.extractRecords(data)) {
            rows.add(TreeUtils.flatten(record));
        }

        Set<String> header = new LinkedHashSet<>();
        for (Map<String, String> row : rows) {
            header.addAll(row.keySet());
        }

        StringWriter output = new StringWriter();
        try (CSVWriter writer = new CSVWriter(output, ',', '"', '"', "\n")) {
            if (!header.isEmpty()) {
                writer.writeNext(header.toArray(new String[0]), false);
                for (Map<String, String> row : rows) {
                    String[] line = new String[header.size()];
                    int index = 0;
                    for (String column : header) {
                        line[index++] = row.getOrDefault(column, "");
                    }
                    writer.writeNext(line, false);
                }
            }
        } catch (IOException e) {
            throw new ConversionException("Could not create the CSV: " + e.getMessage(), e);
        }
        return output.toString();
    }
}
