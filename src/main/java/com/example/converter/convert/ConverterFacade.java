package com.example.converter.convert;

import com.example.converter.generator.DefaultGeneratorFactory;
import com.example.converter.parser.DefaultParserFactory;
import com.example.converter.utils.ConversionException;
import com.example.converter.utils.ConversionOptions;
import com.example.converter.utils.FileFormat;
import com.example.converter.utils.FileUtils;

import java.nio.file.Path;

/**
 * Facade: the one simple entry point for the command line.
 * It detects the formats, checks the files, runs the conversion and writes the result.
 */
public class ConverterFacade {

    private final ConversionStrategyFactory strategyFactory;

    public ConverterFacade() {
        this(new ConversionStrategyFactory(new DefaultParserFactory(), new DefaultGeneratorFactory()));
    }

    public ConverterFacade(ConversionStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    public void convert(Path input, Path output, ConversionOptions options) {
        FileFormat sourceFormat = detectFormat(input, "input");
        FileFormat targetFormat = detectFormat(output, "output");

        if (sourceFormat == targetFormat) {
            throw new ConversionException("The input and output files are both " + sourceFormat
                    + ". Choose an output file with a different extension, for example result.xml.");
        }
        if (options.hasCsvMapping() && sourceFormat != FileFormat.CSV) {
            throw new ConversionException("The --csv-mapping option can only be used when the input file is a CSV file.");
        }
        if (FileUtils.isSameFile(input, output)) {
            throw new ConversionException("The input and output are the same file. Choose a different output file.");
        }

        String content = FileUtils.readText(input);
        ConversionStrategy strategy = strategyFactory.create(sourceFormat, targetFormat, options);
        String result = strategy.convert(content);
        FileUtils.writeText(output, result);
    }

    private FileFormat detectFormat(Path path, String role) {
        return FileFormat.fromPath(path).orElseThrow(() -> new ConversionException(
                "Cannot tell the format of the " + role + " file '" + path
                        + "'. Supported extensions: " + FileFormat.supportedExtensions() + "."));
    }
}
