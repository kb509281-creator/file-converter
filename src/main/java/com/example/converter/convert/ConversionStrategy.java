package com.example.converter.convert;

import com.example.converter.utils.FileFormat;

/** Strategy: one conversion scenario, for example JSON to XML. */
public interface ConversionStrategy {

    FileFormat sourceFormat();

    FileFormat targetFormat();

    /** Converts the text of the source file into the text of the target file. */
    String convert(String content);
}
