package com.example.converter.parser;

import com.example.converter.utils.ConversionException;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Adapter: reads CSV with the OpenCSV library.
 * The result is a list of rows; every row is an object {@code {column: value}} with string values.
 */
public class OpenCsvParser implements Parser {

    private final List<String> columnNames;

    /** The first row of the file is the header. */
    public OpenCsvParser() {
        this(List.of());
    }

    /** The file has no header row; the given names are used for the columns. */
    public OpenCsvParser(List<String> columnNames) {
        this.columnNames = List.copyOf(columnNames);
    }

    @Override
    public Object parse(String content) {
        List<String[]> rows = readRows(content);

        List<String> header;
        int firstDataRow;
        if (columnNames.isEmpty()) {
            if (rows.isEmpty()) {
                throw new ConversionException("The CSV file is empty.");
            }
            header = normalizeHeader(rows.get(0));
            firstDataRow = 1;
        } else {
            header = columnNames;
            firstDataRow = 0;
        }

        List<Object> result = new ArrayList<>();
        for (int i = firstDataRow; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row.length > header.size()) {
                throw new ConversionException("Row " + (i + 1) + " of the CSV file has " + row.length
                        + " values, but there are only " + header.size() + " columns.");
            }
            Map<String, Object> record = new LinkedHashMap<>();
            for (int column = 0; column < header.size(); column++) {
                record.put(header.get(column), column < row.length ? row[column] : "");
            }
            result.add(record);
        }
        return result;
    }

    private List<String[]> readRows(String content) {
        try (CSVReader reader = new CSVReaderBuilder(new StringReader(content)).build()) {
            List<String[]> rows = new ArrayList<>();
            for (String[] row : reader.readAll()) {
                if (!isBlankLine(row)) {
                    rows.add(row);
                }
            }
            return rows;
        } catch (IOException | CsvException e) {
            throw new ConversionException("The CSV file is not valid. Check for a quote that is not closed. Details: "
                    + e.getMessage(), e);
        }
    }

    private boolean isBlankLine(String[] row) {
        return row.length == 0 || (row.length == 1 && row[0].trim().isEmpty());
    }

    private List<String> normalizeHeader(String[] firstRow) {
        List<String> header = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < firstRow.length; i++) {
            String name = firstRow[i].trim();
            if (name.isEmpty()) {
                name = "column" + (i + 1);
            }
            if (!seen.add(name)) {
                throw new ConversionException("The CSV header has the column name '" + name
                        + "' more than once. Every column needs its own name.");
            }
            header.add(name);
        }
        return header;
    }
}
