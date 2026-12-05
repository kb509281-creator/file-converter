package com.example.converter.parser;

import com.example.converter.utils.ConversionOptions;
import com.example.converter.utils.FileFormat;

public class DefaultParserFactory implements ParserFactory {

    @Override
    public Parser create(FileFormat format, ConversionOptions options) {
        return switch (format) {
            case JSON -> new JacksonJsonParser();
            case XML -> new DomXmlParser();
            case CSV -> new OpenCsvParser(options.csvColumns());
        };
    }
}
