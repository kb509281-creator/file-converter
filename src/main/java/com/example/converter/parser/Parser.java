package com.example.converter.parser;

/**
 * Reads text in some format and turns it into the neutral data tree
 * (see {@link com.example.converter.utils.TreeUtils}).
 */
public interface Parser {

    /**
     * @param content the whole text of the input file
     * @return a tree of {@code Map}, {@code List} and scalar values
     * @throws com.example.converter.utils.ConversionException if the text is not valid
     */
    Object parse(String content);
}
