package com.example.converter.parser;

import com.example.converter.utils.ConversionOptions;
import com.example.converter.utils.FileFormat;

/** Factory Method: creates the parser for a file format. */
public interface ParserFactory {

    Parser create(FileFormat format, ConversionOptions options);
}
