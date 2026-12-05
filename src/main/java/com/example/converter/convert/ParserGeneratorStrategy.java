package com.example.converter.convert;

import com.example.converter.generator.Generator;
import com.example.converter.parser.Parser;
import com.example.converter.utils.FileFormat;

/**
 * A conversion scenario built from a parser and a generator:
 * source text -> neutral data tree -> target text.
 * Because of the common tree, any pair of formats works (JSON, XML and CSV give 6 scenarios).
 */
public class ParserGeneratorStrategy implements ConversionStrategy {

    private final FileFormat sourceFormat;
    private final FileFormat targetFormat;
    private final Parser parser;
    private final Generator generator;

    public ParserGeneratorStrategy(FileFormat sourceFormat, FileFormat targetFormat,
                                   Parser parser, Generator generator) {
        this.sourceFormat = sourceFormat;
        this.targetFormat = targetFormat;
        this.parser = parser;
        this.generator = generator;
    }

    @Override
    public FileFormat sourceFormat() {
        return sourceFormat;
    }

    @Override
    public FileFormat targetFormat() {
        return targetFormat;
    }

    @Override
    public String convert(String content) {
        Object data = parser.parse(content);
        return generator.generate(data);
    }
}
