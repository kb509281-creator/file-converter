package com.example.converter.generator;

/** Turns the neutral data tree into text in some format. */
public interface Generator {

    /**
     * @param data a tree of {@code Map}, {@code List} and scalar values
     * @return the text of the output file
     */
    String generate(Object data);
}
