package com.example.converter.convert;

import com.example.converter.generator.GeneratorFactory;
import com.example.converter.parser.ParserFactory;
import com.example.converter.utils.ConversionException;
import com.example.converter.utils.ConversionOptions;
import com.example.converter.utils.FileFormat;

/** Chooses the conversion scenario for a pair of formats. */
public class ConversionStrategyFactory {

    private final ParserFactory parserFactory;
    private final GeneratorFactory generatorFactory;

    public ConversionStrategyFactory(ParserFactory parserFactory, GeneratorFactory generatorFactory) {
        this.parserFactory = parserFactory;
        this.generatorFactory = generatorFactory;
    }

    public ConversionStrategy create(FileFormat source, FileFormat target, ConversionOptions options) {
        if (source == target) {
            throw new ConversionException("The input and output files are both " + source
                    + ". Choose an output file with a different extension (" + FileFormat.supportedExtensions() + ").");
        }
        return new ParserGeneratorStrategy(source, target,
                parserFactory.create(source, options), generatorFactory.create(target));
    }
}
