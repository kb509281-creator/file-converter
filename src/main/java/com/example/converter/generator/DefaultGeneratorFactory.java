package com.example.converter.generator;

import com.example.converter.utils.FileFormat;

public class DefaultGeneratorFactory implements GeneratorFactory {

    @Override
    public Generator create(FileFormat format) {
        return switch (format) {
            case JSON -> new JacksonJsonGenerator();
            case XML -> new DomXmlGenerator();
            case CSV -> new OpenCsvGenerator();
        };
    }
}
