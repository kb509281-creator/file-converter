package com.example.converter.utils;

import java.util.List;

/**
 * Optional settings of a conversion.
 *
 * @param csvColumns column names for a CSV file without a header row (empty = the first row is the header)
 */
public record ConversionOptions(List<String> csvColumns) {

    public ConversionOptions {
        csvColumns = csvColumns == null ? List.of() : List.copyOf(csvColumns);
    }

    public static ConversionOptions defaults() {
        return new ConversionOptions(List.of());
    }

    public boolean hasCsvMapping() {
        return !csvColumns.isEmpty();
    }
}
